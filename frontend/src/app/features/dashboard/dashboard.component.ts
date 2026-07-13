import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { FineService } from '../../core/services/fine.service';
import { CurrentUser } from '../../core/models/auth.model';
import { VehicleResponse } from '../../core/models/vehicle.model';
import { FineResponse } from '../../core/models/fine.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Welcome, {{ currentUser?.firstName }} 👋</h1>
    </div>

    <!-- Stats -->
    <div class="stats-grid">
      <div class="stat-card">
        <span class="stat-icon">🚗</span>
        <span class="stat-value">{{ vehicles.length }}</span>
        <span class="stat-label">My Vehicles</span>
      </div>
      <div class="stat-card">
        <span class="stat-icon">⚠️</span>
        <span class="stat-value">{{ unpaidFines.length }}</span>
        <span class="stat-label">Unpaid Fines</span>
      </div>
      <div class="stat-card">
        <span class="stat-icon">✅</span>
        <span class="stat-value">{{ approvedVehicles }}</span>
        <span class="stat-label">Approved Vehicles</span>
      </div>
      <div class="stat-card">
        <span class="stat-icon">⏳</span>
        <span class="stat-value">{{ pendingVehicles }}</span>
        <span class="stat-label">Pending Approval</span>
      </div>
    </div>

    <!-- Quick Actions -->
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">Quick Actions</h2>
      </div>
      <div class="quick-actions">
        <a routerLink="/vehicles/register" class="action-card">
          <span class="action-icon">🚘</span>
          <span>Register Vehicle</span>
        </a>
        <a routerLink="/licenses" class="action-card">
          <span class="action-icon">🪪</span>
          <span>My Licenses</span>
        </a>
        <a routerLink="/inspections" class="action-card">
          <span class="action-icon">🔍</span>
          <span>Inspections</span>
        </a>
        <a routerLink="/fines" class="action-card">
          <span class="action-icon">💳</span>
          <span>Pay Fines</span>
        </a>
        <a routerLink="/inspections/schedule" class="action-card" *ngIf="isInspector || isAdmin">
          <span class="action-icon">📅</span>
          <span>Schedule Inspection</span>
        </a>
        <a routerLink="/fines/issue" class="action-card" *ngIf="isOfficer || isAdmin">
          <span class="action-icon">📝</span>
          <span>Issue Fine</span>
        </a>
        <a routerLink="/admin/dashboard" class="action-card" *ngIf="isAdmin">
          <span class="action-icon">⚙️</span>
          <span>Admin Panel</span>
        </a>
      </div>
    </div>

    <!-- My Vehicles -->
    <div class="card">
      <div class="card-header">
        <h2 class="card-title">My Vehicles</h2>
        <a routerLink="/vehicles/register" class="btn btn-primary btn-sm">+ Register</a>
      </div>

      <div class="loading-overlay" *ngIf="loadingVehicles">
        <div class="spinner"></div>
      </div>

      <div class="empty-state" *ngIf="!loadingVehicles && vehicles.length === 0">
        <h3>No vehicles registered</h3>
        <p>Register your first vehicle to get started.</p>
        <br/>
        <a routerLink="/vehicles/register" class="btn btn-primary">Register Vehicle</a>
      </div>

      <div class="table-container" *ngIf="!loadingVehicles && vehicles.length > 0">
        <table>
          <thead>
            <tr>
              <th>VIN</th><th>Make</th><th>Model</th><th>Year</th><th>Type</th><th>Status</th><th></th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let v of vehicles">
              <td>{{ v.vin }}</td>
              <td>{{ v.make }}</td>
              <td>{{ v.model }}</td>
              <td>{{ v.year }}</td>
              <td>{{ v.vehicleType }}</td>
              <td>
                <span [class]="getStatusBadge(v.status)">{{ v.status }}</span>
              </td>
              <td>
                <a [routerLink]="['/vehicles', v.id]" class="btn btn-secondary btn-sm">View</a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Unpaid Fines -->
    <div class="card" *ngIf="unpaidFines.length > 0">
      <div class="card-header">
        <h2 class="card-title" style="color:#c5221f">⚠️ Unpaid Fines</h2>
      </div>
      <div class="table-container">
        <table>
          <thead>
            <tr><th>Fine #</th><th>Violation</th><th>Amount</th><th>Due Date</th><th></th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let f of unpaidFines">
              <td>{{ f.fineNumber }}</td>
              <td>{{ f.violationType }}</td>
              <td><strong>{{ f.amount | currency }}</strong></td>
              <td>{{ f.dueDate }}</td>
              <td>
                <a [routerLink]="['/fines', f.id, 'pay']" class="btn btn-danger btn-sm">Pay Now</a>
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
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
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
      cursor: pointer;
    }
    .action-card:hover {
      background: #e8f0fe;
      border-color: #1a73e8;
      color: #1a73e8;
    }
    .action-icon { font-size: 28px; }
  `]
})
export class DashboardComponent implements OnInit {
  currentUser: CurrentUser | null = null;
  vehicles: VehicleResponse[] = [];
  unpaidFines: FineResponse[] = [];
  loadingVehicles = true;
  isAdmin     = false;
  isInspector = false;
  isOfficer   = false;
  loadingFines = true;

  get approvedVehicles(): number { return this.vehicles.filter(v => v.status === 'APPROVED').length; }
  get pendingVehicles():  number { return this.vehicles.filter(v => v.status === 'PENDING_APPROVAL').length; }

  constructor(
    private authService: AuthService,
    private vehicleService: VehicleService,
    private fineService: FineService
  ) {}

  ngOnInit(): void {
    this.currentUser = this.authService.getCurrentUser();
    this.isAdmin     = this.authService.isAdmin();
    this.isInspector = this.authService.isInspector();
    this.isOfficer   = this.authService.isOfficer();

    this.vehicleService.getMyVehicles().subscribe({
      next: res => { this.vehicles = res.data || []; this.loadingVehicles = false; },
      error: ()  => { this.loadingVehicles = false; }
    });

    if (this.currentUser) {
      this.fineService.getMyUnpaidFines().subscribe({
        next: res => {
          this.unpaidFines = res.data || [];
          this.loadingFines = false;
        },
        error: err => {
          console.error('Failed to load unpaid fines', err);
          this.loadingFines = false;
        }
      });
    }
  }

  getStatusBadge(status: string): string {
    const map: Record<string, string> = {
      'APPROVED':        'badge badge-success',
      'PENDING_APPROVAL':'badge badge-warning',
      'REJECTED':        'badge badge-danger',
      'ACTIVE':          'badge badge-success'
    };
    return map[status] ?? 'badge badge-secondary';
  }
}
