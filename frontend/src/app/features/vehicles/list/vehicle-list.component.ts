import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { VehicleService } from '../../../core/services/vehicle.service';
import { AuthService } from '../../../core/services/auth.service';
import { VehicleResponse } from '../../../core/models/vehicle.model';

@Component({
  selector: 'app-vehicle-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">My Vehicles</h1>
      <a routerLink="/vehicles/register" class="btn btn-primary">+ Register New Vehicle</a>
    </div>

    <div class="card">
      <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>

      <div class="alert alert-danger" *ngIf="error">{{ error }}</div>

      <div class="empty-state" *ngIf="!loading && vehicles.length === 0 && !error">
        <h3>No vehicles found</h3>
        <p>You haven't registered any vehicles yet.</p>
        <br/>
        <a routerLink="/vehicles/register" class="btn btn-primary">Register your first vehicle</a>
      </div>

      <div class="table-container" *ngIf="!loading && vehicles.length > 0">
        <table>
          <thead>
            <tr>
              <th>#</th>
              <th>VIN</th>
              <th>Make</th>
              <th>Model</th>
              <th>Year</th>
              <th>Type</th>
              <th>Fuel</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let v of vehicles; index as i">
              <td>{{ i + 1 }}</td>
              <td><code>{{ v.vin }}</code></td>
              <td>{{ v.make }}</td>
              <td>{{ v.model }}</td>
              <td>{{ v.year }}</td>
              <td>{{ v.vehicleType }}</td>
              <td>{{ v.fuelType || '—' }}</td>
              <td><span [class]="getStatusClass(v.status)">{{ formatStatus(v.status) }}</span></td>
              <td>
                <a [routerLink]="['/vehicles', v.id]" class="btn btn-secondary btn-sm">View</a>
                <button *ngIf="isAdmin && v.status === 'PENDING_APPROVAL'"
                        class="btn btn-success btn-sm"
                        style="margin-left:6px"
                        (click)="approveVehicle(v.id)">Approve</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class VehicleListComponent implements OnInit {
  vehicles: VehicleResponse[] = [];
  loading = true;
  error   = '';
  isAdmin = false;

  constructor(
    private vehicleService: VehicleService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.isAdmin = this.authService.isAdmin();

    if (this.isAdmin) {
      this.vehicleService.getAllVehicles().subscribe({
        next: res => {
          this.vehicles = res.data?.content || [];
          this.loading = false;
        },
        error: err => {
          this.error = err.error?.message || 'Failed to load vehicles';
          this.loading = false;
        }
      });
    } else {
      this.vehicleService.getMyVehicles().subscribe({
        next: res => {
          this.vehicles = res.data || [];
          this.loading = false;
        },
        error: err => {
          this.error = err.error?.message || 'Failed to load vehicles';
          this.loading = false;
        }
      });
    }
  }

  approveVehicle(id: number): void {
    this.vehicleService.approveVehicle(id).subscribe({
      next: res => {
        const idx = this.vehicles.findIndex(v => v.id === id);
        if (idx !== -1) this.vehicles[idx] = res.data;
      },
      error: err => alert(err.error?.message || 'Approval failed')
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'APPROVED': 'badge badge-success',
      'PENDING_APPROVAL': 'badge badge-warning',
      'REJECTED': 'badge badge-danger',
      'ACTIVE':   'badge badge-success'
    };
    return m[status] ?? 'badge badge-secondary';
  }

  formatStatus(status: string): string {
    return status.replace(/_/g, ' ');
  }
}
