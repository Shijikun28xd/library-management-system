
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { timeout } from 'rxjs';
import { Router } from '@angular/router';

import { Loan, CreateLoanRequest } from '../services/loan-service';
import { Loan as LoanModel } from '../models/loan';
import { Session } from '../services/session';

@Component({
  imports: [FormsModule],
  selector: 'app-loans',
  styleUrl: './loans.css',
  templateUrl: './loans.html',
})
export class Loans implements OnInit {

  private router = inject(Router);
  private loanService = inject(Loan);
  private session = inject(Session);

  // Regresa al menú principal.
  goToMain() {
    this.router.navigate(['/main']);
  }

  // Almacena los préstamos y controla los estados de la pantalla.
  loans = signal<LoanModel[]>([]);
  loading = signal(false);
  errorMessage = signal('');
  noResultsMessage = signal('');

  // Mensajes de creación y devolución.
  createSuccessMessage = signal('');
  createErrorMessage = signal('');
  returnSuccessMessage = signal('');
  returnErrorMessage = signal('');

  // Identifica los permisos del usuario autenticado.
  isUser = signal(false);
  isStaff = signal(false);

  // Datos del formulario de creación.
  bookIdInput: number | null = null;
  userIdLoanInput: number | null = null;
  creatingLoan = signal(false);

  // Identifica el préstamo que se está devolviendo.
  returningLoanId = signal<number | null>(null);

  // Filtros de búsqueda.
  userIdInput: number | null = null;
  bookIdFilterInput: number | null = null;
  fromInput = '';
  toInput = '';

  // Controla la paginación.
  currentPage = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);
  pageSize = signal(10);

  // Identifica el rol y configura la carga inicial.
  ngOnInit() {
    const role = this.session.getUser()?.role;

    if (role === 'USER') {
      this.isUser.set(true);

      // USER consulta únicamente sus propios préstamos.
      this.loadMyLoans();

    } else if (
      role === 'ADMIN' ||
      role === 'EMPLOYEE' ||
      role === 'ADMIN_MASTER'
    ) {
      this.isStaff.set(true);

      // El personal consulta los préstamos mediante filtros
      // o utilizando la opción Consultar todos.

    } else {
      this.errorMessage.set(
        'No se pudo identificar tu rol. Inicia sesión nuevamente.'
      );
    }
  }

  // Comprueba si el usuario puede consultar préstamos administrativos.
  canSearchAllLoans(): boolean {
    return this.isStaff();
  }

  // Comprueba si el usuario puede registrar devoluciones.
  canReturnLoan(loan: LoanModel): boolean {
    return (
      this.isStaff() ||
      this.isUser()
    ) && loan.returnDate === null;
  }

  // Consulta los préstamos del usuario autenticado.
  private loadMyLoans() {
    if (!this.isUser()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');
    this.noResultsMessage.set('');

    this.loanService.getMyLoans()
      .pipe(timeout({ first: 10000 }))
      .subscribe({
        next: loans => {
          this.loans.set(loans);

          this.noResultsMessage.set(
            loans.length === 0
              ? 'No tienes préstamos registrados.'
              : ''
          );

          this.loading.set(false);
        },
        error: error => this.handleError(error),
      });
  }

  // Registra un préstamo según el rol del usuario autenticado.
  createLoan() {
    this.createSuccessMessage.set('');
    this.createErrorMessage.set('');

    // Solo los roles autorizados pueden registrar préstamos.
    if (!this.isUser() && !this.isStaff()) {
      this.createErrorMessage.set(
        'No tienes permisos para registrar préstamos.'
      );
      return;
    }

    // Evita enviar solicitudes simultáneas.
    if (this.creatingLoan()) {
      return;
    }

    // Valida el ID del libro.
    if (
      this.bookIdInput === null ||
      !Number.isInteger(this.bookIdInput) ||
      this.bookIdInput <= 0
    ) {
      this.createErrorMessage.set(
        'El ID del libro debe ser un número entero mayor que cero.'
      );
      return;
    }

    // El personal administrativo debe indicar el usuario destinatario.
    if (
      this.isStaff() &&
      (
        this.userIdLoanInput === null ||
        !Number.isInteger(this.userIdLoanInput) ||
        this.userIdLoanInput <= 0
      )
    ) {
      this.createErrorMessage.set(
        'El ID del usuario debe ser un número entero mayor que cero.'
      );
      return;
    }

    const request: CreateLoanRequest = {
      bookId: this.bookIdInput,
      ...(this.isStaff()
        ? { userId: this.userIdLoanInput! }
        : {})
    };

    this.creatingLoan.set(true);

    this.loanService.createLoan(request)
      .pipe(timeout({ first: 10000 }))
      .subscribe({
        next: loan => {
          this.createSuccessMessage.set(
            `El préstamo ${loan.loanId} se registró correctamente.`
          );

          this.bookIdInput = null;
          this.userIdLoanInput = null;
          this.creatingLoan.set(false);

          // Actualiza la consulta después de crear el préstamo.
          if (this.isStaff()) {
            this.loadAllLoans(0);
          } else {
            this.loadMyLoans();
          }
        },
        error: error => {
          this.creatingLoan.set(false);
          this.createErrorMessage.set(
            this.getHttpErrorMessage(error)
          );
        },
      });
  }

  // Solicita confirmación y registra la devolución de un préstamo.
  returnLoan(loan: LoanModel) {

    // Verifica permisos y que el préstamo siga activo.
    if (
      !this.canReturnLoan(loan) ||
      this.returningLoanId() !== null
    ) {
      return;
    }

    this.returnSuccessMessage.set('');
    this.returnErrorMessage.set('');

    const confirmed = window.confirm(
      `¿Estás seguro de que deseas registrar la devolución del préstamo ${loan.loanId}?`
    );

    if (!confirmed) {
      return;
    }

    this.returningLoanId.set(loan.loanId);

    this.loanService.returnLoan(loan.loanId)
      .pipe(timeout({ first: 10000 }))
      .subscribe({
        next: updatedLoan => {
          // Actualiza el préstamo devuelto sin recargar toda la consulta.
          this.loans.update(items =>
            items.map(item =>
              item.loanId === updatedLoan.loanId
                ? updatedLoan
                : item
            )
          );

          this.returnSuccessMessage.set(
            `La devolución del préstamo ${loan.loanId} se registró correctamente.`
          );

          this.returningLoanId.set(null);
        },
        error: error => {
          this.returnErrorMessage.set(
            this.getHttpErrorMessage(error)
          );

          this.returningLoanId.set(null);
        },
      });
  }

  // Limpia los filtros y consulta todos los préstamos.
  consultarTodos() {

    if (!this.canSearchAllLoans()) {
      return;
    }

    this.userIdInput = null;
    this.bookIdFilterInput = null;
    this.fromInput = '';
    this.toInput = '';

    this.errorMessage.set('');
    this.noResultsMessage.set('');
    this.currentPage.set(0);

    this.loadAllLoans(0);
  }

  // Busca préstamos aplicando los criterios indicados.
  searchLoans() {

    if (!this.canSearchAllLoans()) {
      this.errorMessage.set(
        'No tienes permisos para buscar préstamos de otros usuarios.'
      );
      return;
    }

    // Exige al menos un criterio de búsqueda.
    if (
      this.userIdInput === null &&
      this.bookIdFilterInput === null &&
      !this.fromInput &&
      !this.toInput
    ) {
      this.errorMessage.set(
        'Debes introducir al menos un parámetro de búsqueda.'
      );
      return;
    }

    // Valida el ID del usuario.
    if (
      this.userIdInput !== null &&
      (
        !Number.isInteger(this.userIdInput) ||
        this.userIdInput <= 0
      )
    ) {
      this.errorMessage.set(
        'El ID del usuario debe ser un número entero mayor que cero.'
      );
      return;
    }

    // Valida el ID del libro.
    if (
      this.bookIdFilterInput !== null &&
      (
        !Number.isInteger(this.bookIdFilterInput) ||
        this.bookIdFilterInput <= 0
      )
    ) {
      this.errorMessage.set(
        'El ID del libro debe ser un número entero mayor que cero.'
      );
      return;
    }

    // Comprueba que la fecha inicial no sea posterior a la final.
    if (
      this.fromInput &&
      this.toInput &&
      this.fromInput > this.toInput
    ) {
      this.errorMessage.set(
        'La fecha inicial no puede ser posterior a la fecha final.'
      );
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');
    this.noResultsMessage.set('');

    this.currentPage.set(0);

    this.loadAllLoans(0);
  }

  
  // Limpia los filtros y resultados de búsqueda.
  clearFilters() {

    this.userIdInput = null;
    this.bookIdFilterInput = null;
    this.fromInput = '';
    this.toInput = '';

    this.errorMessage.set('');
    this.noResultsMessage.set('');

    // USER conserva su consulta de préstamos propios.
    if (this.isUser()) {
      this.loadMyLoans();
      return;
    }

    // El personal administrativo limpia los resultados.
    this.loans.set([]);
    this.currentPage.set(0);
    this.totalPages.set(0);
    this.totalElements.set(0);
  }

  // Consulta la página anterior.
  previousPage() {
    if (
      this.canSearchAllLoans() &&
      this.currentPage() > 0 &&
      !this.loading()
    ) {
      this.loadAllLoans(this.currentPage() - 1);
    }
  }

  // Consulta la página siguiente.
  nextPage() {
    if (
      this.canSearchAllLoans() &&
      this.currentPage() + 1 < this.totalPages() &&
      !this.loading()
    ) {
      this.loadAllLoans(this.currentPage() + 1);
    }
  }

  // Cambia la cantidad de préstamos mostrados por página.
  changePageSize(size: number) {

    if (
      !this.canSearchAllLoans() ||
      ![5, 10, 20].includes(size)
    ) {
      return;
    }

    this.pageSize.set(size);
    this.loadAllLoans(0);
  }

  // Consulta préstamos aplicando los filtros actuales y la página indicada.
  private loadAllLoans(page: number) {

    // Impide consultas administrativas desde un rol USER.
    if (!this.canSearchAllLoans()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');
    this.noResultsMessage.set('');

    this.loanService.searchLoans({
      userId: this.userIdInput ?? undefined,
      bookId: this.bookIdFilterInput ?? undefined,
      from: this.fromInput || undefined,
      to: this.toInput || undefined,
      page,
      size: this.pageSize(),
    })
      .pipe(timeout({ first: 10000 }))
      .subscribe({
        next: result => {
          this.loans.set(result.content);
          this.currentPage.set(result.number);
          this.totalPages.set(result.totalPages);
          this.totalElements.set(result.totalElements);

          this.noResultsMessage.set(
            result.content.length === 0
              ? 'No se encontraron préstamos con los parámetros indicados.'
              : ''
          );

          this.loading.set(false);
        },
        error: error => this.handleError(error),
      });
  }

  // Traduce los errores HTTP a mensajes comprensibles.
  private getHttpErrorMessage(error: HttpErrorResponse): string {
    switch (error.status) {
      case 0:
        return 'No se pudo conectar con el servidor. Comprueba tu conexión e inténtalo nuevamente.';

      case 400:
        return 'La solicitud no es válida. Revisa los datos e inténtalo nuevamente.';

      case 401:
        return 'Tu sesión ha expirado o no es válida. Inicia sesión nuevamente.';

      case 403:
        return 'No tienes permisos para realizar esta operación.';

      case 404:
        return 'No se encontró el préstamo, libro o usuario solicitado.';

      case 409:
        return 'La operación no se pudo completar debido a un conflicto con los datos.';

      case 422:
        return 'Los datos enviados no cumplen las condiciones necesarias.';

      default:
        if (error.status >= 500) {
          return 'El servidor encontró un problema. Inténtalo más tarde.';
        }

        return 'Ocurrió un error inesperado al procesar la solicitud.';
    }
  }

  // Controla errores HTTP y tiempos de espera de las consultas.
  private handleError(error: any) {
    this.loading.set(false);

    if (error.name === 'TimeoutError') {
      this.errorMessage.set(
        'La solicitud de préstamos está tardando demasiado. Inténtalo nuevamente.'
      );
      return;
    }

    this.errorMessage.set(
      this.getHttpErrorMessage(error)
    );
  }
}
