import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree } from '@angular/router';

import { AuthStorage } from './auth-storage';
import { guestGuard } from './guest.guard';

describe('guestGuard', () => {
  const run = () =>
    TestBed.runInInjectionContext(() =>
      guestGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    );

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({});
  });

  it('allows navigation when there is no session', () => {
    expect(run()).toBe(true);
  });

  it('redirects authenticated users to /solicitudes', () => {
    TestBed.inject(AuthStorage).setToken('token');
    const result = run() as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/solicitudes');
  });
});
