import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { NotificationResponse, UnreadCountResponse } from '../models/notification.model';
import { API_BASE_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_URL}/notifications`;

  readonly unreadCount = signal(0);

  findAll(unreadOnly = false): Observable<NotificationResponse[]> {
    const params = new HttpParams().set('unreadOnly', unreadOnly);
    return this.http.get<NotificationResponse[]>(this.baseUrl, { params });
  }

  refreshUnreadCount(): Observable<UnreadCountResponse> {
    return this.http
      .get<UnreadCountResponse>(`${this.baseUrl}/unread-count`)
      .pipe(tap((res) => this.unreadCount.set(res.unreadCount)));
  }

  markAsRead(id: number): Observable<NotificationResponse> {
    return this.http
      .patch<NotificationResponse>(`${this.baseUrl}/${id}/read`, null)
      .pipe(tap(() => this.refreshUnreadCount().subscribe()));
  }

  markAllAsRead(): Observable<void> {
    return this.http
      .patch<void>(`${this.baseUrl}/read-all`, null)
      .pipe(tap(() => this.unreadCount.set(0)));
  }

  delete(id: number): Observable<void> {
    return this.http
      .delete<void>(`${this.baseUrl}/${id}`)
      .pipe(tap(() => this.refreshUnreadCount().subscribe()));
  }
}
