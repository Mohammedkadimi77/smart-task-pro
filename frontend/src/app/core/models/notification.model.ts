export type NotificationType =
  | 'DEADLINE_SOON'
  | 'DEADLINE_OVERDUE'
  | 'TASK_COMPLETED'
  | 'SYSTEM';

export interface NotificationResponse {
  id: number;
  title: string;
  message: string;
  type: NotificationType;
  read: boolean;
  taskId: number | null;
  createdAt: string;
}

export interface UnreadCountResponse {
  unreadCount: number;
}
