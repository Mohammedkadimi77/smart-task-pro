import { DatePipe } from '@angular/common';
import { Component, input, output, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SubtaskDto, TaskNoteDto, TaskResponse } from '../../core/models/task.model';
import { SubtaskService } from '../../core/services/subtask.service';
import { TaskNoteService } from '../../core/services/task-note.service';

@Component({
  selector: 'app-task-detail-panel',
  imports: [FormsModule, DatePipe],
  templateUrl: './task-detail-panel.component.html',
  styleUrl: './task-detail-panel.component.scss',
})
export class TaskDetailPanelComponent {
  private readonly subtaskService = inject(SubtaskService);
  private readonly taskNoteService = inject(TaskNoteService);

  readonly task = input.required<TaskResponse>();
  readonly closed = output<void>();
  readonly changed = output<number>();

  protected newSubtaskTitle = '';
  protected newNoteContent = '';
  protected editingNoteId = signal<number | null>(null);
  protected editingNoteContent = '';
  protected readonly busy = signal(false);
  protected readonly error = signal<string | null>(null);

  protected addSubtask(): void {
    const title = this.newSubtaskTitle.trim();
    if (!title) return;

    this.busy.set(true);
    this.error.set(null);
    const taskId = this.task().id;
    const nextOrder = this.task().subtasks.length;

    this.subtaskService
      .create(taskId, { title, completed: false, displayOrder: nextOrder })
      .subscribe({
        next: () => {
          this.newSubtaskTitle = '';
          this.busy.set(false);
          this.changed.emit(taskId);
        },
        error: (err) => {
          this.busy.set(false);
          this.error.set(err?.error?.message || "Impossible d'ajouter la sous-tâche.");
        },
      });
  }

  protected toggleSubtask(subtask: SubtaskDto): void {
    if (!subtask.id) return;
    this.subtaskService.toggleComplete(subtask.id).subscribe({
      next: () => this.changed.emit(this.task().id),
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de mettre à jour la sous-tâche.'),
    });
  }

  protected deleteSubtask(subtask: SubtaskDto): void {
    if (!subtask.id) return;
    this.subtaskService.delete(subtask.id).subscribe({
      next: () => this.changed.emit(this.task().id),
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la sous-tâche.'),
    });
  }

  protected addNote(): void {
    const content = this.newNoteContent.trim();
    if (!content) return;

    this.busy.set(true);
    this.error.set(null);
    const taskId = this.task().id;

    this.taskNoteService.create(taskId, { content }).subscribe({
      next: () => {
        this.newNoteContent = '';
        this.busy.set(false);
        this.changed.emit(taskId);
      },
      error: (err) => {
        this.busy.set(false);
        this.error.set(err?.error?.message || "Impossible d'ajouter la note.");
      },
    });
  }

  protected startEditNote(note: TaskNoteDto): void {
    if (!note.id) return;
    this.editingNoteId.set(note.id);
    this.editingNoteContent = note.content;
  }

  protected cancelEditNote(): void {
    this.editingNoteId.set(null);
    this.editingNoteContent = '';
  }

  protected saveEditNote(note: TaskNoteDto): void {
    const content = this.editingNoteContent.trim();
    if (!note.id || !content) return;

    this.taskNoteService.update(note.id, { content }).subscribe({
      next: () => {
        this.cancelEditNote();
        this.changed.emit(this.task().id);
      },
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de modifier la note.'),
    });
  }

  protected deleteNote(note: TaskNoteDto): void {
    if (!note.id) return;
    this.taskNoteService.delete(note.id).subscribe({
      next: () => this.changed.emit(this.task().id),
      error: (err) =>
        this.error.set(err?.error?.message || 'Impossible de supprimer la note.'),
    });
  }
}
