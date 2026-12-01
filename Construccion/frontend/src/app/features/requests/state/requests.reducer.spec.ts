import { ApiError } from '../../../shared/models/api-error.model';
import { MedicationRequest } from '../models/request.model';
import {
  requestCreatePageActions,
  requestListPageActions,
  requestsApiActions,
} from './requests.actions';
import {
  REQUESTS_FEATURE_KEY,
  RequestsState,
  initialRequestsState,
  requestsReducer,
} from './requests.reducer';
import {
  selectAllRequests,
  selectCreateError,
  selectCreating,
  selectListLoading,
  selectMedications,
  selectPagination,
} from './requests.selectors';

describe('requests state', () => {
  const error: ApiError = { status: 500, code: 'INTERNAL_ERROR', details: [] };
  const item = (id: number): MedicationRequest => ({
    id,
    medicamentoId: 1,
    medicamento: 'Acetaminofén',
    esNoPos: false,
    numeroOrden: null,
    direccion: null,
    telefono: null,
    correoElectronico: null,
    estado: 'RADICADA',
    creadoEn: '2026-11-30T10:00:00Z',
  });
  const featureState = (state: RequestsState) => ({ [REQUESTS_FEATURE_KEY]: state });

  it('tracks the medications load', () => {
    const loading = requestsReducer(initialRequestsState, requestCreatePageActions.enter());
    expect(loading.medicationsLoading).toBe(true);

    const medications = [{ id: 1, nombre: 'Acetaminofén', esPos: true }];
    const loaded = requestsReducer(
      loading,
      requestsApiActions.loadMedicationsSuccess({ medications }),
    );
    expect(loaded.medicationsLoading).toBe(false);
    expect(selectMedications(featureState(loaded))).toEqual(medications);

    const failed = requestsReducer(loading, requestsApiActions.loadMedicationsFailure({ error }));
    expect(failed).toMatchObject({ medicationsLoading: false, medicationsError: error });
  });

  it('stores the page content in server order together with the pagination data', () => {
    const loading = requestsReducer(
      initialRequestsState,
      requestListPageActions.load({ page: 1, size: 20 }),
    );
    expect(loading).toMatchObject({ listLoading: true, page: 1, size: 20 });

    const result = {
      content: [item(9), item(3), item(5)],
      page: 1,
      size: 20,
      totalElements: 43,
      totalPages: 3,
    };
    const loaded = requestsReducer(loading, requestsApiActions.loadSuccess({ result }));
    const state = featureState(loaded);

    expect(selectAllRequests(state).map((request) => request.id)).toEqual([9, 3, 5]);
    expect(selectPagination(state)).toEqual({
      page: 1,
      size: 20,
      totalElements: 43,
      totalPages: 3,
    });
    expect(selectListLoading(state)).toBe(false);
  });

  it('replaces the previous page when a new one arrives', () => {
    const first = requestsReducer(
      initialRequestsState,
      requestsApiActions.loadSuccess({
        result: {
          content: [item(1), item(2)],
          page: 0,
          size: 10,
          totalElements: 12,
          totalPages: 2,
        },
      }),
    );
    const second = requestsReducer(
      first,
      requestsApiActions.loadSuccess({
        result: { content: [item(3)], page: 1, size: 10, totalElements: 12, totalPages: 2 },
      }),
    );

    expect(selectAllRequests(featureState(second)).map((request) => request.id)).toEqual([3]);
  });

  it('tracks the creation lifecycle', () => {
    const submitting = requestsReducer(
      { ...initialRequestsState, createError: error },
      requestCreatePageActions.submit({ payload: { medicamentoId: 1 } }),
    );
    expect(selectCreating(featureState(submitting))).toBe(true);
    expect(selectCreateError(featureState(submitting))).toBeNull();

    const failed = requestsReducer(submitting, requestsApiActions.createFailure({ error }));
    expect(selectCreating(featureState(failed))).toBe(false);
    expect(selectCreateError(featureState(failed))).toBe(error);

    const created = requestsReducer(
      submitting,
      requestsApiActions.createSuccess({ request: item(1) }),
    );
    expect(selectCreating(featureState(created))).toBe(false);
  });
});
