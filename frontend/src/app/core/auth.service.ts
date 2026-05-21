import { Injectable } from '@angular/core';
import { Router } from '@angular/router';

export type AppRole = 'ADMIN' | 'LIBRARIAN' | 'USER';

interface Session {
  username: string;
  password: string;
  role: AppRole;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storageKey = 'library-session';

  constructor(private readonly router: Router) {}

  login(username: string, password: string): void {
    const role = this.roleFor(username);
    localStorage.setItem(this.storageKey, JSON.stringify({ username, password, role }));
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.router.navigateByUrl('/login');
  }

  credentials(): string | null {
    const session = this.session();
    if (!session) {
      return null;
    }
    return btoa(`${session.username}:${session.password}`);
  }

  isLoggedIn(): boolean {
    return this.session() !== null;
  }

  role(): AppRole | null {
    return this.session()?.role ?? null;
  }

  username(): string {
    return this.session()?.username ?? 'Guest';
  }

  private session(): Session | null {
    const raw = localStorage.getItem(this.storageKey);
    return raw ? JSON.parse(raw) as Session : null;
  }

  private roleFor(username: string): AppRole {
    if (username === 'admin') {
      return 'ADMIN';
    }
    if (username === 'librarian') {
      return 'LIBRARIAN';
    }
    return 'USER';
  }
}
