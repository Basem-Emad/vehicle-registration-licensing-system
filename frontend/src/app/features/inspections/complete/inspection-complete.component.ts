import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { InspectionService } from '../../../core/services/inspection.service';
import { InspectionResponse } from '../../../core/models/inspection.model';

@Component({
  selector: 'app-inspection-complete',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Complete Inspection</h1>
      <a routerLink="/inspections" class="btn btn-secondary">← Back</a>
    </div>

    <div class="loading-overlay" *ngIf="loadingInspection"><div class="spinner"></div></div>

    <ng-container *ngIf="inspection && !loadingInspection">
      <!-- Inspection Info -->
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">📋 Inspection #{{ inspection.id }}</h2>
          <span class="badge badge-info">{{ inspection.status }}</span>
        </div>
        <div class="detail-grid">
          <div class="detail-item"><span class="detail-label">Vehicle ID</span>{{ inspection.vehicleId }}</div>
          <div class="detail-item"><span class="detail-label">Inspector</span>{{ inspection.inspectorName }}</div>
          <div class="detail-item"><span class="detail-label">Inspection Date</span>{{ inspection.inspectionDate }}</div>
        </div>
      </div>

      <!-- Complete Form -->
      <div class="card" style="max-width:640px">
        <div class="card-header"><h2 class="card-title">✅ Record Inspection Result</h2></div>

        <div class="alert alert-success" *ngIf="success">✅ Inspection completed successfully!</div>
        <div class="alert alert-danger"  *ngIf="errorMsg">{{ errorMsg }}</div>

        <form [formGroup]="form" (ngSubmit)="onSubmit()">
          <!-- Pass/Fail -->
          <div class="form-group">
            <label class="form-label">Result *</label>
            <div style="display:flex; gap:16px; margin-top:8px">
              <label style="display:flex; align-items:center; gap:8px; cursor:pointer">
                <input type="radio" formControlName="isPassed" [value]="true" />
                <span class="badge badge-success" style="font-size:14px; padding:6px 14px">✅ PASSED</span>
              </label>
              <label style="display:flex; align-items:center; gap:8px; cursor:pointer">
                <input type="radio" formControlName="isPassed" [value]="false" />
                <span class="badge badge-danger" style="font-size:14px; padding:6px 14px">❌ FAILED</span>
              </label>
            </div>
            <div class="invalid-feedback" *ngIf="isInvalid('isPassed')" style="display:block">Result is required.</div>
          </div>

          <!-- Brakes, Tires, Lights -->
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Brakes Condition *</label>
              <select class="form-control" [class.is-invalid]="isInvalid('brakesCondition')" formControlName="brakesCondition">
                <option value="">-- Select --</option>
                <option value="Excellent">Excellent</option>
                <option value="Good">Good</option>
                <option value="Fair">Fair</option>
                <option value="Poor">Poor</option>
                <option value="Needs Replacement">Needs Replacement</option>
              </select>
              <div class="invalid-feedback" *ngIf="isInvalid('brakesCondition')">Brakes condition is required.</div>
            </div>
            <div class="form-group">
              <label class="form-label">Tires Condition *</label>
              <select class="form-control" [class.is-invalid]="isInvalid('tiresCondition')" formControlName="tiresCondition">
                <option value="">-- Select --</option>
                <option value="Excellent">Excellent</option>
                <option value="Good">Good</option>
                <option value="Fair">Fair</option>
                <option value="Poor">Poor</option>
                <option value="Needs Replacement">Needs Replacement</option>
              </select>
              <div class="invalid-feedback" *ngIf="isInvalid('tiresCondition')">Tires condition is required.</div>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Lights Condition *</label>
              <select class="form-control" [class.is-invalid]="isInvalid('lightsCondition')" formControlName="lightsCondition">
                <option value="">-- Select --</option>
                <option value="Excellent">Excellent</option>
                <option value="Good">Good</option>
                <option value="Fair">Fair</option>
                <option value="Poor">Poor</option>
                <option value="Needs Replacement">Needs Replacement</option>
              </select>
              <div class="invalid-feedback" *ngIf="isInvalid('lightsCondition')">Lights condition is required.</div>
            </div>
            <div class="form-group">
              <label class="form-label">Emission Level (g/km) *</label>
              <input type="number" step="0.01" min="0" max="999.99" class="form-control"
                     [class.is-invalid]="isInvalid('emissionLevel')"
                     formControlName="emissionLevel" placeholder="e.g. 12.50" />
              <div class="invalid-feedback" *ngIf="isInvalid('emissionLevel')">Emission level is required.</div>
            </div>
          </div>

          <!-- Remarks -->
          <div class="form-group">
            <label class="form-label">Remarks / Notes</label>
            <textarea class="form-control" formControlName="remarks" rows="3"
                      placeholder="Additional notes about the inspection..."></textarea>
          </div>

          <div style="display:flex; gap:12px; margin-top:8px">
            <button type="submit" class="btn btn-primary" [disabled]="form.invalid || loading">
              {{ loading ? 'Saving...' : '✅ Complete Inspection' }}
            </button>
            <a routerLink="/inspections" class="btn btn-secondary">Cancel</a>
          </div>
        </form>
      </div>
    </ng-container>

    <div class="alert alert-danger" *ngIf="loadError">{{ loadError }}</div>
  `,
  styles: [`
    .detail-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(200px,1fr)); gap:16px; }
    .detail-item { display:flex; flex-direction:column; gap:4px; }
    .detail-label { font-size:11px; text-transform:uppercase; color:#5f6368; font-weight:600; letter-spacing:.5px; }
  `]
})
export class InspectionCompleteComponent implements OnInit {
  form: FormGroup;
  inspection: InspectionResponse | null = null;
  loadingInspection = true;
  loading  = false;
  success  = false;
  errorMsg = '';
  loadError = '';

  constructor(
    private fb: FormBuilder,
    private inspectionService: InspectionService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.form = this.fb.group({
      isPassed:        [null, Validators.required],
      brakesCondition: ['',   Validators.required],
      tiresCondition:  ['',   Validators.required],
      lightsCondition: ['',   Validators.required],
      emissionLevel:   [null, [Validators.required, Validators.min(0), Validators.max(999.99)]],
      remarks:         ['']
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.inspectionService.getInspectionById(id).subscribe({
      next: res => { this.inspection = res.data; this.loadingInspection = false; },
      error: err => { this.loadError = err.error?.message || 'Inspection not found'; this.loadingInspection = false; }
    });
  }

  isInvalid(f: string): boolean { const c = this.form.get(f); return !!(c?.invalid && c.touched); }

  onSubmit(): void {
    if (this.form.invalid || !this.inspection) { this.form.markAllAsTouched(); return; }
    this.loading = true; this.errorMsg = '';
    this.inspectionService.completeInspection(this.inspection.id, this.form.value).subscribe({
      next: () => {
        this.loading = false; this.success = true;
        setTimeout(() => this.router.navigate(['/inspections']), 2000);
      },
      error: err => { this.loading = false; this.errorMsg = err.error?.message || 'Failed to complete inspection'; }
    });
  }
}
