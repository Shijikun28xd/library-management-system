
import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Session } from '../services/session';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar {

  // Servicio de sesión del usuario autenticado.
  private session = inject(Session);

  // Usuario actualmente autenticado.
  currentUser = this.session.currentUser;

  // Cierra la sesión actual.
  logout() {
    this.session.logout();
  }
}
