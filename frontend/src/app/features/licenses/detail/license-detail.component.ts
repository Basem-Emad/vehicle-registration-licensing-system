import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { LicenseService } from '../../../core/services/license.service';
import { AuthService } from '../../../core/services/auth.service';
import { LicenseResponse } from '../../../core/models/license.model';

@Component({
  selector: 'app-license-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">License Details</h1>
      <a routerLink="/licenses" class="btn btn-secondary">← Back</a>
    </div>

    <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>
    <div class="alert alert-danger" *ngIf="error">{{ error }}</div>

    <ng-container *ngIf="license && !loading">
      <!-- License Info Card -->
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">🪪 {{ license.licenseNumber }}</h2>
          <span [class]="getStatusClass(license.status)">{{ license.status }}</span>
        </div>
        <div class="detail-grid">
          <div class="detail-item"><span class="detail-label">License Number</span><strong>{{ license.licenseNumber }}</strong></div>
          <div class="detail-item"><span class="detail-label">Class</span>{{ license.licenseClass }}</div>
          <div class="detail-item"><span class="detail-label">Status</span><span [class]="getStatusClass(license.status)">{{ license.status }}</span></div>
          <div class="detail-item"><span class="detail-label">Issue Date</span>{{ license.issueDate }}</div>
          <div class="detail-item"><span class="detail-label">Expiry Date</span>{{ license.expiryDate }}</div>
          <div class="detail-item">
            <span class="detail-label">Fee Payment</span>
            <span [class]="license.feePaid ? 'badge badge-success' : 'badge badge-danger'">
              {{ license.feePaid ? '✅ Paid' : '❌ Unpaid' }}
            </span>
          </div>
        </div>
      </div>

      <!-- Pay License Fee -->
      <div class="card" *ngIf="!license.feePaid && !isAdmin">
        <div class="card-header"><h2 class="card-title">💳 Pay License Fee</h2></div>
        <div class="alert alert-success" *ngIf="paySuccess">✅ Payment successful!</div>
        <div class="alert alert-danger"  *ngIf="payError">{{ payError }}</div>
        <form [formGroup]="payForm" (ngSubmit)="payFee()">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Payment Method *</label>
              <select class="form-control" [class.is-invalid]="isPayInvalid('paymentMethod')" formControlName="paymentMethod">
                <option value="">-- Select --</option>
                <option value="VISA">Visa</option>
                <option value="MASTERCARD">Mastercard</option>
                <option value="CASH">Cash</option>
                <option value="BANK_TRANSFER">Bank Transfer</option>
              </select>
              <div class="invalid-feedback" *ngIf="isPayInvalid('paymentMethod')">Payment method is required.</div>
            </div>
            <div class="form-group">
              <label class="form-label">Transaction ID *</label>
              <input type="text" class="form-control" [class.is-invalid]="isPayInvalid('transactionId')"
                     formControlName="transactionId" placeholder="e.g. TXN123456789" />
              <div class="invalid-feedback" *ngIf="isPayInvalid('transactionId')">Transaction ID is required.</div>
            </div>
          </div>
          <button type="submit" class="btn btn-success" [disabled]="payForm.invalid || payLoading">
            {{ payLoading ? 'Processing...' : '💳 Pay Now' }}
          </button>
        </form>
      </div>

      <!-- Renew License -->
      <div class="card" *ngIf="!isAdmin">
        <div class="card-header"><h2 class="card-title">🔄 Renew License</h2></div>
        <div class="alert alert-success" *ngIf="renewSuccess">✅ License renewed successfully!</div>
        <div class="alert alert-danger"  *ngIf="renewError">{{ renewError }}</div>
        <form [formGroup]="renewForm" (ngSubmit)="renewLicense()">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">New License Class *</label>
              <select class="form-control" [class.is-invalid]="isRenewInvalid('licenseClass')" formControlName="licenseClass">
                <option value="">-- Select Class --</option>
                <option value="A">Class A (Motorcycle)</option>
                <option value="B">Class B (Private Car)</option>
                <option value="C">Class C (Light Truck)</option>
                <option value="D">Class D (Bus/Passenger)</option>
                <option value="E">Class E (Heavy Truck)</option>
              </select>
              <div class="invalid-feedback" *ngIf="isRenewInvalid('licenseClass')">License class is required.</div>
            </div>
            <div class="form-group">
              <label class="form-label">Notes</label>
              <input type="text" class="form-control" formControlName="notes" placeholder="Optional notes" />
            </div>
          </div>
          <button type="submit" class="btn btn-primary" [disabled]="renewForm.invalid || renewLoading">
            {{ renewLoading ? 'Renewing...' : '🔄 Renew License' }}
          </button>
        </form>
      </div>
    </ng-container>
  `,
  styles: [`
    .detail-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(200px,1fr)); gap:16px; }
    .detail-item { display:flex; flex-direction:column; gap:4px; }
    .detail-label { font-size:11px; text-transform:uppercase; color:#5f6368; font-weight:600; letter-spacing:.5px; }
  `]
})
export class LicenseDetailComponent implements OnInit {
  license: LicenseResponse | null = null;
  loading = true;
  error   = '';
  isAdmin = false;

  payForm: FormGroup;
  payLoading = false;
  paySuccess = false;
  payError   = '';

  renewForm: FormGroup;
  renewLoading = false;
  renewSuccess = false;
  renewError   = '';

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private licenseService: LicenseService,
    private authService: AuthService
  ) {
    this.payForm = this.fb.group({
      paymentMethod: ['', Validators.required],
      transactionId: ['', Validators.required]
    });
    this.renewForm = this.fb.group({
      licenseClass: ['', Validators.required],
      notes:        ['']
    });
  }

  ngOnInit(): void {
    this.isAdmin = this.authService.isAdmin();
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.licenseService.getLicenseById(id).subscribe({
      next: res => { this.license = res.data; this.loading = false; },
      error: err => { this.error = err.error?.message || 'License not found'; this.loading = false; }
    });
  }

  isPayInvalid(f: string): boolean   { const c = this.payForm.get(f);   return !!(c?.invalid && c.touched); }
  isRenewInvalid(f: string): boolean { const c = this.renewForm.get(f); return !!(c?.invalid && c.touched); }

  payFee(): void {
    if (!this.license || this.payForm.invalid) return;
    this.payLoading = true; this.payError = '';
    const { paymentMethod, transactionId } = this.payForm.value;
    this.licenseService.payLicenseFee(this.license.id, paymentMethod, transactionId).subscribe({
      next: res => { this.license = res.data; this.payLoading = false; this.paySuccess = true; },
      error: err => { this.payLoading = false; this.payError = err.error?.message || 'Payment failed'; }
    });
  }

  renewLicense(): void {
    if (!this.license || this.renewForm.invalid) return;
    this.renewLoading = true; this.renewError = '';
    this.licenseService.renewLicense(this.renewForm.value).subscribe({
      next: res => { this.license = res.data; this.renewLoading = false; this.renewSuccess = true; },
      error: err => { this.renewLoading = false; this.renewError = err.error?.message || 'Renewal failed'; }
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'ACTIVE': 'badge badge-success', 'EXPIRED': 'badge badge-danger',
      'PENDING': 'badge badge-warning', 'SUSPENDED': 'badge badge-danger'
    };
    return m[status] ?? 'badge badge-secondary';
  }
}
