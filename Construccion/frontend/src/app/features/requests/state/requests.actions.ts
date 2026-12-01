import { createActionGroup, emptyProps, props } from '@ngrx/store';

import { ApiError } from '../../../shared/models/api-error.model';
import { Page } from '../../../shared/models/page.model';
import { Medication } from '../models/medication.model';
import { CreateRequestPayload, MedicationRequest } from '../models/request.model';

export const requestCreatePageActions = createActionGroup({
  source: 'Request Create Page',
  events: {
    Enter: emptyProps(),
    Submit: props<{ payload: CreateRequestPayload }>(),
  },
});

export const requestListPageActions = createActionGroup({
  source: 'Request List Page',
  events: {
    Load: props<{ page: number; size: number }>(),
  },
});

export const requestsApiActions = createActionGroup({
  source: 'Requests API',
  events: {
    'Load Medications Success': props<{ medications: Medication[] }>(),
    'Load Medications Failure': props<{ error: ApiError }>(),
    'Load Success': props<{ result: Page<MedicationRequest> }>(),
    'Load Failure': props<{ error: ApiError }>(),
    'Create Success': props<{ request: MedicationRequest }>(),
    'Create Failure': props<{ error: ApiError }>(),
  },
});
