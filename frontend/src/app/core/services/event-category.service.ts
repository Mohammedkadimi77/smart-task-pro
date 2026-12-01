import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EventCategoryRequest, EventCategoryResponse } from '../models/event.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class EventCategoryService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/event-categories`;

  findAll(): Observable<EventCategoryResponse[]> {
    return this.http.get<EventCategoryResponse[]>(this.baseUrl);
  }

  create(payload: EventCategoryRequest): Observable<EventCategoryResponse> {
    return this.http.post<EventCategoryResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: EventCategoryRequest): Observable<EventCategoryResponse> {
    return this.http.put<EventCategoryResponse>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
