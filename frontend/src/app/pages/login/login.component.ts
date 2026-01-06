import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  template: `
    <div class="login-container">
      <div class="card login-card">
        <div class="brand text-center mb-6">
          <svg class="logo-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <h1 class="brand-title">ProjectManager</h1>
        </div>
        <h2 class="text-center mb-6">Welcome Back</h2>
        <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
          <div class="input-group">
            <label class="input-label" for="username">Username</label>
            <input id="username" type="text" formControlName="username" class="form-input" placeholder="Enter your username">
            <div *ngIf="loginForm.get('username')?.touched && loginForm.get('username')?.invalid" class="error-msg">
              Username is required
            </div>
          </div>
          
          <div class="input-group">
            <label class="input-label" for="password">Password</label>
            <input id="password" type="password" formControlName="password" class="form-input" placeholder="Enter your password">
            <div *ngIf="loginForm.get('password')?.touched && loginForm.get('password')?.invalid" class="error-msg">
              Password is required
            </div>
          </div>

          <div *ngIf="errorMessage" class="error-banner">
            {{ errorMessage }}
          </div>

          <button type="submit" class="btn w-full" [disabled]="loginForm.invalid || isLoading">
            {{ isLoading ? 'Logging in...' : 'Login' }}
          </button>

          <div class="mt-4 text-center">
            <span class="text-gray-600">Don't have an account? </span>
            <a routerLink="/register" class="text-primary hover:underline">Register</a>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .login-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #f9fafb;
    }
    .login-card {
      width: 100%;
      max-width: 400px;
    }
    .brand { display: flex; flex-direction: column; align-items: center; gap: 0.5rem; }
    .logo-icon { width: 3rem; height: 3rem; color: var(--primary-color); }
    .brand-title { font-size: 1.5rem; font-weight: 700; color: #111827; margin: 0; }
    .text-center { text-align: center; }
    .mb-6 { margin-bottom: 1.5rem; }
    .w-full { width: 100%; }
    .mt-4 { margin-top: 1rem; }
    .text-primary { color: var(--primary-color); text-decoration: none; }
    .text-gray-600 { color: #4b5563; }
    .error-banner {
      background-color: #fee2e2;
      color: #b91c1c;
      padding: 0.75rem;
      border-radius: 0.375rem;
      margin-bottom: 1rem;
      font-size: 0.875rem;
    }
  `]
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  loginForm = this.fb.group({
    username: ['', Validators.required],
    password: ['', Validators.required]
  });

  isLoading = false;
  errorMessage = '';

  onSubmit() {
    if (this.loginForm.valid) {
      this.isLoading = true;
      this.errorMessage = '';
      const { username, password } = this.loginForm.value;
      
      this.authService.login({ username: username!, password: password! }).subscribe({
        next: () => {
          this.router.navigate(['/dashboard']);
        },
        error: (err) => {
          this.isLoading = false;
          this.errorMessage = err.error?.message || 'Invalid credentials. Please try again.';
          console.error('Login error', err);
        }
      });
    }
  }
}
