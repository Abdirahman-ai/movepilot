
import { inject } from '@angular/core';

import {
  HttpBackend,
  HttpClient,
  HttpInterceptorFn
} from '@angular/common/http';

import { switchMap } from 'rxjs';

import { CsrfResponse } from '../models/auth.model';

export const csrfInterceptor: HttpInterceptorFn =
  (request, next) => {

    const method = request.method.toUpperCase();

    const modifyingMethods = [
      'POST',
      'PUT',
      'PATCH',
      'DELETE'
    ];

    const path = request.url.split('?')[0];

    const protectedEndpoint =
      path === '/api/auth/login' ||
      path === '/api/auth/logout' ||
      path.startsWith('/api/admin/');

    // Skip read-only and unprotected requests
    if (
      !modifyingMethods.includes(method) ||
      !protectedEndpoint
    ) {
      return next(request);
    }

    // Create an HTTP client that bypasses interceptors
    const httpBackend = inject(HttpBackend);

    const http = new HttpClient(httpBackend);

    // Retrieve a fresh CSRF token
    return http.get<CsrfResponse>(
      '/api/auth/csrf'
    ).pipe(

      switchMap(csrf => {

        // Clone the original request and attach the token
        const securedRequest = request.clone({

          setHeaders: {
            [csrf.headerName]: csrf.token
          }

        });

        // Forward the secured request
        return next(securedRequest);

      })
    );
  };

  