import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LicenseService } from '../../../core/services/license.service';

@Component({
  selector: 'app-license-issue',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Issue New License</h1>
      <a routerLink="/licenses" class="btn btn-secondary">← Back</a>
    </div>

    <div class="card" style="max-width:500px">
      <div class="alert alert-success" *ngIf="success">✅ License issued successfully!</div>
      <div class="alert alert-danger"  *ngIf="errorMsg">{{ errorMsg }}</div>

      <form [formGroup]="form" (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label class="form-label">User ID *</label>
          <input type="number" class="form-control" [class.is-invalid]="isInvalid('userId')"
                 formControlName="userId" placeholder="Enter the user's ID" />
          <div class="invalid-feedback" *ngIf="isInvalid('userId')">User ID is required.</div>
        </div>

        <div class="form-group">
          <label class="form-label">License Class *</label>
          <select class="form-control" [class.is-invalid]="isInvalid('licenseClass')" formControlName="licenseClass">
            <option value="">-- Select Class --</option>
            <option value="A">Class A – Motorcycle</option>
            <option value="B">Class B – Private Car</option>
            <option value="C">Class C – Light Truck</option>
            <option value="D">Class D – Bus / Passenger Vehicle</option>
            <option value="E">Class E – Heavy Truck</option>
          </select>
          <div class="invalid-feedback" *ngIf="isInvalid('licenseClass')">License class is required.</div>
        </div>

        <div class="form-group">
          <label class="form-label">License Type *</label>
          <select class="form-control" [class.is-invalid]="isInvalid('licenseType')" formControlName="licenseType">
            <option value="">-- Select Type --</option>
            <option value="PRIVATE">Private</option>
            <option value="COMMERCIAL">Commercial</option>
            <option value="INTERNATIONAL">International</option>
          </select>
          <div class="invalid-feedback" *ngIf="isInvalid('licenseType')">License type is required.</div>
        </div>

        <div style="display:flex; gap:12px; margin-top:8px">
          <button type="submit" class="btn btn-primary" [disabled]="form.invalid || loading">
            {{ loading ? 'Issuing...' : '🪪 Issue License' }}
          </button>
          <a routerLink="/licenses" class="btn btn-secondary">Cancel</a>
        </div>
      </form>
    </div>
  `
})
export class LicenseIssueComponent {
  form: FormGroup;
  loading  = false;
  success  = false;
  errorMsg = '';

  constructor(private fb: FormBuilder, private licenseService: LicenseService, private router: Router) {
    this.form = this.fb.group({
      userId:       [null, [Validators.required, Validators.min(1)]],
      licenseClass: ['',   Validators.required],
      licenseType:  ['',   Validators.required]
    });
  }

  isInvalid(f: string): boolean { const c = this.form.get(f); return !!(c?.invalid && c.touched); }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true; this.errorMsg = '';
    this.licenseService.issueLicense(this.form.value).subscribe({
      next: () => { this.loading = false; this.success = true; setTimeout(() => this.router.navigate(['/licenses']), 2000); },
      error: err => { this.loading = false; this.errorMsg = err.error?.message || 'Failed to issue license'; }
    });
  }
}
