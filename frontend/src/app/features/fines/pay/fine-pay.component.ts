import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FineService } from '../../../core/services/fine.service';
import { FineResponse } from '../../../core/models/fine.model';

@Component({
  selector: 'app-fine-pay',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Pay Traffic Fine</h1>
      <a routerLink="/fines" class="btn btn-secondary">← Back</a>
    </div>

    <div class="loading-overlay" *ngIf="loadingFine"><div class="spinner"></div></div>
    <div class="alert alert-danger" *ngIf="loadError">{{ loadError }}</div>

    <ng-container *ngIf="fine && !loadingFine">

      <!-- Fine Summary Card -->
      <div class="card" style="max-width:600px">
        <div class="card-header">
          <h2 class="card-title">Fine Details</h2>
          <span [class]="fine.paymentStatus === 'PAID' ? 'badge badge-success' : 'badge badge-danger'">
            {{ fine.paymentStatus }}
          </span>
        </div>

        <div class="fine-summary">
          <div class="summary-row">
            <span class="summary-label">Fine Number</span>
            <span class="summary-value"><strong>{{ fine.fineNumber }}</strong></span>
          </div>
          <div class="summary-row">
            <span class="summary-label">Violation Type</span>
            <span class="summary-value">{{ fine.violationType }}</span>
          </div>
          <div class="summary-row" *ngIf="fine.violationDescription">
            <span class="summary-label">Description</span>
            <span class="summary-value">{{ fine.violationDescription }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">Issued By</span>
            <span class="summary-value">{{ fine.issuedByUsername }}</span>
          </div>
          <div class="summary-row">
            <span class="summary-label">Due Date</span>
            <span class="summary-value" [style.color]="isPastDue() ? '#c5221f' : ''">
              {{ fine.dueDate }}
              <span *ngIf="isPastDue()" class="badge badge-danger" style="margin-left:6px">OVERDUE</span>
            </span>
          </div>
          <div class="summary-row highlight">
            <span class="summary-label">Amount Due</span>
            <span class="summary-value amount">{{ fine.amount | currency }}</span>
          </div>
        </div>
      </div>

      <!-- Already Paid -->
      <div class="card" style="max-width:600px" *ngIf="fine.paymentStatus === 'PAID'">
        <div class="alert alert-success" style="margin:0">
          ✅ This fine has already been paid on {{ fine.paymentDate | date:'mediumDate' }}
          via {{ fine.paymentMethod }}. Transaction ID: {{ fine.transactionId }}
        </div>
      </div>

      <!-- Payment Form -->
      <div class="card" style="max-width:600px" *ngIf="fine.paymentStatus !== 'PAID'">
        <div class="card-header">
          <h2 class="card-title">💳 Payment Details</h2>
        </div>

        <div class="alert alert-success" *ngIf="paySuccess">
          ✅ Payment successful! Thank you for paying your fine.
        </div>
        <div class="alert alert-danger" *ngIf="payError">{{ payError }}</div>

        <form [formGroup]="payForm" (ngSubmit)="onPay()">
          <div class="form-group">
            <label class="form-label">Payment Method *</label>
            <div class="payment-methods">
              <label *ngFor="let method of paymentMethods"
                     class="payment-option"
                     [class.selected]="payForm.get('paymentMethod')?.value === method.value">
                <input type="radio" formControlName="paymentMethod" [value]="method.value" style="display:none" />
                <span class="method-icon">{{ method.icon }}</span>
                <span class="method-label">{{ method.label }}</span>
              </label>
            </div>
            <div class="invalid-feedback" *ngIf="isInvalid('paymentMethod')" style="display:block">
              Payment method is required.
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">Transaction ID *</label>
            <input type="text" class="form-control" [class.is-invalid]="isInvalid('transactionId')"
                   formControlName="transactionId"
                   placeholder="Enter your bank/payment transaction reference" />
            <div class="invalid-feedback" *ngIf="isInvalid('transactionId')">
              Transaction ID is required.
            </div>
            <small style="color:#5f6368; font-size:12px; margin-top:4px; display:block">
              Get this from your bank receipt or payment confirmation email.
            </small>
          </div>

          <!-- Confirmation checkbox -->
          <div class="form-group">
            <label style="display:flex; align-items:flex-start; gap:10px; cursor:pointer; font-size:13px">
              <input type="checkbox" formControlName="confirmed" style="margin-top:3px; flex-shrink:0" />
              <span>
                I confirm that I am paying <strong>{{ fine.amount | currency }}</strong>
                for fine <strong>{{ fine.fineNumber }}</strong> and that all information provided is accurate.
              </span>
            </label>
            <div class="invalid-feedback" *ngIf="isInvalid('confirmed')" style="display:block">
              You must confirm before proceeding.
            </div>
          </div>

          <button type="submit" class="btn btn-danger"
                  style="width:100%; padding:14px; font-size:15px"
                  [disabled]="payForm.invalid || payLoading">
            <span *ngIf="payLoading" class="spinner" style="width:16px;height:16px;display:inline-block;margin-right:8px"></span>
            {{ payLoading ? 'Processing Payment...' : '💳 Pay ' + (fine.amount | currency) + ' Now' }}
          </button>
        </form>
      </div>
    </ng-container>
  `,
  styles: [`
    .fine-summary { display:flex; flex-direction:column; gap:12px; }
    .summary-row {
      display:flex; justify-content:space-between; align-items:center;
      padding:10px 0; border-bottom:1px solid #f1f3f4;
    }
    .summary-row:last-child { border-bottom:none; }
    .summary-label { color:#5f6368; font-size:13px; }
    .summary-value { font-size:13px; font-weight:500; }
    .summary-row.highlight { background:#fce8e6; margin:0 -24px; padding:12px 24px; border-radius:0 0 8px 8px; }
    .amount { font-size:22px; font-weight:700; color:#c5221f; }

    .payment-methods { display:grid; grid-template-columns:repeat(auto-fill,minmax(130px,1fr)); gap:10px; margin-top:8px; }
    .payment-option {
      display:flex; flex-direction:column; align-items:center; gap:6px;
      padding:14px 10px; border:2px solid #dadce0; border-radius:8px;
      cursor:pointer; transition:all .2s; font-size:12px; font-weight:500;
    }
    .payment-option:hover { border-color:#1a73e8; background:#e8f0fe; }
    .payment-option.selected { border-color:#1a73e8; background:#e8f0fe; color:#1a73e8; }
    .method-icon { font-size:24px; }
  `]
})
export class FinePayComponent implements OnInit {
  fine: FineResponse | null = null;
  loadingFine = true;
  loadError   = '';
  payLoading  = false;
  paySuccess  = false;
  payError    = '';
  payForm: FormGroup;

  paymentMethods = [
    { value: 'VISA',          label: 'Visa',          icon: '💳' },
    { value: 'MASTERCARD',    label: 'Mastercard',    icon: '💳' },
    { value: 'CASH',          label: 'Cash',          icon: '💵' },
    { value: 'BANK_TRANSFER', label: 'Bank Transfer', icon: '🏦' },
    { value: 'WALLET',        label: 'E-Wallet',      icon: '📱' }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private fineService: FineService
  ) {
    this.payForm = this.fb.group({
      paymentMethod: ['',   Validators.required],
      transactionId: ['',   Validators.required],
      confirmed:     [false, Validators.requiredTrue]
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.fineService.getFineById(id).subscribe({
      next: res  => { this.fine = res.data; this.loadingFine = false; },
      error: err => { this.loadError = err.error?.message || 'Fine not found'; this.loadingFine = false; }
    });
  }

  isInvalid(f: string): boolean {
    const c = this.payForm.get(f);
    return !!(c?.invalid && c.touched);
  }

  isPastDue(): boolean {
    if (!this.fine) return false;
    return new Date(this.fine.dueDate) < new Date();
  }

  onPay(): void {
    if (!this.fine || this.payForm.invalid) { this.payForm.markAllAsTouched(); return; }
    this.payLoading = true;
    this.payError   = '';

    const { paymentMethod, transactionId } = this.payForm.value;
    this.fineService.payFine(this.fine.id, paymentMethod, transactionId).subscribe({
      next: res => {
        this.fine      = res.data;
        this.payLoading = false;
        this.paySuccess = true;
        setTimeout(() => this.router.navigate(['/fines']), 3000);
      },
      error: err => {
        this.payLoading = false;
        this.payError   = err.error?.message || 'Payment failed. Please try again.';
      }
    });
  }
}
