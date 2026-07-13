import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { InspectionService } from '../../../core/services/inspection.service';

@Component({
  selector: 'app-inspection-schedule',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Schedule Vehicle Inspection</h1>
      <a routerLink="/inspections" class="btn btn-secondary">← Back</a>
    </div>

    <div class="card" style="max-width:560px">
      <div class="alert alert-success" *ngIf="success">✅ Inspection scheduled successfully!</div>
      <div class="alert alert-danger"  *ngIf="errorMsg">{{ errorMsg }}</div>

      <form [formGroup]="form" (ngSubmit)="onSubmit()">
        <div class="form-group">
          <label class="form-label">Vehicle ID *</label>
          <input type="number" class="form-control" [class.is-invalid]="isInvalid('vehicleId')"
                 formControlName="vehicleId" placeholder="Enter the vehicle ID" />
          <div class="invalid-feedback" *ngIf="isInvalid('vehicleId')">Vehicle ID is required.</div>
        </div>

        <div class="form-group">
          <label class="form-label">Inspection Type *</label>
          <select class="form-control" [class.is-invalid]="isInvalid('inspectionType')" formControlName="inspectionType">
            <option value="">-- Select Type --</option>
            <option value="Periodic">Periodic (Annual)</option>
            <option value="Pre-Registration">Pre-Registration</option>
            <option value="Post-Accident">Post-Accident</option>
            <option value="Emission">Emission Check</option>
            <option value="Safety">Safety Check</option>
          </select>
          <div class="invalid-feedback" *ngIf="isInvalid('inspectionType')">Inspection type is required.</div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Appointment Date *</label>
            <input type="date" class="form-control" [class.is-invalid]="isInvalid('appointmentDate')"
                   formControlName="appointmentDate" [min]="today" />
            <div class="invalid-feedback" *ngIf="isInvalid('appointmentDate')">Appointment date is required.</div>
          </div>
          <div class="form-group">
            <label class="form-label">Appointment Time *</label>
            <input type="time" class="form-control" [class.is-invalid]="isInvalid('appointmentTime')"
                   formControlName="appointmentTime" />
            <div class="invalid-feedback" *ngIf="isInvalid('appointmentTime')">Appointment time is required.</div>
          </div>
        </div>

        <div style="display:flex; gap:12px; margin-top:8px">
          <button type="submit" class="btn btn-primary" [disabled]="form.invalid || loading">
            {{ loading ? 'Scheduling...' : '📅 Schedule Inspection' }}
          </button>
          <a routerLink="/inspections" class="btn btn-secondary">Cancel</a>
        </div>
      </form>
    </div>
  `
})
export class InspectionScheduleComponent implements OnInit {
  form: FormGroup;
  loading  = false;
  success  = false;
  errorMsg = '';
  today    = new Date().toISOString().split('T')[0];

  constructor(
    private fb: FormBuilder,
    private inspectionService: InspectionService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.form = this.fb.group({
      vehicleId:       [null, [Validators.required, Validators.min(1)]],
      inspectionType:  ['',   Validators.required],
      appointmentDate: ['',   Validators.required],
      appointmentTime: ['',   Validators.required]
    });
  }

  ngOnInit(): void {
    // Pre-fill vehicleId from query param (if navigated from vehicle detail)
    const vehicleId = this.route.snapshot.queryParamMap.get('vehicleId');
    if (vehicleId) {
      this.form.patchValue({ vehicleId: Number(vehicleId) });
    }
  }

  isInvalid(f: string): boolean { const c = this.form.get(f); return !!(c?.invalid && c.touched); }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true; this.errorMsg = '';
    this.inspectionService.scheduleInspection(this.form.value).subscribe({
      next: () => {
        this.loading = false; this.success = true;
        setTimeout(() => this.router.navigate(['/inspections']), 2000);
      },
      error: err => { this.loading = false; this.errorMsg = err.error?.message || 'Scheduling failed'; }
    });
  }
}
