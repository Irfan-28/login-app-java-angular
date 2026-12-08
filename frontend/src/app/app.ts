import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

interface LoginResponse {
  success: boolean;
  message: string;
  email: string | null;
}

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  /** Spring Boot API — see backend/src/main/resources/application.properties */
  private readonly apiUrl = 'http://localhost:8080/api/login';

  email = '';
  password = '';

  loading = false;
  errorMessage = '';
  successMessage = '';
  loggedInEmail = '';

  constructor(private readonly http: HttpClient) {}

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

  logout(): void {
    this.email = '';
    this.password = '';
    this.loggedInEmail = '';
    this.successMessage = '';
    this.errorMessage = '';
  }
}
