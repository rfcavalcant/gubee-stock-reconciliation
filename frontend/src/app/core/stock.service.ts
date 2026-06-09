import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  EventRequest,
  EventResponse,
  Inconsistency,
  StockBalance,
  StockMovement
} from './stock.models';

@Injectable({ providedIn: 'root' })
export class StockService {
  private readonly http = inject(HttpClient);
  private readonly apiBaseUrl = 'http://localhost:8080';

  sendEvent(payload: EventRequest): Observable<EventResponse> {
    return this.http.post<EventResponse>(`${this.apiBaseUrl}/events`, payload);
  }

  getStock(accountId: string, sku: string): Observable<StockBalance> {
    return this.http.get<StockBalance>(`${this.apiBaseUrl}/stocks/${accountId}/${sku}`);
  }

  getHistory(accountId: string, sku: string): Observable<StockMovement[]> {
    return this.http.get<StockMovement[]>(`${this.apiBaseUrl}/stocks/${accountId}/${sku}/history`);
  }

  getInconsistencies(): Observable<Inconsistency[]> {
    return this.http.get<Inconsistency[]>(`${this.apiBaseUrl}/inconsistencies`);
  }
}
