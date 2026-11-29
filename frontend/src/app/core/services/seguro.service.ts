import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Afiliacion, Afiliados, Cobertura, Ganancias, MiSeguro } from '../models/seguro.model';

@Injectable({ providedIn: 'root' })
export class SeguroService {
  private readonly baseUrl = `${environment.apiUrl}/seguro`;

  constructor(private http: HttpClient) {}

  mio(): Observable<MiSeguro> {
    return this.http.get<MiSeguro>(`${this.baseUrl}/mio`);
  }

  pagarMes(metodoPago: string): Observable<Afiliacion> {
    return this.http.post<Afiliacion>(`${this.baseUrl}/afiliaciones`, { metodoPago });
  }

  afiliados(): Observable<Afiliados> {
    return this.http.get<Afiliados>(`${this.baseUrl}/afiliados`);
  }

  cobertura(servicioId: number, fecha: string): Observable<Cobertura> {
    const params = new HttpParams().set('servicioId', servicioId).set('fecha', fecha);
    return this.http.get<Cobertura>(`${this.baseUrl}/cobertura`, { params });
  }

  ganancias(): Observable<Ganancias> {
    return this.http.get<Ganancias>(`${environment.apiUrl}/finanzas/desarrolladores`);
  }
}
