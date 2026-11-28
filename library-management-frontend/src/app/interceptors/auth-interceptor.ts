
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { Session } from '../services/session';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const router = inject(Router);
  const session = inject(Session);

  if (req.url.includes('/auth/login')) {
    return next(req);
  }

  const token = localStorage.getItem('token');

  const authReq = token
    ? req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      })
    : req;

  return next(authReq).pipe(
    catchError(error => {

      if (error.status === 401 && token) {
        localStorage.removeItem('token');
        session.clear();
        router.navigate(['/login']);
      }

      return throwError(() => error);
    })
  );
};
