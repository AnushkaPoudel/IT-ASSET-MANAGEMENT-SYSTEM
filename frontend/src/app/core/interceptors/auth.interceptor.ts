import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { API_ENDPOINTS } from '../constants/api.constants';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // Login is public — no token needed
  if (req.url === API_ENDPOINTS.AUTH.LOGIN) {
    return next(req);
  }

  const token = inject(AuthService).getToken();

  if (!token) {
    return next(req);
  }

  return next(
    req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
  );
};
