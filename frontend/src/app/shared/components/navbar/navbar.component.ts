import { Component, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { CurrentUser } from '../../../core/models/auth.model';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar" *ngIf="currentUser">
      <div class="navbar-brand">
        <span class="brand-icon">🚗</span>
        <span class="brand-name">VRLS</span>
      </div>

      <ul class="navbar-menu">
        <li>
          <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
        </li>
        <li>
          <a routerLink="/vehicles" routerLinkActive="active">Vehicles</a>
        </li>
        <li>
          <a routerLink="/licenses" routerLinkActive="active">Licenses</a>
        </li>
        <li>
          <a routerLink="/inspections" routerLinkActive="active">Inspections</a>
        </li>
        <li>
          <a routerLink="/fines" routerLinkActive="active">Fines</a>
        </li>
        <li *ngIf="isAdmin">
          <a routerLink="/admin/dashboard" routerLinkActive="active">Admin</a>
        </li>
      </ul>

      <div class="navbar-user">
        <span class="user-name">{{ currentUser.firstName }} {{ currentUser.lastName }}</span>
        <span class="user-role badge badge-info">{{ getPrimaryRole() }}</span>
        <button class="btn btn-secondary btn-sm" (click)="logout()">Logout</button>
      </div>
    </nav>
  `,
  styles: [`
    .navbar {
      background: #fff;
      box-shadow: 0 1px 3px rgba(0,0,0,.15);
      display: flex;
      align-items: center;
      padding: 0 24px;
      height: 56px;
      gap: 24px;
      position: sticky;
      top: 0;
      z-index: 100;
    }
    .navbar-brand {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 18px;
      font-weight: 600;
      color: #1a73e8;
      text-decoration: none;
      margin-right: 16px;
    }
    .navbar-menu {
      display: flex;
      list-style: none;
      gap: 4px;
      flex: 1;
    }
    .navbar-menu a {
      padding: 6px 12px;
      border-radius: 4px;
      text-decoration: none;
      color: #5f6368;
      font-size: 14px;
      font-weight: 500;
      transition: background .2s;
    }
    .navbar-menu a:hover, .navbar-menu a.active {
      background: #e8f0fe;
      color: #1a73e8;
    }
    .navbar-user {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-left: auto;
    }
    .user-name { font-size: 13px; font-weight: 500; }
  `]
})
export class NavbarComponent implements OnInit {
  currentUser: CurrentUser | null = null;
  isAdmin = false;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
      this.isAdmin = this.authService.isAdmin();
    });
  }

  getPrimaryRole(): string {
    if (!this.currentUser) return '';
    if (this.currentUser.roles.includes('ROLE_ADMIN'))     return 'Admin';
    if (this.currentUser.roles.includes('ROLE_INSPECTOR')) return 'Inspector';
    if (this.currentUser.roles.includes('ROLE_OFFICER'))   return 'Officer';
    return 'User';
  }

  logout(): void {
    this.authService.logout();
  }
}
