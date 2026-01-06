import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  template: `
    <div class="register-container">
      <div class="card register-card">
        <div class="brand text-center mb-6">
          <svg class="logo-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <h1 class="brand-title">ProjectManager</h1>
        </div>
        <h2 class="text-center mb-6">Create Account</h2>
        <form [formGroup]="registerForm" (ngSubmit)="onSubmit()">
          <div class="input-group">
            <label class="input-label" for="username">Username</label>
            <input id="username" type="text" formControlName="username" class="form-input" placeholder="Choose a username">
            <div *ngIf="registerForm.get('username')?.touched && registerForm.get('username')?.invalid" class="error-msg">
              Username is required (min 3 chars)
            </div>
          </div>

          <div class="input-group">
            <label class="input-label" for="email">Email</label>
            <input id="email" type="email" formControlName="email" class="form-input" placeholder="Enter your email">
            <div *ngIf="registerForm.get('email')?.touched && registerForm.get('email')?.invalid" class="error-msg">
              Valid email is required
            </div>
          </div>
          
          <div class="input-group">
            <label class="input-label" for="password">Password</label>
            <input id="password" type="password" formControlName="password" class="form-input" placeholder="Create a password">
            <div *ngIf="registerForm.get('password')?.touched && registerForm.get('password')?.invalid" class="error-msg">
              Password is required (min 6 chars)
            </div>
          </div>

          <div *ngIf="errorMessage" class="error-banner">
            {{ errorMessage }}
          </div>

          <button type="submit" class="btn w-full" [disabled]="registerForm.invalid || isLoading">
            {{ isLoading ? 'Creating Account...' : 'Register' }}
          </button>

          <div class="mt-4 text-center">
            <span class="text-gray-600">Already have an account? </span>
            <a routerLink="/login" class="text-primary hover:underline">Login</a>
          </div>
        </form>
      </div>
    </div>
  `,
  styles: [`
    .register-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background-color: #f9fafb;
    }
    .register-card {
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
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  registerForm = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  isLoading = false;
  errorMessage = '';

  onSubmit() {
    if (this.registerForm.valid) {
      this.isLoading = true;
      this.errorMessage = '';
      const { username, email, password } = this.registerForm.value;
      
      this.authService.register({ username: username!, email: email!, password: password! }).subscribe({
        next: () => {
          this.router.navigate(['/dashboard']);
        },
        error: (err) => {
          this.isLoading = false;
          this.errorMessage = err.error?.message || 'Registration failed. Please try again.';
          console.error('Register error', err);
        }
      });
    }
  }
}
