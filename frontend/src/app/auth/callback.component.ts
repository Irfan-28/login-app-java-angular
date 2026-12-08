import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-callback',
  standalone: true,
  template: `
    <div class="page">
      <div class="card">
        <div class="callback-container">
          <div class="spinner"></div>
          <div class="status-message">Logging in...</div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .page {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 24px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    .card {
      width: 100%;
      max-width: 400px;
      background: #ffffff;
      border-radius: 18px;
      padding: 34px 30px;
      box-shadow: 0 24px 50px rgba(15, 23, 42, 0.28);
      text-align: center;
    }

    .callback-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 20px;
    }

    .spinner {
      width: 40px;
      height: 40px;
      border: 4px solid #e2e8f0;
      border-top-color: #4f46e5;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }

    @keyframes spin {
      to { transform: rotate(360deg); }
    }

    .status-message {
      font-size: 18px;
      font-weight: 600;
      color: #0f172a;
    }
  `]
})
export class CallbackComponent implements OnInit {
  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    const params = new URLSearchParams(window.location.search);
    const code = params.get('code');

    console.log('[Callback] Code:', code);

    if (!code) {
      console.error('[Callback] No code in URL');
      window.location.href = '/';
      return;
    }

    this.authService.exchangeCode(code).subscribe({
      next: (response) => {
        console.log('[Callback] Exchange successful:', response.email);
        this.authService.setToken(response.accessToken);
        console.log('[Callback] Token saved, redirecting...');
        window.location.href = '/';
      },
      error: (err) => {
        console.error('[Callback] Exchange failed:', err);
        window.location.href = '/';
      }
    });
  }
}
