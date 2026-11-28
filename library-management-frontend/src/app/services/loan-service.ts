import { Service, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Loan as LoanModel } from '../models/loan';

export interface LoanSearchFilters {
  userId?: number;
  bookId?: number;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}

export interface LoanPage {
  content: LoanModel[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface CreateLoanRequest {
  bookId: number;
  userId?: number;
}

@Service()
export class Loan {
  private http = inject(HttpClient);

  // Consulta los préstamos del usuario autenticado.
  getMyLoans() {
    return this.http.get<LoanModel[]>(
      'http://localhost:8080/loans/my/loans'
    );
  }

  // Consulta préstamos aplicando filtros y paginación.
  searchLoans(filters: LoanSearchFilters = {}) {
    let params = new HttpParams();

    if (filters.userId != null) {
      params = params.set('userId', filters.userId);
    }

    if (filters.bookId != null) {
      params = params.set('bookId', filters.bookId);
    }

    if (filters.from) {
      params = params.set('from', filters.from);
    }

    if (filters.to) {
      params = params.set('to', filters.to);
    }

    params = params
      .set('page', filters.page ?? 0)
      .set('size', filters.size ?? 10);

    return this.http.get<LoanPage>(
      'http://localhost:8080/loans',
      { params }
    );
  }

  // Registra un préstamo para el usuario autenticado o para otro usuario.
  createLoan(request: CreateLoanRequest) {
    return this.http.post<LoanModel>(
      'http://localhost:8080/loans',
      request
    );
  }

  // Registra la devolución de un préstamo.
  returnLoan(id: number) {
    return this.http.patch<LoanModel>(
      `http://localhost:8080/loans/${id}`,
      null
    );
  }
}