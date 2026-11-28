import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, inject, signal } from '@angular/core';
import { NotificationResponse, NotificationType } from '../../core/models/notification.model';
import { NotificationService } from '../../core/services/notification.service';

@Component({
  selector: 'app-notifications-page',
  imports: [DatePipe],
  templateUrl: './notifications-page.component.html',
  styleUrl: './notifications-page.component.scss',
})
export class NotificationsPageComponent implements OnInit {
  private readonly notificationService = inject(NotificationService);
  private readonly platformId = inject(PLATFORM_ID);

  protected readonly notifications = signal<NotificationResponse[]>([]);
  protected readonly unreadOnly = signal(false);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.loading.set(false);
      return;
    }
    this.loadNotifications();
  }

  protected loadNotifications(): void {
    this.loading.set(true);
    this.error.set(null);

    this.notificationService.findAll(this.unreadOnly()).subscribe({
      next: (items) => {
        this.notifications.set(items);
        this.loading.set(false);
        this.notificationService.refreshUnreadCount().subscribe({ error: () => {} });
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger les notifications.');
        this.loading.set(false);
      },
    });
  }

  protected setFilter(unreadOnly: boolean): void {
    this.unreadOnly.set(unreadOnly);
    this.loadNotifications();
  }

  protected markAsRead(item: NotificationResponse): void {
    if (item.read) return;
    this.notificationService.markAsRead(item.id).subscribe({
      next: (updated) => {
        this.notifications.update((list) =>
          this.unreadOnly()
            ? list.filter((n) => n.id !== updated.id)
            : list.map((n) => (n.id === updated.id ? updated : n))
        );
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de marquer la notification comme lue.'),
    });
  }

  protected markAllAsRead(): void {
    this.notificationService.markAllAsRead().subscribe({
      next: () => this.loadNotifications(),
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de tout marquer comme lu.'),
    });
  }

  protected deleteNotification(item: NotificationResponse): void {
    this.notificationService.delete(item.id).subscribe({
      next: () => {
        this.notifications.update((list) => list.filter((n) => n.id !== item.id));
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la notification.'),
    });
  }

  protected typeLabel(type: NotificationType): string {
    switch (type) {
      case 'DEADLINE_SOON':
        return 'Échéance proche';
      case 'DEADLINE_OVERDUE':
        return 'En retard';
      case 'TASK_COMPLETED':
        return 'Tâche terminée';
      case 'SYSTEM':
        return 'Système';
    }
  }

  protected typeBadgeClass(type: NotificationType): string {
    switch (type) {
      case 'DEADLINE_SOON':
        return 'badge-high';
      case 'DEADLINE_OVERDUE':
        return 'badge-urgent';
      case 'TASK_COMPLETED':
        return 'badge-done';
      case 'SYSTEM':
        return 'badge-medium';
    }
  }
}
