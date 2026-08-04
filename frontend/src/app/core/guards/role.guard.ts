import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ROUTES } from '../constants/route.constants';
import { Role } from '../enums/role.enum';

export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const required = route.data['role'] as Role | undefined;

  if (!required) {
    return true;
  }

  if (auth.getRole() === required) {
    return true;
  }

  return router.createUrlTree([ROUTES.UNAUTHORIZED]);
};