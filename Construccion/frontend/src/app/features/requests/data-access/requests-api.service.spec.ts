import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../../../../environments/environment';
import { RequestsApiService } from './requests-api.service';

describe('RequestsApiService', () => {
  let service: RequestsApiService;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(RequestsApiService);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => controller.verify());

  it('lists medications with GET /medicamentos', () => {
    const medications = [{ id: 1, nombre: 'Acetaminofén', esPos: true }];
    let result: unknown;

    service.getMedications().subscribe((response) => (result = response));
    const request = controller.expectOne(`${environment.requestsApiUrl}/medicamentos`);
    expect(request.request.method).toBe('GET');
    request.flush(medications);

    expect(result).toEqual(medications);
  });

  it('creates a request with POST /solicitudes sending only the given fields', () => {
    const payload = { medicamentoId: 1 };

    service.createRequest(payload).subscribe();
    const request = controller.expectOne(`${environment.requestsApiUrl}/solicitudes`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ medicamentoId: 1 });
    request.flush({});
  });

  it('pages requests with zero based page and size query params', () => {
    const page = { content: [], page: 2, size: 20, totalElements: 0, totalPages: 0 };
    let result: unknown;

    service.getRequests(2, 20).subscribe((response) => (result = response));
    const request = controller.expectOne(
      (req) => req.url === `${environment.requestsApiUrl}/solicitudes` && req.method === 'GET',
    );
    expect(request.request.params.get('page')).toBe('2');
    expect(request.request.params.get('size')).toBe('20');
    request.flush(page);

    expect(result).toEqual(page);
  });
});
