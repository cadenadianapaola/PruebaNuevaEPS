import { createReducer, on } from '@ngrx/store';

import { ApiError } from '../../../shared/models/api-error.model';
import { authActions, authApiActions } from './auth.actions';

export const AUTH_FEATURE_KEY = 'auth';

export interface AuthState {
  loading: boolean;
  error: ApiError | null;
}

export const initialAuthState: AuthState = { loading: false, error: null };

export const authReducer = createReducer(
  initialAuthState,
  on(authActions.login, authActions.register, (): AuthState => ({ loading: true, error: null })),
  on(
    authApiActions.loginSuccess,
    authApiActions.registerSuccess,
    (): AuthState => initialAuthState,
  ),
  on(
    authApiActions.loginFailure,
    authApiActions.registerFailure,
    (_state, { error }): AuthState => ({ loading: false, error }),
  ),
  on(authActions.resetStatus, (): AuthState => initialAuthState),
);
