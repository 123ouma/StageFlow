import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

interface LoginResponse {
  token: string;
  type: string;
  username: string;
  roles: string[];
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  // Mémoire seulement : reconnexion après actualisation; pas de jeton dans localStorage.
  private session: LoginResponse | null = null;

  login(username: string, password: string) {
    return this.http.post<LoginResponse>('/api/auth/login', { username, password })
      .pipe(tap(response => this.session = response));
  }

  getUsername(): string { return this.session?.username ?? ""; }
  getRoles(): string[] { return this.session?.roles ?? []; }
  getToken(): string | null { return this.session?.token ?? null; }
  isAuthenticated(): boolean { return !!this.getToken(); }
  hasAnyRole(roles: string[]): boolean {
    return this.isAuthenticated() && roles.some(role => this.session?.roles.includes(role));
  }
  logout(): void { this.session = null; }
}
