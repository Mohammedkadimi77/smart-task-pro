import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CategoryResponse } from '../../core/models/category.model';
import { TaskResponse } from '../../core/models/task.model';
import { AuthService } from '../../core/services/auth.service';
import { CategoryService } from '../../core/services/category.service';
import { NotificationService } from '../../core/services/notification.service';
import { TaskService } from '../../core/services/task.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly taskService = inject(TaskService);
  private readonly categoryService = inject(CategoryService);
  private readonly notificationService = inject(NotificationService);
  protected readonly authService = inject(AuthService);
  private readonly platformId = inject(PLATFORM_ID);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly tasks = signal<TaskResponse[]>([]);
  protected readonly categories = signal<CategoryResponse[]>([]);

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

    forkJoin({
      tasks: this.taskService.findAll(),
      categories: this.categoryService.findAll(),
      unread: this.notificationService.refreshUnreadCount(),
    }).subscribe({
      next: ({ tasks, categories }) => {
        this.tasks.set(tasks);
        this.categories.set(categories);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger le tableau de bord.');
        this.loading.set(false);
      },
    });
  }
}
