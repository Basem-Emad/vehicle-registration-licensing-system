import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { AuthResponse, CurrentUser, LoginRequest, RegisterRequest } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly API       = `${environment.apiUrl}/auth`;
  private readonly TOKEN_KEY = 'vrls_token';
  private readonly USER_KEY  = 'vrls_user';

  private currentUserSubject = new BehaviorSubject<CurrentUser | null>(this.loadUser());
  readonly currentUser$      = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {}

  login(request: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.API}/login`, request).pipe(
      tap(response => {
        if (response.success && response.data) {
          this.saveSession(response.data);
        }
      })
    );
  }

  register(request: RegisterRequest): Observable<ApiResponse<string>> {
    return this.http.post<ApiResponse<string>>(`${this.API}/register`, request);
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.currentUserSubject.next(null);
    this.router.navigate(['/auth/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  getCurrentUser(): CurrentUser | null {
    return this.currentUserSubject.value;
  }

  hasRole(role: string): boolean {
    return this.currentUserSubject.value?.roles?.includes(role) ?? false;
  }

  isAdmin():     boolean { return this.hasRole('ROLE_ADMIN'); }
  isInspector(): boolean { return this.hasRole('ROLE_INSPECTOR'); }
  isOfficer():   boolean { return this.hasRole('ROLE_OFFICER'); }

  private saveSession(auth: AuthResponse): void {
    localStorage.setItem(this.TOKEN_KEY, auth.accessToken);
    const user: CurrentUser = {
      userId:    auth.userId,
      username:  auth.username,
      email:     auth.email,
      firstName: auth.firstName,
      lastName:  auth.lastName,
      roles:     auth.roles,
      token:     auth.accessToken
    };
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
    this.currentUserSubject.next(user);
  }

  private loadUser(): CurrentUser | null {
    try {
      const raw = localStorage.getItem(this.USER_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  }

  getHomeRoute(): string {
    if (this.isAdmin()) {
      return '/admin/dashboard';
    }

    if (this.isInspector()) {
      return '/inspector/dashboard';
    }

    if (this.isOfficer()) {
      return '/officer/dashboard';
    }

    return '/dashboard';
  }
}
