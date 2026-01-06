export interface Task {
  id: string;
  title: string;
  completed: boolean;
  projectId: string;
}

export interface CreateTaskRequest {
  title: string;
}

export interface AppResponseListTaskResponse {
  status: string;
  message: string;
  data: Task[];
}

export interface AppResponseTaskResponse {
  status: string;
  message: string;
  data: Task;
}
