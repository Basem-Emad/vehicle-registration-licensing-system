import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { InspectionService } from '../../../core/services/inspection.service';
import { AuthService } from '../../../core/services/auth.service';
import { InspectionResponse } from '../../../core/models/inspection.model';

@Component({
  selector: 'app-inspection-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">Inspections</h1>
      <a *ngIf="isInspector || isAdmin" routerLink="/inspections/schedule" class="btn btn-primary">
        + Schedule Inspection
      </a>
    </div>

    <!-- Search by Vehicle ID -->
    <div class="card">
      <div class="card-header"><h2 class="card-title">🔍 Search Inspections by Vehicle</h2></div>
      <div style="display:flex; gap:12px; align-items:center; flex-wrap:wrap">
        <input type="number" class="form-control" style="max-width:200px"
               [(ngModel)]="vehicleIdSearch" placeholder="Enter Vehicle ID" />
        <button class="btn btn-primary" (click)="searchByVehicle()" [disabled]="!vehicleIdSearch || searchLoading">
          {{ searchLoading ? 'Searching...' : 'Search' }}
        </button>
        <button class="btn btn-secondary" *ngIf="searchResults.length > 0" (click)="clearSearch()">Clear</button>
      </div>
      <div class="alert alert-danger" *ngIf="searchError" style="margin-top:12px">{{ searchError }}</div>

      <ng-container *ngIf="searchResults.length > 0">
        <div class="table-container" style="margin-top:16px">
          <table>
            <thead>
              <tr><th>ID</th><th>Vehicle ID</th><th>Inspector</th><th>Date</th><th>Status</th><th>Next Date</th><th>Actions</th></tr>
            </thead>
            <tbody>
              <tr *ngFor="let ins of searchResults">
                <td>{{ ins.id }}</td>
                <td>{{ ins.vehicleId }}</td>
                <td>{{ ins.inspectorName }}</td>
                <td>{{ ins.inspectionDate }}</td>
                <td><span [class]="getStatusClass(ins.status)">{{ ins.status }}</span></td>
                <td>{{ ins.nextInspectionDate || '—' }}</td>
                <td>
                  <a *ngIf="(isInspector || isAdmin) && ins.status === 'SCHEDULED'"
                     [routerLink]="['/inspections', ins.id, 'complete']"
                     class="btn btn-success btn-sm">Complete</a>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </ng-container>

      <div class="empty-state" *ngIf="searched && searchResults.length === 0 && !searchLoading && !searchError">
        <h3>No inspections found for Vehicle ID {{ vehicleIdSearch }}</h3>
      </div>
    </div>

    <!-- Info panel -->
    <div class="card">
      <div class="card-header"><h2 class="card-title">ℹ️ How Inspections Work</h2></div>
      <ul style="padding-left:20px; line-height:2">
        <li>Inspections are scheduled by <strong>Inspectors</strong> or <strong>Admins</strong>.</li>
        <li>An inspector reviews brakes, tires, lights, and emission levels.</li>
        <li>A passed inspection is valid for <strong>1 year</strong>. Failed vehicles must re-inspect.</li>
        <li>To view your vehicle's inspections, navigate to <a routerLink="/vehicles">My Vehicles</a> → Vehicle Detail.</li>
      </ul>
    </div>
  `
})
export class InspectionListComponent implements OnInit {
  vehicleIdSearch: number | null = null;
  searchResults: InspectionResponse[] = [];
  searchLoading = false;
  searchError   = '';
  searched      = false;
  isAdmin       = false;
  isInspector   = false;

  constructor(private inspectionService: InspectionService, private authService: AuthService) {}

  ngOnInit(): void {
    this.isAdmin     = this.authService.isAdmin();
    this.isInspector = this.authService.isInspector();
  }

  searchByVehicle(): void {
    if (!this.vehicleIdSearch) return;
    this.searchLoading = true; this.searchError = ''; this.searched = false;
    this.inspectionService.getVehicleInspections(this.vehicleIdSearch).subscribe({
      next: res => {
        this.searchResults = res.data || [];
        this.searchLoading = false;
        this.searched = true;
      },
      error: err => {
        this.searchError = err.error?.message || 'Search failed';
        this.searchLoading = false;
      }
    });
  }

  clearSearch(): void {
    this.searchResults = []; this.searched = false; this.searchError = ''; this.vehicleIdSearch = null;
  }

  getStatusClass(status: string): string {
    const m: Record<string, string> = {
      'PASSED': 'badge badge-success', 'FAILED': 'badge badge-danger', 'SCHEDULED': 'badge badge-info'
    };
    return m[status] ?? 'badge badge-secondary';
  }
}
