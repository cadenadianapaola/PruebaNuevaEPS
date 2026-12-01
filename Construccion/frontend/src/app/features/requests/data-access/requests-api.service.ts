import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Page } from '../../../shared/models/page.model';
import { Medication } from '../models/medication.model';
import { CreateRequestPayload, MedicationRequest } from '../models/request.model';

@Injectable({ providedIn: 'root' })
export class RequestsApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.requestsApiUrl;

  getMedications(): Observable<Medication[]> {
    return this.http.get<Medication[]>(`${this.baseUrl}/medicamentos`);
  }

  createRequest(payload: CreateRequestPayload): Observable<MedicationRequest> {
    return this.http.post<MedicationRequest>(`${this.baseUrl}/solicitudes`, payload);
  }

  getRequests(page: number, size: number): Observable<Page<MedicationRequest>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<MedicationRequest>>(`${this.baseUrl}/solicitudes`, { params });
  }
}
