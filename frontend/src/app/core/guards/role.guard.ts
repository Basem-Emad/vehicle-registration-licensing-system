import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const authService   = inject(AuthService);
  const router        = inject(Router);
  const requiredRoles = route.data['roles'] as string[];

  if (!authService.isLoggedIn()) {
    return router.createUrlTree(['/auth/login']);
  }

  const user = authService.getCurrentUser();
  if (!user) return router.createUrlTree(['/auth/login']);

  const hasRole = requiredRoles.some(role => user.roles.includes(role));
  if (hasRole) return true;

  return router.createUrlTree(['/dashboard']);
};
