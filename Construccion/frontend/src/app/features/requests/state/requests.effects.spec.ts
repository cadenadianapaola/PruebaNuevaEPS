import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { Observable, Subject, firstValueFrom, of, throwError } from 'rxjs';

import { ApiError } from '../../../shared/models/api-error.model';
import { RequestsApiService } from '../data-access/requests-api.service';
import { MedicationRequest } from '../models/request.model';
import {
  requestCreatePageActions,
  requestListPageActions,
  requestsApiActions,
} from './requests.actions';
import { RequestsEffects } from './requests.effects';

describe('RequestsEffects', () => {
  const error: ApiError = { status: 500, code: 'INTERNAL_ERROR', details: [] };
  const created = {
    id: 1,
    medicamentoId: 1,
    medicamento: 'X',
    estado: 'RADICADA',
  } as MedicationRequest;

  let actions$: Subject<Action>;
  let api: {
    getMedications: ReturnType<typeof vi.fn>;
    getRequests: ReturnType<typeof vi.fn>;
    createRequest: ReturnType<typeof vi.fn>;
  };
  let effects: RequestsEffects;

  beforeEach(() => {
    actions$ = new Subject<Action>();
    api = { getMedications: vi.fn(), getRequests: vi.fn(), createRequest: vi.fn() };
    TestBed.configureTestingModule({
      providers: [
        RequestsEffects,
        provideRouter([]),
        provideMockActions(() => actions$ as Observable<Action>),
        { provide: RequestsApiService, useValue: api },
      ],
    });
    effects = TestBed.inject(RequestsEffects);
  });

  it('loads medications on entering the create page', async () => {
    const medications = [{ id: 1, nombre: 'Acetaminofén', esPos: true }];
    api.getMedications.mockReturnValue(of(medications));

    const result = firstValueFrom(effects.loadMedications$);
    actions$.next(requestCreatePageActions.enter());

    expect(await result).toEqual(requestsApiActions.loadMedicationsSuccess({ medications }));
  });

  it('maps a medications failure to an action carrying the ApiError', async () => {
    api.getMedications.mockReturnValue(throwError(() => error));

    const result = firstValueFrom(effects.loadMedications$);
    actions$.next(requestCreatePageActions.enter());

    expect(await result).toEqual(requestsApiActions.loadMedicationsFailure({ error }));
  });

  it('requests the given zero based page and size', async () => {
    const page = { content: [], page: 1, size: 20, totalElements: 0, totalPages: 0 };
    api.getRequests.mockReturnValue(of(page));

    const result = firstValueFrom(effects.loadRequests$);
    actions$.next(requestListPageActions.load({ page: 1, size: 20 }));

    expect(await result).toEqual(requestsApiActions.loadSuccess({ result: page }));
    expect(api.getRequests).toHaveBeenCalledWith(1, 20);
  });

  it('maps a list failure to an action carrying the ApiError', async () => {
    api.getRequests.mockReturnValue(throwError(() => error));

    const result = firstValueFrom(effects.loadRequests$);
    actions$.next(requestListPageActions.load({ page: 0, size: 10 }));

    expect(await result).toEqual(requestsApiActions.loadFailure({ error }));
  });

  it('creates a request and reports success or failure', async () => {
    const payload = { medicamentoId: 1 };
    api.createRequest.mockReturnValueOnce(of(created));
    const success = firstValueFrom(effects.createRequest$);
    actions$.next(requestCreatePageActions.submit({ payload }));
    expect(await success).toEqual(requestsApiActions.createSuccess({ request: created }));
    expect(api.createRequest).toHaveBeenCalledWith(payload);

    const invalid: ApiError = {
      status: 400,
      code: 'REQUEST_NON_POS_DATA_REQUIRED',
      details: [{ field: 'telefono', code: 'FIELD_REQUIRED' }],
    };
    api.createRequest.mockReturnValueOnce(throwError(() => invalid));
    const failure = firstValueFrom(effects.createRequest$);
    actions$.next(requestCreatePageActions.submit({ payload }));
    expect(await failure).toEqual(requestsApiActions.createFailure({ error: invalid }));
  });

  it('goes back to the list flagging the creation after success', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    effects.createSuccess$.subscribe();

    actions$.next(requestsApiActions.createSuccess({ request: created }));

    expect(navigate).toHaveBeenCalledWith(['/solicitudes'], { queryParams: { created: true } });
  });
});
