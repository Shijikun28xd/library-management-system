import { Component, inject } from '@angular/core';
import { Session } from '../services/session';

@Component({
  imports: [],
  selector: 'app-main',
  styleUrl: './main.css',
  templateUrl: './main.html',
})
export class Main {

  private session = inject(Session);

  currentUser = this.session.currentUser;

}