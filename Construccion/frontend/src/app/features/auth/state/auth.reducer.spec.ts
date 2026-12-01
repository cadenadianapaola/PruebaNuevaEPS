import { ApiError } from '../../../shared/models/api-error.model';
import { authActions, authApiActions } from './auth.actions';
import { AuthState, authReducer, initialAuthState } from './auth.reducer';
import { selectAuthError, selectAuthLoading } from './auth.selectors';

describe('auth state', () => {
  const error: ApiError = { status: 401, code: 'AUTH_INVALID_CREDENTIALS', details: [] };
  const credentials = { email: 'ana@example.com', password: 'abc12345' };

  it('starts loading and clears the previous error when logging in', () => {
    const failed: AuthState = { loading: false, error };
    expect(authReducer(failed, authActions.login({ credentials }))).toEqual({
      loading: true,
      error: null,
    });
  });

  it('stores the error code and stops loading on failure', () => {
    const loading: AuthState = { loading: true, error: null };
    expect(authReducer(loading, authApiActions.loginFailure({ error }))).toEqual({
      loading: false,
      error,
    });
    expect(authReducer(loading, authApiActions.registerFailure({ error }))).toEqual({
      loading: false,
      error,
    });
  });

  it('returns to the initial state on success and on reset', () => {
    const loading: AuthState = { loading: true, error: null };
    const response = { token: 't', tokenType: 'Bearer', expiresIn: 60 };
    expect(authReducer(loading, authApiActions.loginSuccess({ response }))).toEqual(
      initialAuthState,
    );
    expect(authReducer({ loading: false, error }, authActions.resetStatus())).toEqual(
      initialAuthState,
    );
  });

  it('selects loading and error from the feature state', () => {
    const state = { auth: { loading: true, error } };
    expect(selectAuthLoading(state)).toBe(true);
    expect(selectAuthError(state)).toBe(error);
  });
});
