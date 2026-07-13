import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { VehicleService } from '../../../core/services/vehicle.service';

@Component({
  selector: 'app-vehicle-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Register New Vehicle</h1>
      <a routerLink="/vehicles" class="btn btn-secondary">← Back</a>
    </div>

    <div class="card" style="max-width:700px">
      <div class="alert alert-success" *ngIf="success">
        ✅ Vehicle registered successfully! Awaiting admin approval.
      </div>
      <div class="alert alert-danger" *ngIf="errorMsg">{{ errorMsg }}</div>

      <form [formGroup]="form" (ngSubmit)="onSubmit()">

        <!-- VIN -->
        <div class="form-group">
          <label class="form-label">VIN (Vehicle Identification Number) *</label>
          <input type="text" class="form-control" [class.is-invalid]="isInvalid('vin')"
                 formControlName="vin" placeholder="e.g. 1HGCM82633A004352" maxlength="17" />
          <div class="invalid-feedback" *ngIf="isInvalid('vin')">
            VIN is required and must be exactly 17 characters.
          </div>
        </div>

        <!-- Make & Model -->
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Make *</label>
            <input type="text" class="form-control" [class.is-invalid]="isInvalid('make')"
                   formControlName="make" placeholder="e.g. Toyota" />
            <div class="invalid-feedback" *ngIf="isInvalid('make')">Make is required.</div>
          </div>
          <div class="form-group">
            <label class="form-label">Model *</label>
            <input type="text" class="form-control" [class.is-invalid]="isInvalid('model')"
                   formControlName="model" placeholder="e.g. Corolla" />
            <div class="invalid-feedback" *ngIf="isInvalid('model')">Model is required.</div>
          </div>
        </div>

        <!-- Year & Color -->
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Year *</label>
            <input type="number" class="form-control" [class.is-invalid]="isInvalid('year')"
                   formControlName="year" placeholder="e.g. 2022" min="1900" [max]="currentYear + 1" />
            <div class="invalid-feedback" *ngIf="isInvalid('year')">
              Year is required and must be between 1900 and {{ currentYear + 1 }}.
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Color</label>
            <input type="text" class="form-control" formControlName="color" placeholder="e.g. White" />
          </div>
        </div>

        <!-- Vehicle Type & Fuel Type -->
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Vehicle Type *</label>
            <select class="form-control" [class.is-invalid]="isInvalid('vehicleType')" formControlName="vehicleType">
              <option value="">-- Select Type --</option>
              <option value="Sedan">Sedan</option>
              <option value="SUV">SUV</option>
              <option value="Truck">Truck</option>
              <option value="Van">Van</option>
              <option value="Motorcycle">Motorcycle</option>
              <option value="Bus">Bus</option>
              <option value="Other">Other</option>
            </select>
            <div class="invalid-feedback" *ngIf="isInvalid('vehicleType')">Vehicle type is required.</div>
          </div>
          <div class="form-group">
            <label class="form-label">Fuel Type</label>
            <select class="form-control" formControlName="fuelType">
              <option value="">-- Select Fuel --</option>
              <option value="Gasoline">Gasoline</option>
              <option value="Diesel">Diesel</option>
              <option value="Electric">Electric</option>
              <option value="Hybrid">Hybrid</option>
              <option value="Natural Gas">Natural Gas</option>
            </select>
          </div>
        </div>

        <!-- Transmission & Engine Capacity -->
        <div class="form-row">
          <div class="form-group">
            <label class="form-label">Transmission</label>
            <select class="form-control" formControlName="transmission">
              <option value="">-- Select --</option>
              <option value="Automatic">Automatic</option>
              <option value="Manual">Manual</option>
              <option value="CVT">CVT</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Engine Capacity</label>
            <input type="text" class="form-control" formControlName="engineCapacity" placeholder="e.g. 1600cc" />
          </div>
        </div>

        <!-- Chassis Number -->
        <div class="form-group">
          <label class="form-label">Chassis Number</label>
          <input type="text" class="form-control" formControlName="chassisNumber" placeholder="Chassis number" />
        </div>

        <div style="display:flex; gap:12px; margin-top:8px">
          <button type="submit" class="btn btn-primary" [disabled]="form.invalid || loading">
            {{ loading ? 'Registering...' : '🚘 Register Vehicle' }}
          </button>
          <a routerLink="/vehicles" class="btn btn-secondary">Cancel</a>
        </div>

      </form>
    </div>
  `
})
export class VehicleRegisterComponent {
  form: FormGroup;
  loading  = false;
  success  = false;
  errorMsg = '';
  currentYear = new Date().getFullYear();

  constructor(private fb: FormBuilder, private vehicleService: VehicleService, private router: Router) {
    this.form = this.fb.group({
      vin:            ['', [Validators.required, Validators.minLength(17), Validators.maxLength(17)]],
      make:           ['', [Validators.required, Validators.maxLength(100)]],
      model:          ['', [Validators.required, Validators.maxLength(100)]],
      year:           [null, [Validators.required, Validators.min(1900), Validators.max(this.currentYear + 1)]],
      color:          [''],
      vehicleType:    ['', Validators.required],
      fuelType:       [''],
      transmission:   [''],
      engineCapacity: [''],
      chassisNumber:  ['']
    });
  }

  isInvalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c?.invalid && c?.touched);
  }

  onSubmit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading  = true;
    this.errorMsg = '';

    this.vehicleService.registerVehicle(this.form.value).subscribe({
      next: () => {
        this.loading = false;
        this.success = true;
        setTimeout(() => this.router.navigate(['/vehicles']), 2000);
      },
      error: (err) => {
        this.loading  = false;
        this.errorMsg = err.error?.message || 'Registration failed. Please try again.';
      }
    });
  }
}
