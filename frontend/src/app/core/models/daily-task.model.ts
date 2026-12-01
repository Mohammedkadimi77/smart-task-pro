export interface DailyTaskRequest {
  title: string;
  taskDate: string;
  completed?: boolean;
}

export interface DailyTaskResponse {
  id: number;
  title: string;
  taskDate: string;
  completed: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface DailyProgressResponse {
  date: string;
  totalTasks: number;
  completedTasks: number;
  completionPercentage: number;
  level: number;
}
