import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  DailyProgressResponse,
  DailyTaskRequest,
  DailyTaskResponse,
} from '../models/daily-task.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class DailyTaskService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/daily-tasks`;

  findByDate(date: string): Observable<DailyTaskResponse[]> {
    const params = new HttpParams().set('date', date);
    return this.http.get<DailyTaskResponse[]>(this.baseUrl, { params });
  }

  getProgress(start: string, end: string): Observable<DailyProgressResponse[]> {
    const params = new HttpParams().set('start', start).set('end', end);
    return this.http.get<DailyProgressResponse[]>(`${this.baseUrl}/progress`, { params });
  }

  create(payload: DailyTaskRequest): Observable<DailyTaskResponse> {
    return this.http.post<DailyTaskResponse>(this.baseUrl, payload);
  }

  toggleComplete(id: number): Observable<DailyTaskResponse> {
    return this.http.patch<DailyTaskResponse>(`${this.baseUrl}/${id}/toggle`, null);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
