import { Component, signal, inject } from '@angular/core';
import { Router } from '@angular/router';
import {
  ReactiveFormsModule,
  FormGroup,
  FormControl,
  Validators
} from '@angular/forms';

import { AuthService } from '../services/auth';
import { Session } from '../services/session';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class LoginComponent {

  // Controla qué formulario se muestra.
  currentView = signal<'login' | 'register'>('login');

  loginError = signal('');
  registerMessage = signal('');
  registerError = signal('');

  private authService = inject(AuthService);
  private session = inject(Session);
  private router = inject(Router);

  // Formulario de inicio de sesión.
  loginForm = new FormGroup({
    email: new FormControl('', [
      Validators.required,
      Validators.email
    ]),
    password: new FormControl('', [
      Validators.required
    ])
  });

  // Formulario de registro.
  registerForm = new FormGroup({
    name: new FormControl('', [
      Validators.required,
      Validators.minLength(2),
      Validators.maxLength(50)
    ]),
    lastname: new FormControl('', [
      Validators.required,
      Validators.minLength(2),
      Validators.maxLength(50)
    ]),
    email: new FormControl('', [
      Validators.required,
      Validators.email
    ]),
    password: new FormControl('', [
      Validators.required,
      Validators.minLength(8),
      Validators.maxLength(25)
    ])
  });

  // Cambia al formulario de registro.
  openRegister() {
    this.currentView.set('register');
    this.loginError.set('');
    this.registerError.set('');
    this.registerMessage.set('');
  }

  // Regresa al formulario de inicio de sesión.
  openLogin() {
    this.currentView.set('login');
    this.loginError.set('');
    this.registerError.set('');
    this.registerMessage.set('');
  }

  // Inicia sesión.
  login() {

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const email = this.loginForm.value.email;
    const password = this.loginForm.value.password;

    this.loginError.set('');

    this.authService.login(email!, password!).subscribe({
      next: token => {

        localStorage.setItem('token', token);

        this.authService.getCurrentUser().subscribe({
          next: user => {
            this.session.setUser(user);
            this.router.navigate(['/main']);
          },
          error: error => {
            localStorage.removeItem('token');
            this.session.clear();

            if (error.status === 0) {
              this.loginError.set(
                'Se perdió la conexión con el servidor.'
              );
            } else {
              this.loginError.set(
                'No se pudo verificar la sesión. Inténtalo nuevamente.'
              );
            }
          }
        });
      },
      error: error => {

        if (error.status === 401 || error.status === 403) {
          this.loginError.set('Credenciales inválidas.');
        } else if (error.status === 0) {
          this.loginError.set(
            'No se pudo conectar con el servidor. Comprueba que el backend esté iniciado.'
          );
        } else {
          this.loginError.set(
            'Ocurrió un error al iniciar sesión. Inténtalo nuevamente.'
          );
        }
      }
    });
  }

  // Registra un usuario normal.
  register() {

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const user = {
      name: this.registerForm.value.name!.trim(),
      lastname: this.registerForm.value.lastname!.trim(),
      email: this.registerForm.value.email!.trim(),
      password: this.registerForm.value.password!
    };

    this.registerError.set('');
    this.registerMessage.set('');

    this.authService.register(user).subscribe({

      next: () => {

        this.registerMessage.set(
          'Tu cuenta fue creada correctamente. Ya puedes iniciar sesión.'
        );

        this.registerForm.reset();

      },

      error: error => {

        if (error.status === 409) {
          this.registerError.set(
            'Este correo electrónico ya está registrado.'
          );
        } else if (error.status === 400) {
          this.registerError.set(
            'Los datos enviados no son válidos. Revisa el formulario.'
          );
        } else if (error.status === 0) {
          this.registerError.set(
            'No se pudo conectar con el servidor. Comprueba que el backend esté iniciado.'
          );
        } else {
          this.registerError.set(
            'Ocurrió un error al crear la cuenta. Inténtalo nuevamente.'
          );
        }
      }
    });
  }
}