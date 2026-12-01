import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, exhaustMap, map, of, switchMap, tap } from 'rxjs';

import { ApiError } from '../../../shared/models/api-error.model';
import { RequestsApiService } from '../data-access/requests-api.service';
import {
  requestCreatePageActions,
  requestListPageActions,
  requestsApiActions,
} from './requests.actions';

@Injectable()
export class RequestsEffects {
  private readonly actions$ = inject(Actions);
  private readonly api = inject(RequestsApiService);
  private readonly router = inject(Router);

  readonly loadMedications$ = createEffect(() =>
    this.actions$.pipe(
      ofType(requestCreatePageActions.enter),
      switchMap(() =>
        this.api.getMedications().pipe(
          map((medications) => requestsApiActions.loadMedicationsSuccess({ medications })),
          catchError((error: ApiError) => of(requestsApiActions.loadMedicationsFailure({ error }))),
        ),
      ),
    ),
  );

  readonly loadRequests$ = createEffect(() =>
    this.actions$.pipe(
      ofType(requestListPageActions.load),
      switchMap(({ page, size }) =>
        this.api.getRequests(page, size).pipe(
          map((result) => requestsApiActions.loadSuccess({ result })),
          catchError((error: ApiError) => of(requestsApiActions.loadFailure({ error }))),
        ),
      ),
    ),
  );

  readonly createRequest$ = createEffect(() =>
    this.actions$.pipe(
      ofType(requestCreatePageActions.submit),
      exhaustMap(({ payload }) =>
        this.api.createRequest(payload).pipe(
          map((request) => requestsApiActions.createSuccess({ request })),
          catchError((error: ApiError) => of(requestsApiActions.createFailure({ error }))),
        ),
      ),
    ),
  );

  readonly createSuccess$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(requestsApiActions.createSuccess),
        tap(() => void this.router.navigate(['/solicitudes'], { queryParams: { created: true } })),
      ),
    { dispatch: false },
  );
}
