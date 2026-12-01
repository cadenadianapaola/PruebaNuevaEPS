import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';

import { guestGuard } from '../../core/auth/guest.guard';
import { AuthEffects } from './state/auth.effects';
import { AUTH_FEATURE_KEY, authReducer } from './state/auth.reducer';

export const AUTH_ROUTES: Routes = [
  {
    path: '',
    canActivate: [guestGuard],
    providers: [provideState(AUTH_FEATURE_KEY, authReducer), provideEffects(AuthEffects)],
    children: [
      { path: 'login', loadComponent: () => import('./pages/login.page').then((m) => m.LoginPage) },
      {
        path: 'register',
        loadComponent: () => import('./pages/register.page').then((m) => m.RegisterPage),
      },
    ],
  },
];
