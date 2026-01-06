export interface Project {
  id: string;
  name: string;
  status: 'DRAFT' | 'ACTIVE';
  ownerId: string;
}

export interface CreateProjectRequest {
  name: string;
}

export interface AppResponseListProjectResponse {
  status: string;
  message: string;
  data: Project[];
}

export interface AppResponseProjectResponse {
  status: string;
  message: string;
  data: Project;
}
