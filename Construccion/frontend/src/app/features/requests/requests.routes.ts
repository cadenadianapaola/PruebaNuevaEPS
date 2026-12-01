import { Routes } from '@angular/router';
import { provideEffects } from '@ngrx/effects';
import { provideState } from '@ngrx/store';

import { RequestsEffects } from './state/requests.effects';
import { REQUESTS_FEATURE_KEY, requestsReducer } from './state/requests.reducer';

export const REQUESTS_ROUTES: Routes = [
  {
    path: '',
    providers: [
      provideState(REQUESTS_FEATURE_KEY, requestsReducer),
      provideEffects(RequestsEffects),
    ],
    children: [
      {
        path: '',
        loadComponent: () => import('./pages/request-list.page').then((m) => m.RequestListPage),
      },
      {
        path: 'nueva',
        loadComponent: () => import('./pages/request-create.page').then((m) => m.RequestCreatePage),
      },
    ],
  },
];
