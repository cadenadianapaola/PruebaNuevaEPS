import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../../environments/environment';
import { AuthApiService } from './auth-api.service';

describe('AuthApiService', () => {
  let service: AuthApiService;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthApiService);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  it('registers an account with POST /auth/register', () => {
    const body = { nombre: 'Ana', email: 'ana@example.com', password: 'abc12345' };
    const created = { id: 1, nombre: 'Ana', email: 'ana@example.com' };
    let result: unknown;

    service.register(body).subscribe((response) => (result = response));
    const request = controller.expectOne(`${environment.authApiUrl}/auth/register`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(body);
    request.flush(created);

    expect(result).toEqual(created);
  });

  it('logs in with POST /auth/login', () => {
    const body = { email: 'ana@example.com', password: 'abc12345' };
    const session = { token: 't', tokenType: 'Bearer', expiresIn: 3600 };
    let result: unknown;

    service.login(body).subscribe((response) => (result = response));
    const request = controller.expectOne(`${environment.authApiUrl}/auth/login`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(body);
    request.flush(session);

    expect(result).toEqual(session);
  });
});
