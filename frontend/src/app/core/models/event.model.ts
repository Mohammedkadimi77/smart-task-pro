export interface EventCategoryRequest {
  name: string;
  color?: string;
  description?: string;
}

export interface EventCategoryResponse {
  id: number;
  name: string;
  color: string | null;
  description: string | null;
  eventCount: number;
  createdAt: string;
  updatedAt: string;
}

export interface EventRequest {
  title: string;
  description?: string;
  location?: string;
  eventDate: string;
  eventCategoryId?: number | null;
}

export interface EventResponse {
  id: number;
  title: string;
  description: string | null;
  location: string | null;
  eventDate: string;
  remainingSeconds: number;
  eventCategoryId: number | null;
  eventCategoryName: string | null;
  eventCategoryColor: string | null;
  createdAt: string;
  updatedAt: string;
}
