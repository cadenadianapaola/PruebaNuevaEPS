import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MockStore, provideMockStore } from '@ngrx/store/testing';

import { ApiError } from '../../../shared/models/api-error.model';
import { provideTestTranslations } from '../../../shared/testing/test-translations';
import { requestCreatePageActions } from '../state/requests.actions';
import {
  REQUESTS_FEATURE_KEY,
  RequestsState,
  initialRequestsState,
} from '../state/requests.reducer';
import { RequestCreatePage } from './request-create.page';

describe('RequestCreatePage', () => {
  let fixture: ComponentFixture<RequestCreatePage>;
  let store: MockStore;
  let dispatch: ReturnType<typeof vi.spyOn>;

  const element = () => fixture.nativeElement as HTMLElement;

  function create(overrides: Partial<RequestsState> = {}): void {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideMockStore({
          initialState: { [REQUESTS_FEATURE_KEY]: { ...initialRequestsState, ...overrides } },
        }),
        ...provideTestTranslations(),
      ],
    });
    store = TestBed.inject(MockStore);
    dispatch = vi.spyOn(store, 'dispatch');
    fixture = TestBed.createComponent(RequestCreatePage);
    fixture.detectChanges();
  }

  it('asks for the medications when it opens', () => {
    create();

    expect(dispatch).toHaveBeenCalledWith(requestCreatePageActions.enter());
  });

  it('shows a spinner while the medications load for the first time', () => {
    create({ medicationsLoading: true });

    expect(element().querySelector('.spinner-border')).not.toBeNull();
    expect(element().querySelector('form')).toBeNull();
  });

  it('shows the medications failure as an alert', () => {
    const error: ApiError = { status: 0, code: 'NETWORK_ERROR', details: [] };
    create({ medicationsError: error });

    expect(element().querySelector('.alert-danger')?.textContent).toContain(
      'No fue posible conectar',
    );
  });

  it('dispatches the submission with the payload emitted by the form', () => {
    create({ medications: [{ id: 1, nombre: 'Acetaminofén', esPos: true }] });

    const select = element().querySelector<HTMLSelectElement>('#request-medication')!;
    select.selectedIndex = 1;
    select.dispatchEvent(new Event('change'));
    element().querySelector('form')!.dispatchEvent(new Event('submit'));

    expect(dispatch).toHaveBeenLastCalledWith(
      requestCreatePageActions.submit({ payload: { medicamentoId: 1 } }),
    );
  });
});
