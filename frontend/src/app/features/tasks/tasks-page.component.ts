import { DatePipe, isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { CategoryResponse } from '../../core/models/category.model';
import {
  TaskPriority,
  TaskRequest,
  TaskResponse,
  TaskStatus,
} from '../../core/models/task.model';
import { CategoryService } from '../../core/services/category.service';
import { NotificationService } from '../../core/services/notification.service';
import { TaskService } from '../../core/services/task.service';
import { TaskDetailPanelComponent } from './task-detail-panel.component';

@Component({
  selector: 'app-tasks-page',
  imports: [FormsModule, ReactiveFormsModule, DatePipe, TaskDetailPanelComponent],
  templateUrl: './tasks-page.component.html',
  styleUrl: './tasks-page.component.scss',
})
export class TasksPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly taskService = inject(TaskService);
  private readonly categoryService = inject(CategoryService);
  private readonly notificationService = inject(NotificationService);
  private readonly platformId = inject(PLATFORM_ID);

  protected readonly tasks = signal<TaskResponse[]>([]);
  protected readonly categories = signal<CategoryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly searchTerm = signal('');
  protected readonly statusFilter = signal<TaskStatus | 'ALL'>('ALL');
  protected readonly priorityFilter = signal<TaskPriority | 'ALL'>('ALL');
  protected readonly categoryFilter = signal<number | 'ALL'>('ALL');

  protected readonly modalOpen = signal(false);
  protected readonly editingTaskId = signal<number | null>(null);
  protected readonly selectedTask = signal<TaskResponse | null>(null);

  protected readonly statuses: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE', 'CANCELLED'];
  protected readonly priorities: TaskPriority[] = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

  protected readonly filteredTasks = computed(() => {
    const query = this.searchTerm().trim().toLowerCase();
    const status = this.statusFilter();
    const priority = this.priorityFilter();
    const catId = this.categoryFilter();

    return this.tasks().filter((task) => {
      if (status !== 'ALL' && task.status !== status) return false;
      if (priority !== 'ALL' && task.priority !== priority) return false;
      if (catId !== 'ALL' && task.categoryId !== catId) return false;
      if (query) {
        const hay = `${task.title} ${task.description ?? ''} ${task.categoryName ?? ''}`.toLowerCase();
        if (!hay.includes(query)) return false;
      }
      return true;
    });
  });

  protected readonly taskForm = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: [''],
    status: ['TODO' as TaskStatus],
    priority: ['MEDIUM' as TaskPriority],
    dueDate: [''],
    categoryId: [null as number | null],
  });

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      this.loading.set(false);
      return;
    }
    this.loadData();
  }

  protected loadData(): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      tasks: this.taskService.findAll(),
      categories: this.categoryService.findAll(),
    }).subscribe({
      next: ({ tasks, categories }) => {
        this.tasks.set(tasks);
        this.categories.set(categories);
        const currentSelected = this.selectedTask();
        if (currentSelected) {
          this.selectedTask.set(tasks.find((t) => t.id === currentSelected.id) ?? null);
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || 'Impossible de charger les tâches.');
        this.loading.set(false);
      },
    });
  }

  protected openCreateModal(): void {
    this.editingTaskId.set(null);
    this.taskForm.reset({
      title: '',
      description: '',
      status: 'TODO',
      priority: 'MEDIUM',
      dueDate: '',
      categoryId: null,
    });
    this.modalOpen.set(true);
  }

  protected openEditModal(task: TaskResponse): void {
    this.editingTaskId.set(task.id);
    this.taskForm.reset({
      title: task.title,
      description: task.description ?? '',
      status: task.status,
      priority: task.priority,
      dueDate: task.dueDate ? task.dueDate.slice(0, 16) : '',
      categoryId: task.categoryId,
    });
    this.modalOpen.set(true);
  }

  protected closeModal(): void {
    this.modalOpen.set(false);
  }

  protected saveTask(): void {
    if (this.taskForm.invalid) {
      this.taskForm.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const raw = this.taskForm.getRawValue();
    const payload: TaskRequest = {
      title: raw.title.trim(),
      description: raw.description?.trim() || undefined,
      status: raw.status,
      priority: raw.priority,
      dueDate: raw.dueDate ? (raw.dueDate.length === 16 ? `${raw.dueDate}:00` : raw.dueDate) : null,
      categoryId: raw.categoryId ? Number(raw.categoryId) : null,
    };

    const editingId = this.editingTaskId();
    const obs = editingId
      ? this.taskService.update(editingId, payload)
      : this.taskService.create(payload);

    obs.subscribe({
      next: () => {
        this.saving.set(false);
        this.modalOpen.set(false);
        this.loadData();
        this.notificationService.refreshUnreadCount().subscribe({ error: () => {} });
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message || "Impossible d'enregistrer la tâche.");
      },
    });
  }

  protected onStatusChange(task: TaskResponse, newStatus: TaskStatus): void {
    this.taskService.updateStatus(task.id, newStatus).subscribe({
      next: (updated) => {
        this.tasks.update((list) => list.map((t) => (t.id === updated.id ? updated : t)));
        if (newStatus === 'DONE') {
          this.notificationService.refreshUnreadCount().subscribe({ error: () => {} });
        }
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de mettre à jour le statut.'),
    });
  }

  protected deleteTask(task: TaskResponse): void {
    this.taskService.delete(task.id).subscribe({
      next: () => {
        this.tasks.update((list) => list.filter((t) => t.id !== task.id));
        if (this.selectedTask()?.id === task.id) {
          this.selectedTask.set(null);
        }
      },
      error: (err) => this.error.set(err?.error?.message || 'Impossible de supprimer la tâche.'),
    });
  }

  protected refreshSingleTask(taskId: number): void {
    this.taskService.findById(taskId).subscribe({
      next: (updated) => {
        this.tasks.update((list) => list.map((t) => (t.id === updated.id ? updated : t)));
        if (this.selectedTask()?.id === updated.id) {
          this.selectedTask.set(updated);
        }
      },
    });
  }

  protected statusLabel(status: TaskStatus): string {
    switch (status) {
      case 'TODO':
        return 'À faire';
      case 'IN_PROGRESS':
        return 'En cours';
      case 'DONE':
        return 'Terminée';
      case 'CANCELLED':
        return 'Annulée';
    }
  }

  protected statusBadgeClass(status: TaskStatus): string {
    return status === 'IN_PROGRESS' ? 'badge-in-progress' : `badge-${status.toLowerCase()}`;
  }
}
