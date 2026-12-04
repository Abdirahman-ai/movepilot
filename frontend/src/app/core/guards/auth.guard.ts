import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.getCurrentUser().pipe(
    map(user => {
      if (user.roles.includes('ROLE_ADMIN')) {
        return true;
      }

      return router.createUrlTree(['/admin/login']);
    }),
    catchError(() => {
      return of(router.createUrlTree(['/admin/login']));
    })
  );
};