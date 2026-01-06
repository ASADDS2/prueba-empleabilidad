import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProjectService } from '../../services/project.service';
import { AuthService } from '../../services/auth.service';
import { Project } from '../../models/project.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, ReactiveFormsModule],
  template: `
    <div class="container">
      <div class="header">
        <div class="brand">
          <svg class="logo-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <h1 class="title">ProjectManager</h1>
        </div>
        <button (click)="logout()" class="btn btn-secondary">Logout</button>
      </div>

      <div class="mb-8">
        <button (click)="showCreateForm = !showCreateForm" class="btn">
          {{ showCreateForm ? 'Cancel' : '+ New Project' }}
        </button>

        <div *ngIf="showCreateForm" class="card mt-4 max-w-md">
          <form [formGroup]="createProjectForm" (ngSubmit)="createProject()">
            <div class="input-group">
              <label class="input-label">Project Name</label>
              <input type="text" formControlName="name" class="form-input" placeholder="e.g. Website Redesign">
            </div>
            <button type="submit" class="btn" [disabled]="createProjectForm.invalid || isCreating">
              {{ isCreating ? 'Creating...' : 'Create Project' }}
            </button>
          </form>
        </div>
      </div>

      <div class="grid">
        <div *ngFor="let project of projects()" class="card project-card" [routerLink]="['/projects', project.id]">
          <h3>{{ project.name }}</h3>
          <span class="status-badge" [class.active]="project.status === 'ACTIVE'">{{ project.status }}</span>
        </div>
      </div>

      <div *ngIf="projects().length === 0 && !isLoading" class="text-center text-gray-500 mt-8">
        No projects found. Create one to get started!
      </div>
    </div>
  `,
  styles: [`
    .brand { display: flex; align-items: center; gap: 0.75rem; }
    .logo-icon { width: 2rem; height: 2rem; color: var(--primary-color); }
    .title { font-size: 1.5rem; font-weight: 700; color: #111827; margin: 0; }
    .mb-8 { margin-bottom: 2rem; }
    .mt-4 { margin-top: 1rem; }
    .max-w-md { max-width: 28rem; }
    .grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 1.5rem;
    }
    .project-card {
      cursor: pointer;
      transition: transform 0.2s, box-shadow 0.2s;
    }
    .project-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
    }
    .status-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      border-radius: 9999px;
      font-size: 0.75rem;
      font-weight: 600;
      background-color: #e5e7eb;
      color: #374151;
      margin-top: 0.5rem;
    }
    .status-badge.active {
      background-color: #d1fae5;
      color: #065f46;
    }
  `]
})
export class DashboardComponent implements OnInit {
  private projectService = inject(ProjectService);
  private authService = inject(AuthService);
  private fb = inject(FormBuilder);

  projects = signal<Project[]>([]);
  isLoading = false;
  isCreating = false;
  showCreateForm = false;

  createProjectForm = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(3)]]
  });

  ngOnInit() {
    this.loadProjects();
  }

  loadProjects() {
    this.isLoading = true;
    this.projectService.getProjects().subscribe({
      next: (res) => {
        this.projects.set(res.data);
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Error loading projects', err);
        this.isLoading = false;
      }
    });
  }

  createProject() {
    if (this.createProjectForm.valid) {
      this.isCreating = true;
      const { name } = this.createProjectForm.value;
      this.projectService.createProject({ name: name! }).subscribe({
        next: (res) => {
          this.projects.update(projects => [...projects, res.data]);
          this.isCreating = false;
          this.showCreateForm = false;
          this.createProjectForm.reset();
        },
        error: (err) => {
          console.error('Error creating project', err);
          this.isCreating = false;
        }
      });
    }
  }

  logout() {
    this.authService.logout();
  }
}
