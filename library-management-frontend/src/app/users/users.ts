import { Component, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';

import { UserService } from '../services/user-service';
import { Session } from '../services/session';

import {
  User,
  CreateUserRequest,
  CreateAdministrativeUserRequest,
  UpdateUserRequest,
  UpdateAdministrativeUserRequest
} from '../models/user';

@Component({
  imports: [],
  selector: 'app-users',
  styleUrl: './users.css',
  templateUrl: './users.html',
})
export class Users implements OnInit {

  private router = inject(Router);
  private userService = inject(UserService);
  private session = inject(Session);

  // Control de las diferentes pantallas del módulo.
  currentView = signal<
    'menu' | 'create' | 'create-admin' | 'consult' | 'edit' | 'my-profile'
  >('menu');

  // Información de usuarios.
  users = signal<User[]>([]);
  selectedUser = signal<User | null>(null);

  // Estados de la interfaz.
  loading = signal(false);
  showAllUsers = signal(false);
  showParameterSearch = signal(false);
  searchError = signal(false);

  // Mensajes de la interfaz.
  searchValidationMessage = signal('');
  httpErrorMessage = signal('');
  noResultsMessage = signal('');
  successMessage = signal('');
  formErrorMessage = signal('');

  // Inicializar el módulo sin cargar usuarios automáticamente.
  ngOnInit() {
    this.loading.set(false);
  }

  // Comprobar si el usuario autenticado tiene rol ADMIN.
  isAdmin(): boolean {
    return this.session.getUser()?.role === 'ADMIN';
  }

  // Comprobar si el usuario autenticado tiene rol ADMIN_MASTER.
  isAdminMaster(): boolean {
    return this.session.getUser()?.role === 'ADMIN_MASTER';
  }

  // Comprobar si puede gestionar otros usuarios.
  canManageUsers(): boolean {
    const role = this.session.getUser()?.role;

    return role === 'ADMIN' || role === 'ADMIN_MASTER';
  }

  // Comprobar si puede consultar y crear usuarios normales.
  isStaff(): boolean {
    const role = this.session.getUser()?.role;

    return role === 'ADMIN' ||
           role === 'EMPLOYEE' ||
           role === 'ADMIN_MASTER';
  }

  // Comprobar si existe una sesión autenticada.
  isAuthenticated(): boolean {
    return this.session.getUser() !== null;
  }

  // Todos los usuarios autenticados pueden modificar su propio perfil.
  canEditOwnProfile(): boolean {
    return this.isAuthenticated();
  }

  // Volver al menú principal de la aplicación.
  goToMain() {
    this.router.navigate(['/main']);
  }

  // Abrir una sección del módulo.
  openView(
    view: 'create' | 'create-admin' | 'consult' | 'edit' | 'my-profile'
  ) {
    this.clearResults();

    // La creación administrativa es exclusiva de ADMIN_MASTER.
    if (view === 'create-admin' && !this.isAdminMaster()) {
      return;
    }

    // La modificación de usuarios corresponde a ADMIN y ADMIN_MASTER.
    if (view === 'edit' && !this.canManageUsers()) {
      return;
    }

    // Todos los usuarios autenticados pueden modificar su propio perfil.
    if (view === 'my-profile' && !this.canEditOwnProfile()) {
      return;
    }

    // La consulta y creación normal corresponden al personal autorizado.
    if (
      (view === 'consult' || view === 'create') &&
      !this.isStaff()
    ) {
      return;
    }

    this.currentView.set(view);
  }

  // Volver al menú de usuarios.
  goToMenu() {
    this.clearResults();
    this.currentView.set('menu');
  }

  // Traducir los errores HTTP a mensajes comprensibles.
  private getHttpErrorMessage(error: any): string {

    if (error.status === 400) {
      return 'Los datos enviados no son válidos. Revisa la información.';
    }

    if (error.status === 401) {
      return 'Tu sesión ha expirado o no es válida. Inicia sesión nuevamente.';
    }

    if (error.status === 403) {
      return 'No tienes permisos para realizar esta operación.';
    }

    if (error.status === 404) {
      return 'No se encontró el usuario solicitado.';
    }

    if (error.status === 409) {
      return 'El correo electrónico ya está registrado.';
    }

    if (error.status === 0) {
      return 'No se pudo conectar con el servicio. Comprueba tu conexión e inténtalo de nuevo más tarde.';
    }

    if (error.status >= 500) {
      return 'El servidor encontró un problema. Inténtalo más tarde.';
    }

    return 'Ocurrió un error al procesar la solicitud.';
  }

  // Consultar todos los usuarios.
  loadUsers() {
    this.clearResults();
    this.loading.set(true);

    this.userService.getUsers().subscribe({
      next: data => {

        const sortedUsers = [...data].sort(
          (a, b) => a.id - b.id
        );

        this.users.set(sortedUsers);
        this.showAllUsers.set(true);
        this.loading.set(false);
      },
      error: error => {
        this.loading.set(false);

        this.httpErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Buscar un usuario por su ID.
  searchUserById(id: number | null) {
    this.clearResults();

    if (id === null || !Number.isInteger(id) || id < 1) {
      this.searchValidationMessage.set(
        id === null
          ? 'Debe introducir un ID.'
          : 'ID inválido. Ingresa un número mayor que 0.'
      );
      return;
    }

    this.loading.set(true);

    this.userService.getUserById(id).subscribe({
      next: user => {
        this.selectedUser.set(user);
        this.loading.set(false);
      },
      error: error => {
        this.loading.set(false);

        if (error.status === 404) {
          this.searchError.set(true);

          this.noResultsMessage.set(
            'No se encontró ningún usuario con ese ID.'
          );
        } else {
          this.httpErrorMessage.set(
            this.getHttpErrorMessage(error)
          );
        }
      }
    });
  }

  // Filtrar usuarios por rol.
  searchUsersByRole(role: string) {
    this.clearResults();

    if (!role) {
      this.searchValidationMessage.set(
        'Debes seleccionar un rol.'
      );
      return;
    }

    this.loading.set(true);

    this.userService.getUsers(role).subscribe({
      next: data => {

        const sortedUsers = [...data].sort(
          (a, b) => a.id - b.id
        );

        this.users.set(sortedUsers);
        this.showAllUsers.set(true);
        this.loading.set(false);

        if (data.length === 0) {
          this.noResultsMessage.set(
            'No hay usuarios registrados con ese rol.'
          );
        }
      },
      error: error => {
        this.loading.set(false);

        this.httpErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Filtrar usuarios por estado activo o inactivo.
  searchUsersByStatus(active: string) {
    this.clearResults();

    if (active !== 'true' && active !== 'false') {
      this.searchValidationMessage.set(
        'Debes seleccionar un estado válido.'
      );
      return;
    }

    this.loading.set(true);

    this.userService.getUsers().subscribe({
      next: data => {

        const selectedStatus = active === 'true';

        const filteredUsers = data
          .filter(user => user.active === selectedStatus)
          .sort((a, b) => a.id - b.id);

        this.users.set(filteredUsers);
        this.showAllUsers.set(true);
        this.loading.set(false);

        if (filteredUsers.length === 0) {
          this.noResultsMessage.set(
            selectedStatus
              ? 'No hay usuarios activos.'
              : 'No hay usuarios inactivos.'
          );
        }
      },
      error: error => {
        this.loading.set(false);

        this.httpErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Crear un usuario normal.
  createUser(
    name: string,
    lastname: string,
    email: string,
    password: string
  ) {
    this.clearMessages();

    if (!this.isStaff()) {
      this.formErrorMessage.set(
        'No tienes permisos para crear usuarios.'
      );
      return;
    }

    if (
      !name.trim() ||
      !lastname.trim() ||
      !email.trim() ||
      !password
    ) {
      this.formErrorMessage.set(
        'Todos los campos son obligatorios.'
      );
      return;
    }

    const request: CreateUserRequest = {
      name: name.trim(),
      lastname: lastname.trim(),
      email: email.trim().toLowerCase(),
      password
    };

    this.loading.set(true);

    this.userService.createUser(request).subscribe({
      next: () => {
        this.loading.set(false);

        this.successMessage.set(
          'Usuario creado correctamente.'
        );
      },
      error: error => {
        this.loading.set(false);

        this.formErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Crear un usuario administrativo o EMPLOYEE.
  createAdministrativeUser(
    name: string,
    lastname: string,
    email: string,
    password: string,
    role: string
  ) {
    this.clearMessages();

    if (!this.isAdminMaster()) {
      this.formErrorMessage.set(
        'Solo ADMIN_MASTER puede crear usuarios administrativos.'
      );
      return;
    }

    if (
      !name.trim() ||
      !lastname.trim() ||
      !email.trim() ||
      !password ||
      !role
    ) {
      this.formErrorMessage.set(
        'Todos los campos son obligatorios.'
      );
      return;
    }

    if (role !== 'ADMIN' && role !== 'EMPLOYEE') {
      this.formErrorMessage.set(
        'El rol seleccionado no es válido.'
      );
      return;
    }

    const request: CreateAdministrativeUserRequest = {
      name: name.trim(),
      lastname: lastname.trim(),
      email: email.trim().toLowerCase(),
      password,
      role
    };

    this.loading.set(true);

    this.userService.createAdministrativeUser(request).subscribe({
      next: () => {
        this.loading.set(false);

        this.successMessage.set(
          'Usuario administrativo creado correctamente.'
        );
      },
      error: error => {
        this.loading.set(false);

        this.formErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Modificar los datos del usuario autenticado.
  updateMyProfile(
    name: string,
    lastname: string,
    email: string,
    password: string
  ) {
    this.clearMessages();

    // Todos los usuarios autenticados pueden modificar su propio perfil.
    if (!this.canEditOwnProfile()) {
      this.formErrorMessage.set(
        'No tienes permisos para modificar este perfil.'
      );
      return;
    }

    const request: UpdateUserRequest = {};

    if (name.trim()) {
      request.name = name.trim();
    }

    if (lastname.trim()) {
      request.lastname = lastname.trim();
    }

    if (email.trim()) {
      request.email = email.trim().toLowerCase();
    }

    if (password) {
      request.password = password;
    }

    if (Object.keys(request).length === 0) {
      this.formErrorMessage.set(
        'Debes introducir al menos un campo para modificar.'
      );
      return;
    }

    this.loading.set(true);

    this.userService.updateMyUser(request).subscribe({
      next: user => {
        this.loading.set(false);

        // Actualizar el correo y rol almacenados en la sesión.
        this.session.setUser({
          email: user.email,
          role: user.role
        });

        this.successMessage.set(
          'Tu perfil se modificó correctamente.'
        );
      },
      error: error => {
        this.loading.set(false);

        this.formErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Modificar un usuario por ID como ADMIN o ADMIN_MASTER.
  updateAdministrativeUser(
    id: number,
    name: string,
    lastname: string,
    email: string,
    password: string,
    role: string,
    active: string
  ) {
    this.clearMessages();

    if (!this.canManageUsers()) {
      this.formErrorMessage.set(
        'No tienes permisos para modificar usuarios.'
      );
      return;
    }

    // No permitir modificar cuentas ADMIN_MASTER.
    const targetUser = this.selectedUser();

    if (targetUser?.id === id && targetUser.role === 'ADMIN_MASTER') {
      this.formErrorMessage.set(
        'Las cuentas ADMIN_MASTER no se pueden modificar.'
      );
      return;
    }

    // ADMIN normal no puede modificar cuentas ADMIN.
    if (
      targetUser?.id === id &&
      targetUser.role === 'ADMIN' &&
      !this.isAdminMaster()
    ) {
      this.formErrorMessage.set(
        'Solo ADMIN_MASTER puede modificar usuarios ADMIN.'
      );
      return;
    }

    // ADMIN normal no puede asignar el rol ADMIN.
    if (role === 'ADMIN' && !this.isAdminMaster()) {
      this.formErrorMessage.set(
        'Solo ADMIN_MASTER puede asignar el rol ADMIN.'
      );
      return;
    }

    if (role === 'ADMIN_MASTER') {
      this.formErrorMessage.set(
        'No se puede asignar el rol ADMIN_MASTER.'
      );
      return;
    }

    const request: UpdateAdministrativeUserRequest = {};

    if (name.trim()) {
      request.name = name.trim();
    }

    if (lastname.trim()) {
      request.lastname = lastname.trim();
    }

    if (email.trim()) {
      request.email = email.trim().toLowerCase();
    }

    if (password) {
      request.password = password;
    }

    if (role) {
      request.role = role;
    }

    if (active !== '') {
      request.active = active === 'true';
    }

    if (Object.keys(request).length === 0) {
      this.formErrorMessage.set(
        'Debes introducir al menos un campo para modificar.'
      );
      return;
    }

    this.loading.set(true);

    this.userService.updateAdministrativeUser(id, request).subscribe({
      next: user => {
        this.selectedUser.set(user);
        this.loading.set(false);

        this.successMessage.set(
          'Usuario modificado correctamente.'
        );
      },
      error: error => {
        this.loading.set(false);

        this.formErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Limpiar los resultados de las consultas.
  clearResults() {
    this.users.set([]);
    this.selectedUser.set(null);

    this.showAllUsers.set(false);
    this.showParameterSearch.set(false);
    this.searchError.set(false);

    this.clearMessages();
  }

  // Limpiar mensajes de la interfaz.
  clearMessages() {
    this.searchValidationMessage.set('');
    this.httpErrorMessage.set('');
    this.noResultsMessage.set('');
    this.successMessage.set('');
    this.formErrorMessage.set('');
  }

  // Limpiar los resultados de búsqueda.
  clearSearch() {
    this.clearResults();
  }
}