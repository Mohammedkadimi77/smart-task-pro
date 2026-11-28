import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { TaskNoteDto } from '../models/task.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class TaskNoteService {
  private readonly http = inject(HttpClient);

  findByTaskId(taskId: number): Observable<TaskNoteDto[]> {
    return this.http.get<TaskNoteDto[]>(`${API_BASE_URL}/tasks/${taskId}/notes`);
  }

  create(taskId: number, payload: TaskNoteDto): Observable<TaskNoteDto> {
    return this.http.post<TaskNoteDto>(`${API_BASE_URL}/tasks/${taskId}/notes`, payload);
  }

  update(id: number, payload: TaskNoteDto): Observable<TaskNoteDto> {
    return this.http.put<TaskNoteDto>(`${API_BASE_URL}/notes/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${API_BASE_URL}/notes/${id}`);
  }
}
