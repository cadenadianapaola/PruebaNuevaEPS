import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { catchError, exhaustMap, map, of, tap } from 'rxjs';

import { AuthStorage } from '../../../core/auth/auth-storage';
import { ApiError } from '../../../shared/models/api-error.model';
import { AuthApiService } from '../data-access/auth-api.service';
import { authActions, authApiActions } from './auth.actions';

@Injectable()
export class AuthEffects {
  private readonly actions$ = inject(Actions);
  private readonly api = inject(AuthApiService);
  private readonly storage = inject(AuthStorage);
  private readonly router = inject(Router);

  readonly login$ = createEffect(() =>
    this.actions$.pipe(
      ofType(authActions.login),
      exhaustMap(({ credentials }) =>
        this.api.login(credentials).pipe(
          map((response) => authApiActions.loginSuccess({ response })),
          catchError((error: ApiError) => of(authApiActions.loginFailure({ error }))),
        ),
      ),
    ),
  );

  readonly loginSuccess$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(authApiActions.loginSuccess),
        tap(({ response }) => {
          this.storage.setToken(response.token);
          void this.router.navigateByUrl('/solicitudes');
        }),
      ),
    { dispatch: false },
  );

  readonly register$ = createEffect(() =>
    this.actions$.pipe(
      ofType(authActions.register),
      exhaustMap(({ account }) =>
        this.api.register(account).pipe(
          map((user) => authApiActions.registerSuccess({ user })),
          catchError((error: ApiError) => of(authApiActions.registerFailure({ error }))),
        ),
      ),
    ),
  );

  readonly registerSuccess$ = createEffect(
    () =>
      this.actions$.pipe(
        ofType(authApiActions.registerSuccess),
        tap(() => void this.router.navigate(['/login'], { queryParams: { registered: true } })),
      ),
    { dispatch: false },
  );
}
