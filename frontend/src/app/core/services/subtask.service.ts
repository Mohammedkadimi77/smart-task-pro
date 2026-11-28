import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { SubtaskDto } from '../models/task.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class SubtaskService {
  private readonly http = inject(HttpClient);

  findByTaskId(taskId: number): Observable<SubtaskDto[]> {
    return this.http.get<SubtaskDto[]>(`${API_BASE_URL}/tasks/${taskId}/subtasks`);
  }

  create(taskId: number, payload: SubtaskDto): Observable<SubtaskDto> {
    return this.http.post<SubtaskDto>(`${API_BASE_URL}/tasks/${taskId}/subtasks`, payload);
  }

  update(id: number, payload: SubtaskDto): Observable<SubtaskDto> {
    return this.http.put<SubtaskDto>(`${API_BASE_URL}/subtasks/${id}`, payload);
  }

  toggleComplete(id: number): Observable<SubtaskDto> {
    return this.http.patch<SubtaskDto>(`${API_BASE_URL}/subtasks/${id}/toggle`, null);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/subtasks/${id}`);
  }
}
