import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { TaskRequest, TaskResponse, TaskStatus } from '../models/task.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class TaskService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/tasks`;

  findAll(filters?: { status?: TaskStatus | null; categoryId?: number | null }): Observable<TaskResponse[]> {
    let params = new HttpParams();
    if (filters?.status) {
      params = params.set('status', filters.status);
    }
    if (filters?.categoryId !== null && filters?.categoryId !== undefined) {
      params = params.set('categoryId', filters.categoryId);
    }
    return this.http.get<TaskResponse[]>(this.baseUrl, { params });
  }

  findById(id: number): Observable<TaskResponse> {
    return this.http.get<TaskResponse>(`${this.baseUrl}/${id}`);
  }

  create(payload: TaskRequest): Observable<TaskResponse> {
    return this.http.post<TaskResponse>(this.baseUrl, payload);
  }

  update(id: number, payload: TaskRequest): Observable<TaskResponse> {
    return this.http.put<TaskResponse>(`${this.baseUrl}/${id}`, payload);
  }

  updateStatus(id: number, status: TaskStatus): Observable<TaskResponse> {
    const params = new HttpParams().set('status', status);
    return this.http.patch<TaskResponse>(`${this.baseUrl}/${id}/status`, null, { params });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
