import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthStorage } from './auth-storage';

/** Keeps authenticated users away from the public login/register pages. */
export const guestGuard: CanActivateFn = () => {
  const storage = inject(AuthStorage);
  const router = inject(Router);
  return storage.isAuthenticated() ? router.createUrlTree(['/solicitudes']) : true;
};
