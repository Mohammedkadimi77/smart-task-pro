import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnDestroy, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Subscription, forkJoin, interval } from 'rxjs';
import { CategoryResponse } from '../../core/models/category.model';
import { EventResponse } from '../../core/models/event.model';
import { TaskResponse } from '../../core/models/task.model';
import { AuthService } from '../../core/services/auth.service';
import { CategoryService } from '../../core/services/category.service';
import { EventService } from '../../core/services/event.service';
import { NotificationService } from '../../core/services/notification.service';
import { TaskService } from '../../core/services/task.service';
import { CountdownInfo, computeCountdown } from '../../core/utils/countdown.util';
import { DailyActivityComponent } from './daily-activity.component';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe, DailyActivityComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit, OnDestroy {
  private readonly taskService = inject(TaskService);
  private readonly categoryService = inject(CategoryService);
  private readonly eventService = inject(EventService);
  private readonly notificationService = inject(NotificationService);
  protected readonly authService = inject(AuthService);
  private readonly platformId = inject(PLATFORM_ID);

  private tickerSub?: Subscription;

  protected readonly nowMs = signal(Date.now());
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly tasks = signal<TaskResponse[]>([]);
  protected readonly categories = signal<CategoryResponse[]>([]);
  protected readonly upcomingEvents = signal<EventResponse[]>([]);

  protected readonly stats = computed(() => {
    const all = this.tasks();
    const now = Date.now();
    const todo = all.filter((t) => t.status === 'TODO').length;
    const inProgress = all.filter((t) => t.status === 'IN_PROGRESS').length;
    const done = all.filter((t) => t.status === 'DONE').length;
    const overdue = all.filter(
      (t) =>
        t.dueDate &&
        t.status !== 'DONE' &&
        t.status !== 'CANCELLED' &&
        new Date(t.dueDate).getTime() < now
    ).length;
    const completionRate = all.length > 0 ? Math.round((done / all.length) * 100) : 0;

    return { total: all.length, todo, inProgress, done, overdue, completionRate };
  });

  protected readonly priorityTasks = computed(() =>
    this.tasks()
      .filter((t) => t.status !== 'DONE' && t.status !== 'CANCELLED')
      .slice(0, 6)
  );

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.loading.set(false);
      return;
    }

    this.tickerSub = interval(1000).subscribe(() => this.nowMs.set(Date.now()));

    forkJoin({
      tasks: this.taskService.findAll(),
      categories: this.categoryService.findAll(),
      events: this.eventService.findAll({ upcomingOnly: true }),
      unread: this.notificationService.refreshUnreadCount(),
    }).subscribe({
      next: ({ tasks, categories, events }) => {
        this.tasks.set(tasks);
        this.categories.set(categories);
        this.upcomingEvents.set(events.slice(0, 5));
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger le tableau de bord.');
        this.loading.set(false);
      },
    });
  }

  ngOnDestroy(): void {
    this.tickerSub?.unsubscribe();
  }

  protected eventCountdown(eventDate: string): CountdownInfo {
    return computeCountdown(eventDate, this.nowMs());
  }
}
