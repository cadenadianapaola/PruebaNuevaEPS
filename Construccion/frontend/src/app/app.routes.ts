import { Routes } from '@angular/router';

import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'solicitudes' },
  {
    path: '',
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },
  {
    path: 'solicitudes',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/requests/requests.routes').then((m) => m.REQUESTS_ROUTES),
  },
  { path: '**', redirectTo: 'solicitudes' },
];
