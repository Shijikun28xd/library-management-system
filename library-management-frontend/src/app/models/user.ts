export interface User {
  id: number;
  name: string;
  lastname: string;
  email: string;
  role: string;
  active: boolean;
}

// Datos para crear un usuario normal.
export interface CreateUserRequest {
  name: string;
  lastname: string;
  email: string;
  password: string;
}

// Datos para crear un usuario administrativo.
export interface CreateAdministrativeUserRequest
  extends CreateUserRequest {
  role: string;
}

// Datos opcionales para modificar el perfil propio.
export interface UpdateUserRequest {
  name?: string;
  lastname?: string;
  email?: string;
  password?: string;
}

// Datos opcionales para modificar otro usuario como ADMIN.
export interface UpdateAdministrativeUserRequest
  extends UpdateUserRequest {
  role?: string;
  active?: boolean;
}