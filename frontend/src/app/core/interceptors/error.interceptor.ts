import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';
import { API_ENDPOINTS } from '../constants/api.constants';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const notification = inject(NotificationService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        if (
            error.status === 401 &&
            req.url !== API_ENDPOINTS.AUTH.LOGIN
        ) {
            auth.logout();
        }

        // Use the backend's message field when available
        const message: string =
          error.error?.message ??
          error.message ??
          'An unexpected error occurred.';

        notification.error(message);
      } else {
        notification.error('Network error. Please check your connection.');
      }

      return throwError(() => error);
    })
  );
};
