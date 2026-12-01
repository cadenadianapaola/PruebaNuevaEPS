import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { environment } from '../../../environments/environment';
import { AuthStorage } from '../auth/auth-storage';

const API_URLS = [environment.authApiUrl, environment.requestsApiUrl];

/** Adds the bearer token only to requests aimed at our own APIs. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(AuthStorage).getToken();
  const isOwnApi = API_URLS.some((url) => req.url.startsWith(url));

  if (!token || !isOwnApi) {
    return next(req);
  }
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};
