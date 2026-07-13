import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { VehicleService } from '../../../core/services/vehicle.service';
import { LicenseService } from '../../../core/services/license.service';
import { FineService } from '../../../core/services/fine.service';

interface StatCard {
  icon: string;
  label: string;
  value: number | string;
  color: string;
  link?: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">⚙️ Admin Dashboard</h1>
      <span style="font-size:13px; color:#5f6368">{{ today | date:'fullDate' }}</span>
    </div>

    <!-- Loading -->
    <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>

    <!-- Stats Grid -->
    <div class="stats-grid" *ngIf="!loading">
      <div class="stat-card" *ngFor="let stat of stats"
           [style.border-left]="'4px solid ' + stat.color"
           style="cursor:pointer"
           [routerLink]="stat.link || null">
        <span class="stat-icon">{{ stat.icon }}</span>
        <span class="stat-value" [style.color]="stat.color">{{ stat.value }}</span>
        <span class="stat-label">{{ stat.label }}</span>
      </div>
    </div>

    <!-- Quick Admin Actions -->
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">⚡ Quick Actions</h2>
      </div>
      <div class="quick-actions">
        <a routerLink="/vehicles" [queryParams]="{ status: 'PENDING_APPROVAL' }" class="action-card">
          <span class="action-icon">🚘</span>
          <span>Pending Approvals</span>
          <span class="badge badge-warning">{{ pendingVehicles }}</span>
        </a>
        <a routerLink="/licenses/issue" class="action-card">
          <span class="action-icon">🪪</span>
          <span>Issue License</span>
        </a>
        <a routerLink="/licenses" class="action-card">
          <span class="action-icon">⚠️</span>
          <span>Expired Licenses</span>
          <span class="badge badge-danger">{{ expiredLicenses }}</span>
        </a>
        <a routerLink="/inspections/schedule" class="action-card">
          <span class="action-icon">🔍</span>
          <span>Schedule Inspection</span>
        </a>
        <a routerLink="/fines/issue" class="action-card">
          <span class="action-icon">📝</span>
          <span>Issue Fine</span>
        </a>
        <a routerLink="/admin/users" class="action-card">
          <span class="action-icon">👥</span>
          <span>Manage Users</span>
        </a>
      </div>
    </div>

    <!-- Pending Vehicles Section -->
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">🚘 Vehicles Pending Approval</h2>
        <a routerLink="/vehicles" class="btn btn-secondary btn-sm">View All Vehicles</a>
      </div>
      <div class="loading-overlay" *ngIf="loadingVehicles"><div class="spinner"></div></div>
      <div class="empty-state" *ngIf="!loadingVehicles && pendingVehicleList.length === 0">
        <h3>✅ No pending approvals</h3>
        <p>All vehicle registrations are processed.</p>
      </div>
      <div class="table-container" *ngIf="!loadingVehicles && pendingVehicleList.length > 0">
        <table>
          <thead>
            <tr><th>ID</th><th>VIN</th><th>Make</th><th>Model</th><th>Year</th><th>Owner</th><th>Actions</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let v of pendingVehicleList">
              <td>{{ v.id }}</td>
              <td><code>{{ v.vin }}</code></td>
              <td>{{ v.make }}</td>
              <td>{{ v.model }}</td>
              <td>{{ v.year }}</td>
              <td>{{ v.ownerName }}</td>
              <td>
                <button class="btn btn-success btn-sm" (click)="approveVehicle(v.id)" [disabled]="approvingId === v.id">
                  {{ approvingId === v.id ? '...' : '✅ Approve' }}
                </button>
                <a [routerLink]="['/vehicles', v.id]" class="btn btn-secondary btn-sm" style="margin-left:6px">View</a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Expired Licenses Section -->
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">⚠️ Expired Licenses</h2>
        <a routerLink="/licenses" class="btn btn-secondary btn-sm">View All</a>
      </div>
      <div class="loading-overlay" *ngIf="loadingLicenses"><div class="spinner"></div></div>
      <div class="empty-state" *ngIf="!loadingLicenses && expiredLicenseList.length === 0">
        <h3>✅ No expired licenses</h3>
        <p>All licenses are up to date.</p>
      </div>
      <div class="table-container" *ngIf="!loadingLicenses && expiredLicenseList.length > 0">
        <table>
          <thead>
            <tr><th>License #</th><th>User ID</th><th>Class</th><th>Expiry Date</th><th>Fee Paid</th><th>Actions</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let lic of expiredLicenseList">
              <td><strong>{{ lic.licenseNumber }}</strong></td>
              <td>{{ lic.userId }}</td>
              <td>{{ lic.licenseClass }}</td>
              <td style="color:#c5221f"><strong>{{ lic.expiryDate }}</strong></td>
              <td>
                <span [class]="lic.feePaid ? 'badge badge-success' : 'badge badge-danger'">
                  {{ lic.feePaid ? 'Paid' : 'Unpaid' }}
                </span>
              </td>
              <td>
                <a [routerLink]="['/licenses', lic.id]" class="btn btn-secondary btn-sm">View</a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .quick-actions {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
      gap: 12px;
    }
    .action-card {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 8px;
      padding: 20px 12px;
      border: 1px solid #dadce0;
      border-radius: 8px;
      text-decoration: none;
      color: #202124;
      font-size: 13px;
      font-weight: 500;
      transition: all .2s;
      text-align: center;
    }
    .action-card:hover { background: #e8f0fe; border-color: #1a73e8; color: #1a73e8; }
    .action-icon { font-size: 28px; }
  `]
})
export class AdminDashboardComponent implements OnInit {
  today = new Date();
  loading         = false;
  loadingVehicles = true;
  loadingLicenses = true;
  approvingId: number | null = null;

  pendingVehicles  = 0;
  expiredLicenses  = 0;
  pendingVehicleList: any[]  = [];
  expiredLicenseList: any[]  = [];

  stats: StatCard[] = [];

  constructor(
    private vehicleService: VehicleService,
    private licenseService: LicenseService,
    private fineService: FineService
  ) {}

  ngOnInit(): void {
    this.loadPendingVehicles();
    this.loadExpiredLicenses();
  }

  private loadPendingVehicles(): void {
    this.vehicleService.getAllVehicles().subscribe({
      next: res => {
        this.pendingVehicleList = (res.data?.content || []).filter(
            (v: any) => v.status === 'PENDING_APPROVAL'
        );

        this.pendingVehicles = this.pendingVehicleList.length;
        this.loadingVehicles = false;
        this.rebuildStats();
      },
      error: () => {
        this.loadingVehicles = false;
      }
    });
  }

  private loadExpiredLicenses(): void {
    this.licenseService.getExpiredLicenses().subscribe({
      next: res => {
        this.expiredLicenseList = res.data || [];
        this.expiredLicenses    = this.expiredLicenseList.length;
        this.loadingLicenses    = false;
        this.rebuildStats();
      },
      error: () => { this.loadingLicenses = false; }
    });
  }

  private rebuildStats(): void {
    this.stats = [
      { icon: '⏳', label: 'Pending Vehicle Approvals', value: this.pendingVehicles,  color: '#fbbc05', link: '/vehicles' },
      { icon: '⚠️', label: 'Expired Licenses',          value: this.expiredLicenses,  color: '#ea4335', link: '/licenses' },
      { icon: '🔍', label: 'Schedule Inspections',       value: 'GO',                  color: '#1a73e8', link: '/inspections/schedule' },
      { icon: '📝', label: 'Issue Fines',                 value: 'GO',                  color: '#34a853', link: '/fines/issue' }
    ];
  }

  approveVehicle(id: number): void {
    this.approvingId = id;
    this.vehicleService.approveVehicle(id).subscribe({
      next: () => {
        this.pendingVehicleList = this.pendingVehicleList.filter(v => v.id !== id);
        this.pendingVehicles    = this.pendingVehicleList.length;
        this.approvingId        = null;
        this.rebuildStats();
      },
      error: err => {
        alert(err.error?.message || 'Approval failed');
        this.approvingId = null;
      }
    });
  }
}
