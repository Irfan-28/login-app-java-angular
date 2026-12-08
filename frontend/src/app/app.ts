import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterOutlet } from '@angular/router';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { AuthService, UserInfo } from './auth.service';

interface LoginResponse {
  success: boolean;
  message: string;
  email: string | null;
}

@Component({
  selector: 'app-root',
  imports: [FormsModule, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  /** Spring Boot API — see backend/src/main/resources/application.properties */
  private readonly apiUrl = 'http://localhost:8080/api/login';

  email = '';
  password = '';

  loading = false;
  errorMessage = '';
  successMessage = '';
  loggedInEmail = '';
  isCallback = false;

  constructor(
    private readonly http: HttpClient,
    private authService: AuthService,
    private readonly cdr: ChangeDetectorRef
  ) {
    this.isCallback = window.location.pathname === '/auth/callback';
  }

  ngOnInit(): void {
    if (!this.isCallback) {
      this.restoreSession();
    }
  }

  private restoreSession(): void {
    this.authService.getMe().subscribe({
      next: (user) => {
        if (user.authenticated) {
          this.successMessage = 'Login Successful';
          this.loggedInEmail = user.email;
          this.cdr.detectChanges();
        }
      }
    });
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.email.trim() || !this.password) {
      this.errorMessage = 'Please enter both email and password.';
      return;
    }

    this.loading = true;

    this.http
      .post<LoginResponse>(this.apiUrl, {
        email: this.email.trim(),
        password: this.password
      })
      .subscribe({
        next: (response) => {
          this.loading = false;
          if (response.success) {
            this.successMessage = response.message;
            this.loggedInEmail = response.email ?? this.email.trim();
            this.password = '';
          } else {
            this.errorMessage = response.message;
          }
        },
        error: (error: HttpErrorResponse) => {
          this.loading = false;
          this.successMessage = '';
          this.errorMessage =
            error.error?.message ??
            'Could not reach the server. Is the backend running on port 8080?';
        }
      });
  }

  signInWithGoogle(): void {
    window.location.href = 'http://localhost:8080/oauth2/authorization/google';
  }

  logout(): void {
    this.authService.logout().subscribe({
      next: () => {
        this.email = '';
        this.password = '';
        this.loggedInEmail = '';
        this.successMessage = '';
        this.errorMessage = '';
        // Also clear session cookie by calling backend logout
        this.http.post(`${this.apiUrl.replace('/login', '')}/logout`, {}, {
          withCredentials: true
        }).subscribe({
          next: () => console.log('Session cleared'),
          error: (err) => console.log('Logout error (expected):', err.status)
        });
      }
    });
  }
}
