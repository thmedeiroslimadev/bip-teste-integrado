import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Beneficio, CreateBeneficioPayload, TransferPayload } from '../models/beneficio.model';

interface HealthResponse {
  status: string;
  ejb: string;
  wildfly: string;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private readonly baseUrl = `${environment.apiBaseUrl}/beneficios`;

  constructor(private readonly http: HttpClient) {}

  getHealth(): Observable<HealthResponse> {
    return this.http.get<HealthResponse>(`${this.baseUrl}/health`);
  }

  list(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.baseUrl);
  }

  getById(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.baseUrl}/${id}`);
  }

  create(payload: CreateBeneficioPayload): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.baseUrl, payload);
  }

  transfer(payload: TransferPayload): Observable<any> {
    return this.http.post(`${this.baseUrl}/transfer`, payload);
  }
}
