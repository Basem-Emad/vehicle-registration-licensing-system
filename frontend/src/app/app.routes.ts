import { Routes } from '@angular/router';
import { authGuard }  from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';
import { roleGuard }  from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },

  // ── Auth (guests only) ─────────────────────────────────────
  {
    path: 'auth',
    canActivate: [guestGuard],
    children: [
      {
        path: 'login',
        loadComponent: () =>
          import('./features/auth/login/login.component').then(m => m.LoginComponent)
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/auth/register/register.component').then(m => m.RegisterComponent)
      },
      { path: '', redirectTo: 'login', pathMatch: 'full' }
    ]
  },

  // ── Dashboard ──────────────────────────────────────────────
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },

  // ── Vehicles ───────────────────────────────────────────────
  {
    path: 'vehicles',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/vehicles/list/vehicle-list.component').then(m => m.VehicleListComponent)
      },
      {
        path: 'register',
        loadComponent: () =>
          import('./features/vehicles/register/vehicle-register.component').then(m => m.VehicleRegisterComponent)
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./features/vehicles/detail/vehicle-detail.component').then(m => m.VehicleDetailComponent)
      }
    ]
  },

  // ── Licenses ───────────────────────────────────────────────
  {
    path: 'licenses',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/licenses/list/license-list.component').then(m => m.LicenseListComponent)
      },
      {
        path: 'issue',
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN'] },
        loadComponent: () =>
          import('./features/licenses/issue/license-issue.component').then(m => m.LicenseIssueComponent)
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./features/licenses/detail/license-detail.component').then(m => m.LicenseDetailComponent)
      }
    ]
  },

  // ── Inspections ────────────────────────────────────────────
  {
    path: 'inspections',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/inspections/list/inspection-list.component').then(m => m.InspectionListComponent)
      },
      {
        path: 'schedule',
        canActivate: [roleGuard],
        data: { roles: ['ROLE_INSPECTOR', 'ROLE_ADMIN'] },
        loadComponent: () =>
          import('./features/inspections/schedule/inspection-schedule.component').then(m => m.InspectionScheduleComponent)
      },
      {
        path: ':id/complete',
        canActivate: [roleGuard],
        data: { roles: ['ROLE_INSPECTOR', 'ROLE_ADMIN'] },
        loadComponent: () =>
          import('./features/inspections/complete/inspection-complete.component').then(m => m.InspectionCompleteComponent)
      }
    ]
  },

  // ── Fines ──────────────────────────────────────────────────
  {
    path: 'fines',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/fines/list/fine-list.component').then(m => m.FineListComponent)
      },
      {
        path: 'issue',
        canActivate: [roleGuard],
        data: { roles: ['ROLE_OFFICER', 'ROLE_ADMIN'] },
        loadComponent: () =>
          import('./features/fines/issue/fine-issue.component').then(m => m.FineIssueComponent)
      },
      {
        path: ':id/pay',
        loadComponent: () =>
          import('./features/fines/pay/fine-pay.component').then(m => m.FinePayComponent)
      }
    ]
  },

  // ── Admin ──────────────────────────────────────────────────
  {
    path: 'admin',
    canActivate: [roleGuard],
    data: { roles: ['ROLE_ADMIN'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/admin/dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent)
      },
      {
        path: 'users',
        loadComponent: () =>
          import('./features/admin/users/admin-users.component').then(m => m.AdminUsersComponent)
      },
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' }
    ]
  },

  // ── Fallback ───────────────────────────────────────────────
  { path: '**', redirectTo: '/dashboard' }
];
