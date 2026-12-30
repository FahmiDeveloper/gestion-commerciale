import { Injectable } from '@angular/core';

export interface AuthUser {
  token: string;
  username: string;
  fullName: string;
  role: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private key = 'gc_auth';

  get user(): AuthUser | null {
    const raw = localStorage.getItem(this.key);
    return raw ? JSON.parse(raw) : null;
  }

  get token(): string | null { return this.user?.token ?? null; }
  get role(): string | null { return this.user?.role ?? null; }
  isLoggedIn(): boolean { return !!this.token; }
  hasRole(...roles: string[]): boolean { const r = this.role; return !!r && roles.includes(r); }

  login(user: AuthUser) { localStorage.setItem(this.key, JSON.stringify(user)); }
  logout() { localStorage.removeItem(this.key); }
}
