import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserService } from '../../../core/services/user.service';
import { UserRecord } from '../../../core/models/user.model';

@Component({
  selector: 'app-admin-users',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="page-header">
      <h1 class="page-title">👥 User Management</h1>
      <a routerLink="/admin/dashboard" class="btn btn-secondary">← Admin Panel</a>
    </div>

    <!-- Search / Filter -->
    <div class="card">
      <div style="display:flex; gap:12px; align-items:center; flex-wrap:wrap">
        <input type="text" class="form-control" style="max-width:260px"
               [(ngModel)]="searchTerm" placeholder="Search by name, email, or username..."
               (input)="applyFilter()" />
        <select class="form-control" style="max-width:180px" [(ngModel)]="roleFilter" (change)="applyFilter()">
          <option value="">All Roles</option>
          <option value="ROLE_ADMIN">Admin</option>
          <option value="ROLE_INSPECTOR">Inspector</option>
          <option value="ROLE_OFFICER">Officer</option>
          <option value="ROLE_USER">User</option>
        </select>
        <button class="btn btn-secondary btn-sm" (click)="clearFilters()">Clear</button>
        <span style="margin-left:auto; font-size:13px; color:#5f6368">
          {{ filteredUsers.length }} of {{ allUsers.length }} users
        </span>
      </div>
    </div>

    <!-- Users Table -->
    <div class="card">
      <div class="loading-overlay" *ngIf="loading"><div class="spinner"></div></div>
      <div class="alert alert-danger" *ngIf="error">{{ error }}</div>

      <div class="empty-state" *ngIf="!loading && filteredUsers.length === 0 && !error">
        <h3>No users found</h3>
        <p>Try adjusting your search or filter.</p>
      </div>

      <div class="table-container" *ngIf="!loading && filteredUsers.length > 0">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Username</th>
              <th>Email</th>
              <th>National ID</th>
              <th>Phone</th>
              <th>Roles</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let user of filteredUsers">
              <td>{{ user.id }}</td>
              <td>
                <strong>{{ user.firstName }} {{ user.lastName }}</strong>
              </td>
              <td>{{ user.username }}</td>
              <td>{{ user.email }}</td>
              <td>{{ user.nationalId || '—' }}</td>
              <td>{{ user.phoneNumber || '—' }}</td>
              <td>
                <span *ngFor="let role of user.roles"
                      [class]="getRoleBadge(role)"
                      style="margin-right:4px; display:inline-block">
                  {{ formatRole(role) }}
                </span>
              </td>
              <td>
                <span [class]="user.enabled ? 'badge badge-success' : 'badge badge-danger'">
                  {{ user.enabled ? 'Active' : 'Disabled' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Role Summary -->
    <div class="card">
      <div class="card-header"><h2 class="card-title">📊 Role Distribution</h2></div>
      <div class="stats-grid">
        <div class="stat-card" *ngFor="let rs of roleSummary">
          <span class="stat-icon">{{ rs.icon }}</span>
          <span class="stat-value">{{ rs.count }}</span>
          <span class="stat-label">{{ rs.label }}</span>
        </div>
      </div>
    </div>
  `
})
export class AdminUsersComponent implements OnInit {
  allUsers:      UserRecord[] = [];
  filteredUsers: UserRecord[] = [];
  loading    = true;
  error      = '';
  searchTerm = '';
  roleFilter = '';

  get roleSummary() {
    return [
      { icon: '🔐', label: 'Admins',     count: this.allUsers.filter(u => u.roles.includes('ROLE_ADMIN')).length },
      { icon: '🔍', label: 'Inspectors', count: this.allUsers.filter(u => u.roles.includes('ROLE_INSPECTOR')).length },
      { icon: '👮', label: 'Officers',   count: this.allUsers.filter(u => u.roles.includes('ROLE_OFFICER')).length },
      { icon: '👤', label: 'Users',      count: this.allUsers.filter(u => u.roles.includes('ROLE_USER')).length }
    ];
  }

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.userService.getAllUsers().subscribe({
      next: res => {
        this.allUsers = res.data?.content || [];
        this.filteredUsers = [...this.allUsers];
        this.loading = false;
      },
      error: err => {
        this.error = err.error?.message || 'Failed to load users.';
        this.loading = false;
      }
    });
  }

  applyFilter(): void {
    const term = this.searchTerm.toLowerCase().trim();
    this.filteredUsers = this.allUsers.filter(u => {
      const matchesSearch = !term ||
        u.username.toLowerCase().includes(term) ||
        u.email.toLowerCase().includes(term) ||
        `${u.firstName} ${u.lastName}`.toLowerCase().includes(term);

      const matchesRole = !this.roleFilter || u.roles.includes(this.roleFilter);

      return matchesSearch && matchesRole;
    });
  }

  clearFilters(): void {
    this.searchTerm    = '';
    this.roleFilter    = '';
    this.filteredUsers = [...this.allUsers];
  }

  getRoleBadge(role: string): string {
    const m: Record<string, string> = {
      'ROLE_ADMIN':     'badge badge-danger',
      'ROLE_INSPECTOR': 'badge badge-info',
      'ROLE_OFFICER':   'badge badge-warning',
      'ROLE_USER':      'badge badge-secondary'
    };
    return m[role] ?? 'badge badge-secondary';
  }

  formatRole(role: string): string {
    return role.replace('ROLE_', '');
  }
}
