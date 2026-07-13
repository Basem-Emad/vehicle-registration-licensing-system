import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LicenseService } from '../../../core/services/license.service';
import { AuthService } from '../../../core/services/auth.service';
import { LicenseResponse } from '../../../core/models/license.model';

@Component({
  selector: 'app-license-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Licenses</h1>
      <a *ngIf="isAdmin" routerLink="/licenses/issue" class="btn btn-primary">+ Issue License</a>
    </div>

    <!-- Admin: Expired Licenses -->
    <ng-container *ngIf="isAdmin">
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">⚠️ Expired Licenses</h2>
          <span class="badge badge-danger">{{ expiredLicenses.length }}</span>
        </div>
        <div class="loading-overlay" *ngIf="loadingExpired"><div class="spinner"></div></div>
        <div class="empty-state" *ngIf="!loadingExpired && expiredLicenses.length === 0">
          <h3>No expired licenses 🎉</h3><p>All licenses are up to date.</p>
        </div>
        <div class="table-container" *ngIf="!loadingExpired && expiredLicenses.length > 0">
          <table>
            <thead>
              <tr>
                <th>License #</th><th>User ID</th><th>Class</th><th>Status</th>
                <th>Issue Date</th><th>Expiry Date</th><th>Fee Paid</th><th>Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let lic of expiredLicenses">
                <td><strong>{{ lic.licenseNumber }}</strong></td>
                <td>{{ lic.userId }}</td>
                <td>{{ lic.licenseClass }}</td>
                <td><span [class]="getLicenseStatusClass(lic.status)">{{ lic.status }}</span></td>
                <td>{{ lic.issueDate }}</td>
                <td style="color:#c5221f"><strong>{{ lic.expiryDate }}</strong></td>
                <td>
                  <span [class]="lic.feePaid ? 'badge badge-success' : 'badge badge-danger'">
                    {{ lic.feePaid ? 'Paid' : 'Unpaid' }}
                  </span>
                </td>
                <td><a [routerLink]="['/licenses', lic.id]" class="btn btn-secondary btn-sm">View</a></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </ng-container>

    <!-- User: Search License -->
    <ng-container *ngIf="!isAdmin">
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">🪪 My License</h2>
        </div>
        <div class="alert alert-info">
          Enter your License ID below to view or manage your driving license.
        </div>
        <div style="margin-top:16px; display:flex; gap:12px; align-items:center; flex-wrap:wrap">
          <input type="number" class="form-control" style="max-width:200px"
                 [(ngModel)]="searchId" placeholder="Enter License ID" />
          <button class="btn btn-primary" (click)="searchLicense()" [disabled]="!searchId || searchLoading">
            {{ searchLoading ? 'Searching...' : '🔍 Search' }}
          </button>
        </div>
        <div class="alert alert-danger" *ngIf="searchError" style="margin-top:16px">{{ searchError }}</div>
        <ng-container *ngIf="foundLicense">
          <div class="detail-grid" style="margin-top:20px">
            <div class="detail-item">
              <span class="detail-label">License #</span>
              <strong>{{ foundLicense.licenseNumber }}</strong>
            </div>
            <div class="detail-item">
              <span class="detail-label">Class</span>{{ foundLicense.licenseClass }}
            </div>
            <div class="detail-item">
              <span class="detail-label">Status</span>
              <span [class]="getLicenseStatusClass(foundLicense.status)">{{ foundLicense.status }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">Issue Date</span>{{ foundLicense.issueDate }}
            </div>
            <div class="detail-item">
              <span class="detail-label">Expiry Date</span>{{ foundLicense.expiryDate }}
            </div>
            <div class="detail-item">
              <span class="detail-label">Fee Paid</span>
              <span [class]="foundLicense.feePaid ? 'badge badge-success' : 'badge badge-danger'">
                {{ foundLicense.feePaid ? 'Paid' : 'Unpaid' }}
              </span>
            </div>
          </div>
          <div style="margin-top:16px; display:flex; gap:8px">
            <a [routerLink]="['/licenses', foundLicense.id]" class="btn btn-primary">View Details</a>
          </div>
        </ng-container>
      </div>
    </ng-container>
  `,
  styles: [`
    .detail-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(200px,1fr)); gap:16px; }
    .detail-item { display:flex; flex-direction:column; gap:4px; }
    .detail-label { font-size:11px; text-transform:uppercase; color:#5f6368; font-weight:600; letter-spacing:.5px; }
  `]
})
export class LicenseListComponent implements OnInit {
  expiredLicenses: LicenseResponse[] = [];
  foundLicense: LicenseResponse | null = null;
  loadingExpired = false;
  searchLoading  = false;
  searchError    = '';
  searchId: number | null = null;
  isAdmin = false;

  constructor(private licenseService: LicenseService, private authService: AuthService) {}

  ngOnInit(): void {
    this.isAdmin = this.authService.isAdmin();
    if (this.isAdmin) {
      this.loadingExpired = true;
      this.licenseService.getExpiredLicenses().subscribe({
        next: res => { this.expiredLicenses = res.data || []; this.loadingExpired = false; },
        error: ()  => { this.loadingExpired = false; }
      });
    }
  }

  searchLicense(): void {
    if (!this.searchId) return;
    this.searchLoading = true;
    this.searchError   = '';
    this.foundLicense  = null;
    this.licenseService.getLicenseById(this.searchId).subscribe({
      next: res  => { this.foundLicense = res.data; this.searchLoading = false; },
      error: err => { this.searchError = err.error?.message || 'License not found'; this.searchLoading = false; }
    });
  }

  getLicenseStatusClass(status: string): string {
    const m: Record<string, string> = {
      'ACTIVE': 'badge badge-success', 'EXPIRED': 'badge badge-danger',
      'PENDING': 'badge badge-warning', 'SUSPENDED': 'badge badge-danger', 'REJECTED': 'badge badge-danger'
    };
    return m[status] ?? 'badge badge-secondary';
  }
}
