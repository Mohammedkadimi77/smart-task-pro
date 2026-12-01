import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EventRequest, EventResponse } from '../models/event.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class EventService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/events`;

  findAll(filters?: {
    eventCategoryId?: number | null;
    upcomingOnly?: boolean;
  }): Observable<EventResponse[]> {
    let params = new HttpParams();
    if (filters?.eventCategoryId !== null && filters?.eventCategoryId !== undefined) {
      params = params.set('eventCategoryId', filters.eventCategoryId);
    }
    if (filters?.upcomingOnly !== undefined) {
      params = params.set('upcomingOnly', filters.upcomingOnly);
    }
    return this.http.get<EventResponse[]>(this.baseUrl, { params });
  }

  findById(id: number): Observable<EventResponse> {
    return this.http.get<EventResponse>(`${this.baseUrl}/${id}`);
  }

  create(payload: EventRequest): Observable<EventResponse> {
    return this.http.post<EventResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: EventRequest): Observable<EventResponse> {
    return this.http.put<EventResponse>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
