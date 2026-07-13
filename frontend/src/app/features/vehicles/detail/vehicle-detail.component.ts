import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { VehicleService } from '../../../core/services/vehicle.service';
import { InspectionService } from '../../../core/services/inspection.service';
import { AuthService } from '../../../core/services/auth.service';
import { VehicleResponse } from '../../../core/models/vehicle.model';
import { InspectionResponse } from '../../../core/models/inspection.model';

@Component({
  selector: 'app-vehicle-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Vehicle Details</h1>
      <div style="display:flex;gap:8px">
        <a routerLink="/vehicles" class="btn btn-secondary">← Back</a>
        <button *ngIf="isAdmin && vehicle?.status === 'PENDING_APPROVAL'"
                class="btn btn-success" (click)="approve()">✅ Approve Vehicle</button>
      </div>
    </div>

    <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>
    <div class="alert alert-danger" *ngIf="error">{{ error }}</div>

    <ng-container *ngIf="vehicle && !loading">
      <!-- Vehicle Info -->
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">🚗 {{ vehicle.make }} {{ vehicle.model }} ({{ vehicle.year }})</h2>
          <span [class]="getStatusClass(vehicle.status)">{{ vehicle.status.replace('_', ' ') }}</span>
        </div>

        <div class="detail-grid">
          <div class="detail-item"><span class="detail-label">VIN</span><code>{{ vehicle.vin }}</code></div>
          <div class="detail-item"><span class="detail-label">Make</span>{{ vehicle.make }}</div>
          <div class="detail-item"><span class="detail-label">Model</span>{{ vehicle.model }}</div>
          <div class="detail-item"><span class="detail-label">Year</span>{{ vehicle.year }}</div>
          <div class="detail-item"><span class="detail-label">Color</span>{{ vehicle.color || '—' }}</div>
          <div class="detail-item"><span class="detail-label">Type</span>{{ vehicle.vehicleType }}</div>
          <div class="detail-item"><span class="detail-label">Fuel</span>{{ vehicle.fuelType || '—' }}</div>
          <div class="detail-item"><span class="detail-label">Transmission</span>{{ vehicle.transmission || '—' }}</div>
          <div class="detail-item"><span class="detail-label">Engine</span>{{ vehicle.engineCapacity || '—' }}</div>
          <div class="detail-item"><span class="detail-label">Chassis #</span>{{ vehicle.chassisNumber || '—' }}</div>
          <div class="detail-item"><span class="detail-label">Owner</span>{{ vehicle.ownerName }}</div>
        </div>
      </div>

      <!-- Inspection History -->
      <div class="card">
        <div class="card-header">
          <h2 class="card-title">🔍 Inspection History</h2>
          <a *ngIf="isInspector || isAdmin"
             [routerLink]="['/inspections/schedule']"
             [queryParams]="{ vehicleId: vehicle.id }"
             class="btn btn-primary btn-sm">+ Schedule Inspection</a>
        </div>

        <div class="loading-overlay" *ngIf="loadingInspections"><div class="spinner"></div></div>

        <div class="empty-state" *ngIf="!loadingInspections && inspections.length === 0">
          <h3>No inspections yet</h3>
          <p>No inspections have been recorded for this vehicle.</p>
        </div>

        <div class="table-container" *ngIf="!loadingInspections && inspections.length > 0">
          <table>
            <thead>
              <tr><th>Date</th><th>Type</th><th>Inspector</th><th>Status</th><th>Next Inspection</th><th>Actions</th></tr>
            </thead>
            <tbody>
              <tr *ngFor="let ins of inspections">
                <td>{{ ins.inspectionDate }}</td>
                <td>—</td>
                <td>{{ ins.inspectorName }}</td>
                <td><span [class]="getInspectionClass(ins.status)">{{ ins.status }}</span></td>
                <td>{{ ins.nextInspectionDate || '—' }}</td>
                <td>
                  <a [routerLink]="['/inspections', ins.id, 'complete']"
                     *ngIf="(isInspector || isAdmin) && ins.status === 'SCHEDULED'"
                     class="btn btn-primary btn-sm">Complete</a>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </ng-container>
  `,
  styles: [`
    .detail-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
      gap: 16px;
    }
    .detail-item { display: flex; flex-direction: column; gap: 4px; }
    .detail-label { font-size: 11px; text-transform: uppercase; color: #5f6368; font-weight: 600; letter-spacing: .5px; }
  `]
})
export class VehicleDetailComponent implements OnInit {
  vehicle: VehicleResponse | null = null;
  inspections: InspectionResponse[] = [];
  loading = true;
  loadingInspections = true;
  error = '';
  isAdmin = false;
  isInspector = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private vehicleService: VehicleService,
    private inspectionService: InspectionService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.isAdmin     = this.authService.isAdmin();
    this.isInspector = this.authService.isInspector();
    const id = Number(this.route.snapshot.paramMap.get('id'));

    this.vehicleService.getVehicleById(id).subscribe({
      next: res => {
        this.vehicle = res.data;
        this.loading = false;
        this.loadInspections(id);
      },
      error: err => { this.error = err.error?.message || 'Failed to load vehicle'; this.loading = false; }
    });
  }

  loadInspections(vehicleId: number): void {
    this.inspectionService.getVehicleInspections(vehicleId).subscribe({
      next: res => { this.inspections = res.data || []; this.loadingInspections = false; },
      error: ()  => { this.loadingInspections = false; }
    });
  }

  approve(): void {
    if (!this.vehicle) return;
    this.vehicleService.approveVehicle(this.vehicle.id).subscribe({
      next: res => { this.vehicle = res.data; },
      error: err => { this.error = err.error?.message || 'Approval failed'; }
    });
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'APPROVED': 'badge badge-success', 'PENDING_APPROVAL': 'badge badge-warning',
      'REJECTED':  'badge badge-danger',  'ACTIVE': 'badge badge-success'
    };
    return m[status] ?? 'badge badge-secondary';
  }

  getInspectionClass(status: string): string {
    const m: Record<string, string> = {
      'PASSED': 'badge badge-success', 'FAILED': 'badge badge-danger', 'SCHEDULED': 'badge badge-info'
    };
    return m[status] ?? 'badge badge-secondary';
  }
}
