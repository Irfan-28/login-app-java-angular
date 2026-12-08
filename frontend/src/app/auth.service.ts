import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface UserInfo {
  authenticated: boolean;
  email: string;
  name: string;
  provider: string;
}

export interface TokenResponse {
  accessToken: string;
  expiresIn: number;
  email: string;
  name: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getMe(): Observable<UserInfo> {
    return this.http.get<UserInfo>(`${this.apiUrl}/me`, {
      withCredentials: true
    }).pipe(
      catchError(() => of({ authenticated: false, email: '', name: '', provider: '' }))
    );
  }

  exchangeCode(code: string): Observable<TokenResponse> {
    return this.http.post<TokenResponse>(`${this.apiUrl}/auth/exchange`, { code }, {
      withCredentials: true
    });
  }

  logout(): Observable<void> {
    sessionStorage.removeItem('accessToken');
    // Clear JWT token and return success (don't call backend)
    return of(undefined);
  }

  setToken(token: string): void {
    sessionStorage.setItem('accessToken', token);
  }

  clearToken(): void {
    sessionStorage.removeItem('accessToken');
  }

  hasToken(): boolean {
    return !!sessionStorage.getItem('accessToken');
  }
}
