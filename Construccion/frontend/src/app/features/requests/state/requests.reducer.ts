import { EntityAdapter, EntityState, createEntityAdapter } from '@ngrx/entity';
import { createReducer, on } from '@ngrx/store';

import { ApiError } from '../../../shared/models/api-error.model';
import { Medication } from '../models/medication.model';
import { MedicationRequest } from '../models/request.model';
import {
  requestCreatePageActions,
  requestListPageActions,
  requestsApiActions,
} from './requests.actions';

export const REQUESTS_FEATURE_KEY = 'requests';
export const DEFAULT_PAGE_SIZE = 10;

export interface RequestsState extends EntityState<MedicationRequest> {
  medications: Medication[];
  medicationsLoading: boolean;
  medicationsError: ApiError | null;
  /** Server page, base 0. */
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  listLoading: boolean;
  listError: ApiError | null;
  creating: boolean;
  createError: ApiError | null;
}

export const requestsAdapter: EntityAdapter<MedicationRequest> =
  createEntityAdapter<MedicationRequest>();

export const initialRequestsState: RequestsState = requestsAdapter.getInitialState({
  medications: [],
  medicationsLoading: false,
  medicationsError: null,
  page: 0,
  size: DEFAULT_PAGE_SIZE,
  totalElements: 0,
  totalPages: 0,
  listLoading: false,
  listError: null,
  creating: false,
  createError: null,
});

export const requestsReducer = createReducer(
  initialRequestsState,
  on(requestCreatePageActions.enter, (state): RequestsState => ({
    ...state,
    medicationsLoading: true,
    medicationsError: null,
    creating: false,
    createError: null,
  })),
  on(requestsApiActions.loadMedicationsSuccess, (state, { medications }): RequestsState => ({
    ...state,
    medications,
    medicationsLoading: false,
  })),
  on(requestsApiActions.loadMedicationsFailure, (state, { error }): RequestsState => ({
    ...state,
    medicationsLoading: false,
    medicationsError: error,
  })),
  on(requestCreatePageActions.submit, (state): RequestsState => ({
    ...state,
    creating: true,
    createError: null,
  })),
  on(requestsApiActions.createSuccess, (state): RequestsState => ({ ...state, creating: false })),
  on(requestsApiActions.createFailure, (state, { error }): RequestsState => ({
    ...state,
    creating: false,
    createError: error,
  })),
  on(requestListPageActions.load, (state, { page, size }): RequestsState => ({
    ...state,
    page,
    size,
    listLoading: true,
    listError: null,
  })),
  on(requestsApiActions.loadSuccess, (state, { result }): RequestsState =>
    requestsAdapter.setAll(result.content, {
      ...state,
      page: result.page,
      size: result.size,
      totalElements: result.totalElements,
      totalPages: result.totalPages,
      listLoading: false,
    }),
  ),
  on(requestsApiActions.loadFailure, (state, { error }): RequestsState => ({
    ...state,
    listLoading: false,
    listError: error,
  })),
);
