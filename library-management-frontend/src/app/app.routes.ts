
import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { guestGuard } from './guards/guest.guard';

import { LoginComponent } from './login/login';
import { Layout } from './layout/layout';

import { Main } from './main/main';
import { Books } from './books/books';
import { Loans } from './loans/loans';
import { Users } from './users/users';

export const routes: Routes = [

  {
    path: 'login',
    component: LoginComponent,
    canActivate: [guestGuard]
  },

  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    children: [
      { path: 'main', component: Main },
      { path: 'books', component: Books },
      { path: 'loans', component: Loans },
      { path: 'users', component: Users }
    ]
  }

];
