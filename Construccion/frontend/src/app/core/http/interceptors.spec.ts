import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { environment } from '../../../environments/environment';
import { AuthStorage } from '../auth/auth-storage';
import { authInterceptor } from './auth.interceptor';
import { errorInterceptor } from './error.interceptor';

describe('http interceptors', () => {
  let http: HttpClient;
  let controller: HttpTestingController;
  let storage: AuthStorage;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
    storage = TestBed.inject(AuthStorage);
  });

  afterEach(() => controller.verify());

  it('adds the bearer token to own API requests only', () => {
    storage.setToken('abc');

    http.get(`${environment.requestsApiUrl}/solicitudes`).subscribe();
    http.get('https://external.example.com/data').subscribe();

    expect(
      controller
        .expectOne(`${environment.requestsApiUrl}/solicitudes`)
        .request.headers.get('Authorization'),
    ).toBe('Bearer abc');
    expect(
      controller
        .expectOne('https://external.example.com/data')
        .request.headers.has('Authorization'),
    ).toBe(false);
  });

  it('maps backend errors to ApiError keeping only the code and details', () => {
    let captured: unknown;
    http
      .get(`${environment.requestsApiUrl}/solicitudes`)
      .subscribe({ error: (e) => (captured = e) });

    controller
      .expectOne(`${environment.requestsApiUrl}/solicitudes`)
      .flush(
        { code: 'VALIDATION_ERROR', details: [{ field: 'email', code: 'FIELD_INVALID_EMAIL' }] },
        { status: 400, statusText: 'Bad Request' },
      );

    expect(captured).toEqual({
      status: 400,
      code: 'VALIDATION_ERROR',
      details: [{ field: 'email', code: 'FIELD_INVALID_EMAIL' }],
    });
  });

  it('maps connection failures to NETWORK_ERROR', () => {
    let captured: { code: string } | undefined;
    http
      .get(`${environment.requestsApiUrl}/solicitudes`)
      .subscribe({ error: (e) => (captured = e) });

    controller
      .expectOne(`${environment.requestsApiUrl}/solicitudes`)
      .error(new ProgressEvent('error'));

    expect(captured?.code).toBe('NETWORK_ERROR');
  });

  it('clears the session and goes to /login when the token is rejected', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    storage.setToken('expired');

    http.get(`${environment.requestsApiUrl}/solicitudes`).subscribe({ error: () => undefined });
    controller
      .expectOne(`${environment.requestsApiUrl}/solicitudes`)
      .flush(
        { code: 'AUTH_TOKEN_EXPIRED', details: [] },
        { status: 401, statusText: 'Unauthorized' },
      );

    expect(storage.isAuthenticated()).toBe(false);
    expect(navigate).toHaveBeenCalledWith(['/login'], {
      queryParams: { reason: 'AUTH_TOKEN_EXPIRED' },
    });
  });

  it('keeps the session when login fails with invalid credentials', () => {
    storage.setToken('still-valid');

    http.post(`${environment.authApiUrl}/auth/login`, {}).subscribe({ error: () => undefined });
    controller
      .expectOne(`${environment.authApiUrl}/auth/login`)
      .flush(
        { code: 'AUTH_INVALID_CREDENTIALS', details: [] },
        { status: 401, statusText: 'Unauthorized' },
      );

    expect(storage.isAuthenticated()).toBe(true);
  });
});
