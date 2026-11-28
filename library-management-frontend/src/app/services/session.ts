
import { Service, signal, inject } from '@angular/core';
import { Router } from '@angular/router';
import { CurrentUser } from './auth';

@Service()
export class Session {

  private router = inject(Router);

  currentUser = signal<CurrentUser | null>(null);

  setUser(user: CurrentUser) {
    this.currentUser.set(user);
  }

  getUser() {
    return this.currentUser();
  }

  clear() {
    this.currentUser.set(null);
  }

  logout() {
    localStorage.removeItem('token');
    this.clear();
    this.router.navigate(['/login']);
  }
}
