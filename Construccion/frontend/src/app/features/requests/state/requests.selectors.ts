import { createFeatureSelector, createSelector } from '@ngrx/store';

import { REQUESTS_FEATURE_KEY, RequestsState, requestsAdapter } from './requests.reducer';

export const selectRequestsState = createFeatureSelector<RequestsState>(REQUESTS_FEATURE_KEY);

const { selectAll } = requestsAdapter.getSelectors();

export const selectAllRequests = createSelector(selectRequestsState, selectAll);

export const selectMedications = createSelector(selectRequestsState, (state) => state.medications);
export const selectMedicationsLoading = createSelector(
  selectRequestsState,
  (state) => state.medicationsLoading,
);
export const selectMedicationsError = createSelector(
  selectRequestsState,
  (state) => state.medicationsError,
);

export const selectListLoading = createSelector(selectRequestsState, (state) => state.listLoading);
export const selectListError = createSelector(selectRequestsState, (state) => state.listError);

export const selectPagination = createSelector(selectRequestsState, (state) => ({
  page: state.page,
  size: state.size,
  totalElements: state.totalElements,
  totalPages: state.totalPages,
}));

export const selectCreating = createSelector(selectRequestsState, (state) => state.creating);
export const selectCreateError = createSelector(selectRequestsState, (state) => state.createError);
