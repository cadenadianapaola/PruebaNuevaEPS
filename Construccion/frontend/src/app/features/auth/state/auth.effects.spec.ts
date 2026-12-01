import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { Observable, Subject, firstValueFrom, of, throwError } from 'rxjs';

import { AuthStorage } from '../../../core/auth/auth-storage';
import { ApiError } from '../../../shared/models/api-error.model';
import { AuthApiService } from '../data-access/auth-api.service';
import { authActions, authApiActions } from './auth.actions';
import { AuthEffects } from './auth.effects';

describe('AuthEffects', () => {
  const credentials = { email: 'ana@example.com', password: 'abc12345' };
  const account = { nombre: 'Ana', ...credentials };
  const error: ApiError = { status: 401, code: 'AUTH_INVALID_CREDENTIALS', details: [] };

  let actions$: Subject<Action>;
  let api: { login: ReturnType<typeof vi.fn>; register: ReturnType<typeof vi.fn> };
  let effects: AuthEffects;
  let router: Router;

  function setup(): void {
    actions$ = new Subject<Action>();
    api = { login: vi.fn(), register: vi.fn() };
    TestBed.configureTestingModule({
      providers: [
        AuthEffects,
        provideRouter([]),
        provideMockActions(() => actions$ as Observable<Action>),
        { provide: AuthApiService, useValue: api },
      ],
    });
    effects = TestBed.inject(AuthEffects);
    router = TestBed.inject(Router);
  }

  beforeEach(() => {
    sessionStorage.clear();
    setup();
  });

  it('login$ emits loginSuccess with the API response', async () => {
    const response = { token: 'jwt', tokenType: 'Bearer', expiresIn: 3600 };
    api.login.mockReturnValue(of(response));

    const result = firstValueFrom(effects.login$);
    actions$.next(authActions.login({ credentials }));

    expect(await result).toEqual(authApiActions.loginSuccess({ response }));
    expect(api.login).toHaveBeenCalledWith(credentials);
  });

  it('login$ emits loginFailure with the ApiError', async () => {
    api.login.mockReturnValue(throwError(() => error));

    const result = firstValueFrom(effects.login$);
    actions$.next(authActions.login({ credentials }));

    expect(await result).toEqual(authApiActions.loginFailure({ error }));
  });

  it('loginSuccess$ stores the token and navigates to /solicitudes', () => {
    const navigate = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    effects.loginSuccess$.subscribe();

    actions$.next(
      authApiActions.loginSuccess({
        response: { token: 'jwt', tokenType: 'Bearer', expiresIn: 60 },
      }),
    );

    expect(TestBed.inject(AuthStorage).getToken()).toBe('jwt');
    expect(navigate).toHaveBeenCalledWith('/solicitudes');
  });

  it('register$ emits registerSuccess or registerFailure', async () => {
    const user = { id: 1, nombre: 'Ana', email: 'ana@example.com' };
    api.register.mockReturnValueOnce(of(user));
    const success = firstValueFrom(effects.register$);
    actions$.next(authActions.register({ account }));
    expect(await success).toEqual(authApiActions.registerSuccess({ user }));

    const conflict: ApiError = { status: 409, code: 'AUTH_EMAIL_ALREADY_REGISTERED', details: [] };
    api.register.mockReturnValueOnce(throwError(() => conflict));
    const failure = firstValueFrom(effects.register$);
    actions$.next(authActions.register({ account }));
    expect(await failure).toEqual(authApiActions.registerFailure({ error: conflict }));
  });

  it('registerSuccess$ goes to /login flagging the registration', () => {
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    effects.registerSuccess$.subscribe();

    actions$.next(
      authApiActions.registerSuccess({ user: { id: 1, nombre: 'Ana', email: 'a@b.co' } }),
    );

    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { registered: true } });
  });
});
