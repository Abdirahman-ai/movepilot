import { inject } from '@angular/core';
import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const sessionInterceptor: HttpInterceptorFn = (
  request,
  next
) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const path = request.url.split('?')[0];

  const isProtectedRequest =
    path.startsWith('/api/admin/') ||
    path === '/api/auth/logout';

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (
        isProtectedRequest &&
        error.status === 401
      ) {
        authService.clearSession();

        void router.navigate(
          ['/admin/login'],
          { replaceUrl: true }
        );
      }

      return throwError(() => error);
    })
  );
};