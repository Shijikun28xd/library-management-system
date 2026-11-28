import { Service, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import {
  User,
  CreateUserRequest,
  CreateAdministrativeUserRequest,
  UpdateUserRequest,
  UpdateAdministrativeUserRequest
} from '../models/user';

@Service()
export class UserService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/users';

  // Consultar todos los usuarios o filtrar por rol.
  getUsers(role?: string) {
    return this.http.get<User[]>(
      this.apiUrl,
      {
        params: role ? { role } : {}
      }
    );
  }

  // Consultar un usuario por su ID.
  getUserById(id: number) {
    return this.http.get<User>(
      `${this.apiUrl}/${id}`
    );
  }

  // Crear un usuario normal.
  createUser(request: CreateUserRequest) {
    return this.http.post<User>(
      this.apiUrl,
      request
    );
  }

  // Crear un usuario con rol administrativo.
  createAdministrativeUser(
    request: CreateAdministrativeUserRequest
  ) {
    return this.http.post<User>(
      `${this.apiUrl}/admin`,
      request
    );
  }

  // Modificar los datos del usuario autenticado.
  updateMyUser(request: UpdateUserRequest) {
    return this.http.patch<User>(
      `${this.apiUrl}/me`,
      request
    );
  }

  // Modificar un usuario por ID como administrador.
  updateAdministrativeUser(
    id: number,
    request: UpdateAdministrativeUserRequest
  ) {
    return this.http.patch<User>(
      `${this.apiUrl}/${id}`,
      request
    );
  }
}