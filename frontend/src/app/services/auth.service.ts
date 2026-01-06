import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { LoginRequest, RegisterRequest, AppResponseAuthResponse } from '../models/auth.model';
import { tap } from 'rxjs/operators';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  currentUser = signal<string | null>(this.getToken());

  constructor(private http: HttpClient, private router: Router) {}

  login(request: LoginRequest) {
    return this.http.post<AppResponseAuthResponse>(`${this.apiUrl}/login`, request).pipe(
      tap(response => {
        if (response.data?.token) {
          this.setToken(response.data.token);
          this.currentUser.set(response.data.username || '');
        }
      })
    );
  }

  register(request: RegisterRequest) {
    return this.http.post<AppResponseAuthResponse>(`${this.apiUrl}/register`, request).pipe(
      tap(response => {
        if (response.data?.token) {
          this.setToken(response.data.token);
          this.currentUser.set(response.data.username || '');
        }
      })
    );
  }

  logout() {
    localStorage.removeItem('token');
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  private setToken(token: string) {
    localStorage.setItem('token', token);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
