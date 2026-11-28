export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE' | 'CANCELLED';

export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export interface SubtaskDto {
  id?: number;
  title: string;
  completed: boolean;
  displayOrder?: number;
  taskId?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TaskNoteDto {
  id?: number;
  content: string;
  taskId?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface TaskRequest {
  title: string;
  description?: string;
  status?: TaskStatus;
  priority?: TaskPriority;
  dueDate?: string | null;
  categoryId?: number | null;
}

export interface TaskResponse {
  id: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate: string | null;
  completedAt: string | null;
  categoryId: number | null;
  categoryName: string | null;
  categoryColor: string | null;
  subtasks: SubtaskDto[];
  notes: TaskNoteDto[];
  createdAt: string;
  updatedAt: string;
}
