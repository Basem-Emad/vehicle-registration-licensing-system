import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { FineService } from '../../../core/services/fine.service';

@Component({
  selector: 'app-fine-issue',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Issue Traffic Fine</h1>
      <a routerLink="/fines" class="btn btn-secondary">← Back</a>
    </div>

    <div class="card" style="max-width:600px">
      <div class="alert alert-success" *ngIf="success">
        ✅ Fine issued successfully! Fine #{{ issuedFineNumber }}
      </div>
      <div class="alert alert-danger" *ngIf="errorMsg">{{ errorMsg }}</div>

      <form [formGroup]="form" (ngSubmit)="onSubmit()">

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Vehicle ID *</label>
            <input type="number" class="form-control" [class.is-invalid]="isInvalid('vehicleId')"
                   formControlName="vehicleId" placeholder="Enter vehicle ID" />
            <div class="invalid-feedback" *ngIf="isInvalid('vehicleId')">Vehicle ID is required.</div>
          </div>
          <div class="form-group">
            <label class="form-label">User ID *</label>
            <input type="number" class="form-control" [class.is-invalid]="isInvalid('userId')"
                   formControlName="userId" placeholder="Enter user ID" />
            <div class="invalid-feedback" *ngIf="isInvalid('userId')">User ID is required.</div>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">Violation Type *</label>
          <select class="form-control" [class.is-invalid]="isInvalid('violationType')"
                  formControlName="violationType">
            <option value="">-- Select Violation --</option>
            <option value="SPEEDING">Speeding</option>
            <option value="RED_LIGHT">Running Red Light</option>
            <option value="NO_SEATBELT">No Seatbelt</option>
            <option value="ILLEGAL_PARKING">Illegal Parking</option>
            <option value="DRUNK_DRIVING">Drunk Driving</option>
            <option value="EXPIRED_LICENSE">Expired License</option>
            <option value="NO_INSURANCE">No Insurance</option>
            <option value="RECKLESS_DRIVING">Reckless Driving</option>
            <option value="MOBILE_PHONE">Using Mobile Phone While Driving</option>
            <option value="OTHER">Other</option>
          </select>
          <div class="invalid-feedback" *ngIf="isInvalid('violationType')">Violation type is required.</div>
        </div>

        <div class="form-group">
          <label class="form-label">Violation Description</label>
          <textarea class="form-control" formControlName="violationDescription" rows="3"
                    placeholder="Provide additional details about the violation..."></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Fine Amount (USD) *</label>
            <input type="number" step="0.01" min="0.01" class="form-control"
                   [class.is-invalid]="isInvalid('amount')"
                   formControlName="amount" placeholder="e.g. 150.00" />
            <div class="invalid-feedback" *ngIf="isInvalid('amount')">
              Amount must be a positive number.
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Due Date *</label>
            <input type="date" class="form-control" [class.is-invalid]="isInvalid('dueDate')"
                   formControlName="dueDate" [min]="tomorrow" />
            <div class="invalid-feedback" *ngIf="isInvalid('dueDate')">Due date is required (must be in future).</div>
          </div>
        </div>

        <div style="display:flex; gap:12px; margin-top:8px">
          <button type="submit" class="btn btn-danger" [disabled]="form.invalid || loading">
            {{ loading ? 'Issuing...' : '📝 Issue Fine' }}
          </button>
          <a routerLink="/fines" class="btn btn-secondary">Cancel</a>
        </div>
      </form>
    </div>
  `
})
export class FineIssueComponent {
  form: FormGroup;
  loading         = false;
  success         = false;
  errorMsg        = '';
  issuedFineNumber = '';
  tomorrow        = (() => {
    const d = new Date(); d.setDate(d.getDate() + 1);
    return d.toISOString().split('T')[0];
  })();

  constructor(private fb: FormBuilder, private fineService: FineService, private router: Router) {
    this.form = this.fb.group({
      vehicleId:           [null, [Validators.required, Validators.min(1)]],
      userId:              [null, [Validators.required, Validators.min(1)]],
      violationType:       ['',   Validators.required],
      violationDescription:[''],
      amount:              [null, [Validators.required, Validators.min(0.01)]],
      dueDate:             ['',   Validators.required]
    });
  }

  isInvalid(f: string): boolean {
    const c = this.form.get(f);
    return !!(c?.invalid && c.touched);
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true;
    this.errorMsg = '';

    this.fineService.issueFine(this.form.value).subscribe({
      next: res => {
        this.loading = false;
        this.success = true;
        this.issuedFineNumber = res.data?.fineNumber || '';

        this.form.reset({
          vehicleId: null,
          userId: null,
          violationType: '',
          violationDescription: '',
          amount: null,
          dueDate: this.tomorrow
        });

        this.form.disable();

        setTimeout(() => {
          this.router.navigate(['/fines']);
        }, 3000);
      },
      error: err => {
        this.loading  = false;
        this.errorMsg = err.error?.message || 'Failed to issue fine.';
      }
    });
  }
}
