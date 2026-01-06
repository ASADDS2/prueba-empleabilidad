import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { AppResponseListTaskResponse, AppResponseTaskResponse, CreateTaskRequest } from '../models/task.model';

@Injectable({
  providedIn: 'root'
})
export class TaskService {
  private apiUrl = `${environment.apiUrl}`;

  constructor(private http: HttpClient) {}

  getTasks(projectId: string) {
    return this.http.get<AppResponseListTaskResponse>(`${this.apiUrl}/projects/${projectId}/tasks`);
  }

  createTask(projectId: string, request: CreateTaskRequest) {
    return this.http.post<AppResponseTaskResponse>(`${this.apiUrl}/projects/${projectId}/tasks`, request);
  }

  completeTask(id: string) {
    return this.http.patch<AppResponseTaskResponse>(`${this.apiUrl}/tasks/${id}/complete`, {});
  }
}
