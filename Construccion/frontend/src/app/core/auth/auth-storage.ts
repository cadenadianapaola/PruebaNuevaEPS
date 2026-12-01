import { Injectable, computed, signal } from '@angular/core';

const TOKEN_KEY = 'auth_token';

/** Single access point to the persisted session token. */
@Injectable({ providedIn: 'root' })
export class AuthStorage {
  private readonly token = signal<string | null>(sessionStorage.getItem(TOKEN_KEY));

  readonly isAuthenticated = computed(() => this.token() !== null);

  getToken(): string | null {
    return this.token();
  }

  setToken(token: string): void {
    sessionStorage.setItem(TOKEN_KEY, token);
    this.token.set(token);
  }

  clear(): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.token.set(null);
  }
}
