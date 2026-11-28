import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Service } from '@angular/core';

export interface CurrentUser {
  email: string;
  role: string;
}

export interface RegisterUser {
  name: string;
  lastname: string;
  email: string;
  password: string;
}

@Service()
export class AuthService {

  private http = inject(HttpClient);

  login(email: string, password: string) {
    return this.http.post<string>(
      'http://localhost:8080/auth/login',
      { email, password },
      { responseType: 'text' }
    );
  }

  register(user: RegisterUser) {
    return this.http.post(
      'http://localhost:8080/users',
      user
    );
  }

  getCurrentUser() {
    return this.http.get<CurrentUser>(
      'http://localhost:8080/auth/me'
    );
  }
}