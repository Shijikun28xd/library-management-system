
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';
import { Session } from '../services/session';
import { catchError, map, of } from 'rxjs';

export const guestGuard: CanActivateFn = () => {

  const authService = inject(AuthService);
  const session = inject(Session);
  const router = inject(Router);

  // Si ya tenemos un usuario cargado, no necesita entrar al login.
  if (session.getUser()) {
    return router.createUrlTree(['/main']);
  }

  const token = localStorage.getItem('token');

  // Si no existe token, puede entrar al login.
  if (!token) {
    return true;
  }

  // Comprobamos el token y recuperamos al usuario.
  return authService.getCurrentUser().pipe(
    map(user => {
      session.setUser(user);
      return router.createUrlTree(['/main']);
    }),
    catchError(() => {
      localStorage.removeItem('token');
      session.clear();

      return of(true);
    })
  );
};
