import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="auth-container">
      <div class="auth-card">
        <div class="auth-header">
          <span class="auth-icon">🚗</span>
          <h1>Create Account</h1>
          <p>Vehicle Registration & Licensing System</p>
        </div>

        <div class="alert alert-success" *ngIf="successMessage">{{ successMessage }}</div>
        <div class="alert alert-danger"  *ngIf="errorMessage">{{ errorMessage }}</div>

        <form [formGroup]="registerForm" (ngSubmit)="onSubmit()">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">First Name *</label>
              <input type="text" class="form-control" [class.is-invalid]="isInvalid('firstName')"
                     formControlName="firstName" placeholder="First name" />
              <div class="invalid-feedback" *ngIf="isInvalid('firstName')">First name is required</div>
            </div>
            <div class="form-group">
              <label class="form-label">Last Name *</label>
              <input type="text" class="form-control" [class.is-invalid]="isInvalid('lastName')"
                     formControlName="lastName" placeholder="Last name" />
              <div class="invalid-feedback" *ngIf="isInvalid('lastName')">Last name is required</div>
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Username *</label>
            <input type="text" class="form-control" [class.is-invalid]="isInvalid('username')"
                   formControlName="username" placeholder="Choose a username (min. 4 chars)" />
            <div class="invalid-feedback" *ngIf="isInvalid('username')">Username must be at least 4 characters and contain only letters, numbers, and underscores</div>
          </div>

          <div class="form-group">
            <label class="form-label">Email *</label>
            <input type="email" class="form-control" [class.is-invalid]="isInvalid('email')"
                   formControlName="email" placeholder="your@email.com" />
            <div class="invalid-feedback" *ngIf="isInvalid('email')">Valid email is required</div>
          </div>

          <div class="form-group">
            <label class="form-label">Password *</label>
            <input type="password" class="form-control" [class.is-invalid]="isInvalid('password')"
                   formControlName="password" placeholder="Min. 6 characters" />
            <div class="invalid-feedback" *ngIf="isInvalid('password')">Password is required (min. 6 characters)</div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">National ID *</label>
              <input type="text" class="form-control" [class.is-invalid]="isInvalid('nationalId')"
                     formControlName="nationalId" placeholder="14-digit national ID number" maxlength="14" />
              <div class="invalid-feedback" *ngIf="isInvalid('nationalId')">National ID must be exactly 14 digits</div>
            </div>
            <div class="form-group">
              <label class="form-label">Phone Number *</label>
              <input type="tel" class="form-control" [class.is-invalid]="isInvalid('phoneNumber')"
                     formControlName="phoneNumber" placeholder="e.g. 01012345678" maxlength="11" />
              <div class="invalid-feedback" *ngIf="isInvalid('phoneNumber')">Enter a valid Egyptian phone number (e.g. 01012345678)</div>
            </div>
          </div>

          <button type="submit" class="btn btn-primary" style="width:100%"
                  [disabled]="registerForm.invalid || loading">
            {{ loading ? 'Creating account...' : 'Create Account' }}
          </button>
        </form>

        <div class="auth-footer">
          Already have an account? <a routerLink="/auth/login">Sign in</a>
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
      max-width: 480px;
      box-shadow: 0 8px 32px rgba(0,0,0,.2);
    }
    .auth-header { text-align: center; margin-bottom: 28px; }
    .auth-icon   { font-size: 40px; }
    .auth-header h1 { font-size: 22px; font-weight: 500; margin: 8px 0 4px; }
    .auth-header p  { color: #5f6368; font-size: 13px; }
    .auth-footer {
      text-align: center;
      margin-top: 16px;
      font-size: 13px;
      color: #5f6368;
    }
    .auth-footer a { color: #1a73e8; text-decoration: none; font-weight: 500; }
  `]
})
export class RegisterComponent {
  registerForm: FormGroup;
  loading = false;
  successMessage = '';
  errorMessage   = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      firstName:   ['', [Validators.required, Validators.maxLength(100)]],
      lastName:    ['', [Validators.required, Validators.maxLength(100)]],
      username:    ['', [Validators.required, Validators.minLength(4), Validators.maxLength(50), Validators.pattern(/^[a-zA-Z0-9_]+$/)]],
      email:       ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
      password:    ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
      nationalId:  ['', [Validators.required, Validators.pattern(/^\d{14}$/)]],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^01[0125]\d{8}$/)]]
    });
  }

  isInvalid(field: string): boolean {
    const ctrl = this.registerForm.get(field);
    return !!(ctrl?.invalid && ctrl?.touched);
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.errorMessage   = '';
    this.successMessage = '';

    this.authService.register(this.registerForm.value).subscribe({
      next: (res) => {
        this.loading = false;
        this.successMessage = res.message || 'Account created! Please login.';

        this.registerForm.disable();

        setTimeout(() => {
          this.router.navigate(['/auth/login']);
        }, 2000);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Registration failed. Please try again.';
      }
    });
  }
}
