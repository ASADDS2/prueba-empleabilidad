import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { AppResponseListProjectResponse, AppResponseProjectResponse, CreateProjectRequest } from '../models/project.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectService {
  private apiUrl = `${environment.apiUrl}/projects`;

  constructor(private http: HttpClient) {}

  getProjects() {
    return this.http.get<AppResponseListProjectResponse>(this.apiUrl);
  }

  createProject(request: CreateProjectRequest) {
    return this.http.post<AppResponseProjectResponse>(this.apiUrl, request);
  }

  activateProject(id: string) {
    return this.http.patch<AppResponseProjectResponse>(`${this.apiUrl}/${id}/activate`, {});
  }
}
