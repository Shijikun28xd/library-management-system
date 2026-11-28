
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';
import { Session } from '../services/session';
import { catchError, map, of } from 'rxjs';

export const authGuard: CanActivateFn = () => {

  const authService = inject(AuthService);
  const session = inject(Session);
  const router = inject(Router);

  // Si ya tenemos el usuario en memoria, permitimos el acceso.
  if (session.getUser()) {
    return true;
  }

  // Si no hay token, enviamos al login.
  const token = localStorage.getItem('token');

  if (!token) {
    return router.createUrlTree(['/login']);
  }

  // Verificamos el token y recuperamos al usuario.
  return authService.getCurrentUser().pipe(
    map(user => {
      session.setUser(user);
      return true;
    }),
    catchError(() => {
      localStorage.removeItem('token');
      session.clear();

      return of(router.createUrlTree(['/login']));
    })
  );
};
