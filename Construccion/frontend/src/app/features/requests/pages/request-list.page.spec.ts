import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { of } from 'rxjs';

import { ApiError } from '../../../shared/models/api-error.model';
import { provideTestTranslations } from '../../../shared/testing/test-translations';
import { MedicationRequest } from '../models/request.model';
import { requestListPageActions } from '../state/requests.actions';
import {
  REQUESTS_FEATURE_KEY,
  RequestsState,
  initialRequestsState,
  requestsAdapter,
} from '../state/requests.reducer';
import { RequestListPage } from './request-list.page';

describe('RequestListPage', () => {
  const posItem: MedicationRequest = {
    id: 7,
    medicamentoId: 1,
    medicamento: 'Acetaminofén',
    esNoPos: false,
    numeroOrden: null,
    direccion: null,
    telefono: null,
    correoElectronico: null,
    estado: 'RADICADA',
    creadoEn: '2026-11-30T15:30:00',
  };
  const noPosItem: MedicationRequest = {
    ...posItem,
    id: 8,
    medicamento: 'Adalimumab',
    esNoPos: true,
    numeroOrden: 'ORD-99',
    direccion: 'Calle 1 # 2-3',
    telefono: '3001234567',
    correoElectronico: 'ana@example.com',
  };

  let fixture: ComponentFixture<RequestListPage>;
  let store: MockStore;
  let dispatch: ReturnType<typeof vi.spyOn>;

  const element = () => fixture.nativeElement as HTMLElement;
  const stateWith = (overrides: Partial<RequestsState>, items: MedicationRequest[] = []) => ({
    [REQUESTS_FEATURE_KEY]: requestsAdapter.setAll(items, {
      ...initialRequestsState,
      ...overrides,
    }),
  });

  function create(state: object, queryParams: Record<string, string> = {}): void {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideMockStore({ initialState: state }),
        {
          provide: ActivatedRoute,
          useValue: { queryParamMap: of(convertToParamMap(queryParams)) },
        },
        ...provideTestTranslations(),
      ],
    });
    store = TestBed.inject(MockStore);
    dispatch = vi.spyOn(store, 'dispatch');
    fixture = TestBed.createComponent(RequestListPage);
    fixture.detectChanges();
  }

  it('loads the first page with the current page size on entering', () => {
    create(stateWith({ size: 20 }));

    expect(dispatch).toHaveBeenCalledWith(requestListPageActions.load({ page: 0, size: 20 }));
  });

  it('shows a spinner while loading', () => {
    create(stateWith({ listLoading: true }));

    expect(element().querySelector('.spinner-border')).not.toBeNull();
    expect(element().querySelector('table')).toBeNull();
  });

  it('shows the empty message when there are no requests', () => {
    create(stateWith({}));

    expect(element().querySelector('.alert-info')?.textContent).toContain(
      'Aún no has radicado solicitudes.',
    );
  });

  it('shows the translated error with a retry button that reloads the current page', () => {
    const error: ApiError = { status: 500, code: 'INTERNAL_ERROR', details: [] };
    create(stateWith({ listError: error, page: 2, size: 20 }));

    expect(element().querySelector('.alert-danger')?.textContent).toContain(
      'Ocurrió un error inesperado',
    );
    element().querySelector<HTMLButtonElement>('button.btn-outline-primary')!.click();

    expect(dispatch).toHaveBeenLastCalledWith(requestListPageActions.load({ page: 2, size: 20 }));
  });

  it('renders POS rows and NO POS rows with their extra data', () => {
    create(stateWith({ totalElements: 2, totalPages: 1 }, [posItem, noPosItem]), {
      created: 'true',
    });

    const rows = element().querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Acetaminofén');
    expect(rows[0].textContent).toContain('POS');
    expect(rows[0].textContent).toContain('Radicada');
    expect(rows[0].textContent).toContain('30/11/2026 15:30');
    expect(rows[0].textContent).toContain('No aplica');
    expect(rows[1].textContent).toContain('NO POS');
    expect(rows[1].textContent).toContain('ORD-99');
    expect(rows[1].textContent).toContain('3001234567');
    expect(element().querySelector('.alert-success')?.textContent).toContain(
      'radicada correctamente',
    );
  });

  it('converts the ngb one-based page to the zero-based API page', async () => {
    create(stateWith({ totalElements: 25, totalPages: 3, page: 0, size: 10 }, [posItem]));

    const link = Array.from(element().querySelectorAll<HTMLAnchorElement>('a.page-link')).find(
      (anchor) => anchor.textContent?.trim() === '2',
    )!;
    link.click();

    await vi.waitFor(() =>
      expect(dispatch).toHaveBeenLastCalledWith(requestListPageActions.load({ page: 1, size: 10 })),
    );
  });

  it('highlights the current page using the zero-based state', () => {
    create(stateWith({ totalElements: 25, totalPages: 3, page: 2, size: 10 }, [posItem]));

    expect(element().querySelector('li.page-item.active')?.textContent?.trim()).toContain('3');
  });

  it('goes back to the first page when the page size changes', () => {
    create(stateWith({ totalElements: 25, totalPages: 3, page: 1, size: 10 }, [posItem]));

    const select = element().querySelector<HTMLSelectElement>('#request-page-size')!;
    select.value = '50';
    select.dispatchEvent(new Event('change'));

    expect(dispatch).toHaveBeenLastCalledWith(requestListPageActions.load({ page: 0, size: 50 }));
  });
});
