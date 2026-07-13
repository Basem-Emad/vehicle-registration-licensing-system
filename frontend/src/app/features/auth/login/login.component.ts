import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <span class="auth-icon">🚗</span>
          <h1>VRLS Login</h1>
          <p>Vehicle Registration & Licensing System</p>
        </div>

        <div class="alert alert-danger" *ngIf="errorMessage">
          {{ errorMessage }}
        </div>

        <form [formGroup]="loginForm" (ngSubmit)="onSubmit()">
          <div class="form-group">
            <label class="form-label">Username</label>
            <input
              type="text"
              class="form-control"
              [class.is-invalid]="isInvalid('username')"
              formControlName="username"
              placeholder="Enter your username"
            />
            <div class="invalid-feedback" *ngIf="isInvalid('username')">
              Username is required (min. 4 characters)
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Password</label>
            <input
              type="password"
              class="form-control"
              [class.is-invalid]="isInvalid('password')"
              formControlName="password"
              placeholder="Enter your password"
            />
            <div class="invalid-feedback" *ngIf="isInvalid('password')">
              Password is required (min. 6 characters)
            </div>
          </div>

          <button
            type="submit"
            class="btn btn-primary"
            style="width:100%"
            [disabled]="loginForm.invalid || loading"
          >
            <span class="spinner" *ngIf="loading" style="width:16px;height:16px;display:inline-block"></span>
            {{ loading ? 'Signing in...' : 'Sign In' }}
          </button>
        </form>

        <div class="auth-footer">
          Don't have an account?
          <a routerLink="/auth/register">Register here</a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .auth-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
      padding: 20px;
      margin: -20px;
    }
    .auth-card {
      background: #fff;
      border-radius: 12px;
      padding: 40px;
      width: 100%;
      max-width: 420px;
      box-shadow: 0 8px 32px rgba(0,0,0,.2);
    }
    .auth-header {
      text-align: center;
      margin-bottom: 32px;
    }
    .auth-icon { font-size: 48px; }
    .auth-header h1 { font-size: 24px; font-weight: 500; color: #202124; margin: 8px 0 4px; }
    .auth-header p  { color: #5f6368; font-size: 13px; }
    .auth-footer {
      text-align: center;
      margin-top: 20px;
      font-size: 13px;
      color: #5f6368;
    }
    .auth-footer a { color: #1a73e8; text-decoration: none; font-weight: 500; }
  `]
})
export class LoginComponent {
  loginForm: FormGroup;
  loading = false;
  errorMessage = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(4)]],
      password: ['', [Validators.required, Validators.minLength(6)]]
    });
  }

  isInvalid(field: string): boolean {
    const ctrl = this.loginForm.get(field);
    return !!(ctrl?.invalid && ctrl?.touched);
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.authService.login(this.loginForm.value).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate([this.authService.getHomeRoute()]);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Invalid username or password';
      }
    });
  }
}
