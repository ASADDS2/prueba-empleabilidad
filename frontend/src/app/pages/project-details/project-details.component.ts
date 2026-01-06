import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProjectService } from '../../services/project.service';
import { TaskService } from '../../services/task.service';
import { Project } from '../../models/project.model';
import { Task } from '../../models/task.model';

@Component({
  selector: 'app-project-details',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  template: `
    <div class="container">
      <div class="mb-6">
        <a routerLink="/dashboard" class="text-primary hover:underline">&larr; Back to Dashboard</a>
      </div>

      <div *ngIf="project()" class="header">
        <div>
          <h1 class="title">{{ project()?.name }}</h1>
          <span class="status-badge" [class.active]="project()?.status === 'ACTIVE'">{{ project()?.status }}</span>
        </div>
        <button *ngIf="project()?.status === 'DRAFT'" (click)="activateProject()" class="btn btn-success">
          Activate Project
        </button>
      </div>

      <div class="grid-layout">
        <div class="tasks-section">
          <div class="card mb-6">
            <h3>Add New Task</h3>
            <form [formGroup]="createTaskForm" (ngSubmit)="createTask()" class="flex gap-2">
              <input type="text" formControlName="title" class="form-input flex-1" placeholder="What needs to be done?">
              <button type="submit" class="btn" [disabled]="createTaskForm.invalid || isCreatingTask">Add</button>
            </form>
          </div>

          <div class="card">
            <h3>Tasks</h3>
            <div *ngIf="tasks().length === 0" class="text-gray-500 py-4">No tasks yet.</div>
            <ul class="task-list">
              <li *ngFor="let task of tasks()" class="task-item">
                <label class="flex items-center gap-3 cursor-pointer">
                  <input type="checkbox" [checked]="task.completed" (change)="completeTask(task)" [disabled]="task.completed" class="checkbox">
                  <span [class.line-through]="task.completed" [class.text-gray-500]="task.completed">{{ task.title }}</span>
                </label>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .mb-6 { margin-bottom: 1.5rem; }
    .text-primary { color: var(--primary-color); text-decoration: none; }
    .status-badge {
      display: inline-block;
      padding: 0.25rem 0.75rem;
      border-radius: 9999px;
      font-size: 0.875rem;
      font-weight: 600;
      background-color: #e5e7eb;
      color: #374151;
      margin-top: 0.5rem;
    }
    .status-badge.active {
      background-color: #d1fae5;
      color: #065f46;
    }
    .btn-success { background-color: #10b981; }
    .btn-success:hover { background-color: #059669; }
    .flex { display: flex; }
    .flex-1 { flex: 1; }
    .gap-2 { gap: 0.5rem; }
    .gap-3 { gap: 0.75rem; }
    .items-center { align-items: center; }
    .task-list { list-style: none; padding: 0; margin: 0; }
    .task-item { padding: 0.75rem 0; border-bottom: 1px solid #e5e7eb; }
    .task-item:last-child { border-bottom: none; }
    .checkbox { width: 1.25rem; height: 1.25rem; }
    .line-through { text-decoration: line-through; }
    .text-gray-500 { color: #6b7280; }
  `]
})
export class ProjectDetailsComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private projectService = inject(ProjectService);
  private taskService = inject(TaskService);
  private fb = inject(FormBuilder);

  projectId = '';
  project = signal<Project | null>(null);
  tasks = signal<Task[]>([]);
  isCreatingTask = false;

  createTaskForm = this.fb.group({
    title: ['', [Validators.required, Validators.minLength(3)]]
  });

  ngOnInit() {
    this.projectId = this.route.snapshot.paramMap.get('id') || '';
    if (this.projectId) {
      this.loadProject();
      this.loadTasks();
    }
  }

  loadProject() {
    this.projectService.getProjects().subscribe(res => {
      const found = res.data.find(p => p.id === this.projectId);
      if (found) this.project.set(found);
    });
  }

  loadTasks() {
    this.taskService.getTasks(this.projectId).subscribe(res => {
      this.tasks.set(res.data);
    });
  }

  activateProject() {
    if (!this.project()) return;
    this.projectService.activateProject(this.projectId).subscribe(res => {
      this.project.set(res.data);
    });
  }

  createTask() {
    if (this.createTaskForm.valid) {
      this.isCreatingTask = true;
      const { title } = this.createTaskForm.value;
      this.taskService.createTask(this.projectId, { title: title! }).subscribe({
        next: (res) => {
          this.tasks.update(tasks => [...tasks, res.data]);
          this.createTaskForm.reset();
          this.isCreatingTask = false;
        },
        error: (err) => {
          console.error('Error creating task', err);
          this.isCreatingTask = false;
        }
      });
    }
  }

  completeTask(task: Task) {
    if (task.completed) return;
    this.taskService.completeTask(task.id).subscribe(res => {
      this.tasks.update(tasks => tasks.map(t => t.id === task.id ? res.data : t));
    });
  }
}
