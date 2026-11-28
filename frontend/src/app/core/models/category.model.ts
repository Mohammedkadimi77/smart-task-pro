export interface CategoryRequest {
  name: string;
  color?: string;
  description?: string;
}

export interface CategoryResponse {
  id: number;
  name: string;
  color: string | null;
  description: string | null;
  taskCount: number;
  createdAt: string;
  updatedAt: string;
}
