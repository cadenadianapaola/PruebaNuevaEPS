import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthStorage } from '../auth/auth-storage';
import { toApiError } from './to-api-error';

/** Converts HTTP failures into ApiError and ends the session when the token is no longer valid. */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const storage = inject(AuthStorage);
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const apiError = toApiError(error);
      if (apiError.status === 401 && apiError.code.startsWith('AUTH_TOKEN_')) {
        storage.clear();
        void router.navigate(['/login'], { queryParams: { reason: apiError.code } });
      }
      return throwError(() => apiError);
    }),
  );
};
