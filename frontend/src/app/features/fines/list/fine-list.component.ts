import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FineService } from '../../../core/services/fine.service';
import { AuthService } from '../../../core/services/auth.service';
import { FineResponse } from '../../../core/models/fine.model';

@Component({
  selector: 'app-fine-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Traffic Fines</h1>
      <a *ngIf="isOfficer || isAdmin" routerLink="/fines/issue" class="btn btn-primary">+ Issue Fine</a>
    </div>

    <!-- Summary -->
    <div class="stats-grid" *ngIf="!isOfficer && !isAdmin">
      <div class="stat-card">
        <span class="stat-icon">📋</span>
        <span class="stat-value">{{ allFines.length }}</span>
        <span class="stat-label">Total Fines</span>
      </div>
      <div class="stat-card" style="border-left:4px solid #ea4335">
        <span class="stat-icon">⚠️</span>
        <span class="stat-value">{{ unpaidFines.length }}</span>
        <span class="stat-label">Unpaid Fines</span>
      </div>
      <div class="stat-card" style="border-left:4px solid #fbbc05">
        <span class="stat-icon">💰</span>
        <span class="stat-value">{{ totalUnpaid | currency }}</span>
        <span class="stat-label">Total Unpaid Amount</span>
      </div>
    </div>

    <!-- Loading -->
    <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>

    <!-- Error -->
    <div class="alert alert-danger" *ngIf="error">{{ error }}</div>

    <!-- All Fines Table -->
    <div class="card" *ngIf="!loading && allFines.length > 0">
      <div class="card-header">
        <h2 class="card-title">All Fines</h2>
        <!-- Filter tabs -->
        <div style="display:flex; gap:8px">
          <button [class]="filter === 'ALL' ? 'btn btn-primary btn-sm' : 'btn btn-secondary btn-sm'" (click)="filter='ALL'">All</button>
          <button [class]="filter === 'UNPAID' ? 'btn btn-danger btn-sm' : 'btn btn-secondary btn-sm'" (click)="filter='UNPAID'">Unpaid</button>
          <button [class]="filter === 'PAID' ? 'btn btn-success btn-sm' : 'btn btn-secondary btn-sm'" (click)="filter='PAID'">Paid</button>
        </div>
      </div>

      <div class="table-container">
        <table>
          <thead>
            <tr>
              <th>Fine #</th><th>Violation</th><th>Amount</th>
              <th>Due Date</th><th>Status</th><th>Issued By</th><th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let f of filteredFines">
              <td><strong>{{ f.fineNumber }}</strong></td>
              <td>{{ f.violationType }}<br><small style="color:#5f6368">{{ f.violationDescription }}</small></td>
              <td><strong>{{ f.amount | currency }}</strong></td>
              <td [style.color]="isPastDue(f.dueDate) && f.paymentStatus === 'UNPAID' ? '#c5221f' : ''">
                {{ f.dueDate }}
                <span *ngIf="isPastDue(f.dueDate) && f.paymentStatus === 'UNPAID'" class="badge badge-danger" style="margin-left:4px">OVERDUE</span>
              </td>
              <td>
                <span [class]="f.paymentStatus === 'PAID' ? 'badge badge-success' : 'badge badge-danger'">
                  {{ f.paymentStatus }}
                </span>
              </td>
              <td>{{ f.issuedByUsername }}</td>
              <td>
                <a *ngIf="f.paymentStatus === 'UNPAID'"
                   [routerLink]="['/fines', f.id, 'pay']"
                   class="btn btn-danger btn-sm">Pay Now</a>
                <span *ngIf="f.paymentStatus === 'PAID'" style="color:#137333; font-size:12px">✅ Paid {{ f.paymentDate | date:'shortDate' }}</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Empty State -->
    <div class="card" *ngIf="!loading && allFines.length === 0 && !error">
      <div class="empty-state">
        <h3>🎉 No fines found!</h3>
        <p>You have no traffic fines on record.</p>
      </div>
    </div>
  `
})
export class FineListComponent implements OnInit {
  allFines: FineResponse[]    = [];
  unpaidFines: FineResponse[] = [];
  loading   = true;
  error     = '';
  filter    = 'ALL';
  isAdmin   = false;
  isOfficer = false;

  get totalUnpaid(): number {
    return this.unpaidFines.reduce((sum, f) => sum + Number(f.amount), 0);
  }

  get filteredFines(): FineResponse[] {
    if (this.filter === 'ALL')    return this.allFines;
    if (this.filter === 'UNPAID') return this.allFines.filter(f => f.paymentStatus === 'UNPAID');
    return this.allFines.filter(f => f.paymentStatus === 'PAID');
  }

  constructor(private fineService: FineService, private authService: AuthService) {}

  ngOnInit(): void {
    this.isAdmin   = this.authService.isAdmin();
    this.isOfficer = this.authService.isOfficer();
    const user = this.authService.getCurrentUser();
    if (user) {
      this.fineService.getMyFines().subscribe({
        next: res => {
          this.allFines    = res.data || [];
          this.unpaidFines = this.allFines.filter(f => f.paymentStatus === 'UNPAID');
          this.loading = false;
        },
        error: err => { this.error = err.error?.message || 'Failed to load fines'; this.loading = false; }
      });
    }
  }

  isPastDue(dateStr: string): boolean {
    return new Date(dateStr) < new Date();
  }
}
