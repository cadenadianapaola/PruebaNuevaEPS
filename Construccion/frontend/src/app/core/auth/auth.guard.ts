import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthStorage } from './auth-storage';

export const authGuard: CanActivateFn = () => {
  const storage = inject(AuthStorage);
  const router = inject(Router);
  return storage.isAuthenticated() ? true : router.createUrlTree(['/login']);
};
