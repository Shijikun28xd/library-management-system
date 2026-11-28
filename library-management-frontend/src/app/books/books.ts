import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';

import { BookService } from '../services/book-service';
import { Book } from '../models/book';
import { CreateBookRequest } from '../models/create-book-request';
import { Session } from '../services/session';

type BooksView = 'menu' | 'create' | 'consult' | 'edit';

@Component({
  imports: [CommonModule, FormsModule],
  selector: 'app-books',
  styleUrl: './books.css',
  templateUrl: './books.html',
})
export class Books {

  private router = inject(Router);
  private bookService = inject(BookService);
  private session = inject(Session);

  // Controla la pantalla visible del módulo.
  currentView = signal<BooksView>('menu');

  // Comprueba si el usuario tiene permisos para gestionar libros.
  canManageBooks(): boolean {
    const role = this.session.getUser()?.role;

    return role === 'EMPLOYEE' ||
           role === 'ADMIN' ||
           role === 'ADMIN_MASTER';
  }

  // Navega al panel principal.
  goToMain() {
    this.router.navigate(['/main']);
  }

  // Regresa al menú de operaciones de libros.
  goToBooksMenu() {
    this.currentView.set('menu');
  }

  // Abre el formulario de creación limpio.
  openCreate() {
    if (!this.canManageBooks()) {
      return;
    }

    this.clearCreateForm();
    this.currentView.set('create');
  }

  // Abre la consulta sin conservar resultados anteriores.
  openConsult() {
    this.clearConsultResults();
    this.currentView.set('consult');
  }

  // Abre la edición sin conservar datos anteriores.
  openEdit() {
    if (!this.canManageBooks()) {
      return;
    }

    this.cancelEdit();
    this.currentView.set('edit');
  }

  // Almacena los resultados de las consultas.
  books: Book[] = [];

  selectedBook = signal<Book | null>(null);
  searchError = signal(false);
  invalidId = signal(false);
  showAllBooks = signal(false);
  noTitleResults = signal(false);

  selectedFilters = signal<string[]>([]);

  // Controla los mensajes de creación.
  createSuccessMessage = signal('');
  createErrorMessage = signal('');

  // Controla la búsqueda y edición de libros.
  editBookId: number | null = null;
  editingBook = signal<Book | null>(null);
  editErrorMessage = signal('');
  editSuccessMessage = signal('');
  editInvalidId = signal(false);

  // Controla los mensajes de eliminación.
  deleteSuccessMessage = signal('');
  deleteErrorMessage = signal('');

  // Identifica el libro que se está eliminando.
  deletingBookId = signal<number | null>(null);

  // Datos independientes para la edición.
  editBookData: CreateBookRequest = {
    title: '',
    isbn: '',
    publicationDate: '',
    language: '',
    pages: 1,
    totalCopies: 1
  };

  // Impide seleccionar fechas de publicación futuras.
  maxPublicationDate = new Date(
    Date.now() - new Date().getTimezoneOffset() * 60000
  ).toISOString().slice(0, 10);

  // Datos del formulario de creación.
  newBook: CreateBookRequest = {
    title: '',
    isbn: '',
    publicationDate: '',
    language: '',
    pages: 1,
    totalCopies: 1
  };

  // Filtros disponibles para consultar libros.
  filterOptions = [
    { value: 'title', label: 'Título' },
    { value: 'language', label: 'Idioma' },
    { value: 'isbn', label: 'ISBN' },
    { value: 'id', label: 'ID del libro' }
  ];

  // Valores introducidos en los filtros.
  titleFilter = '';
  languageFilter = '';
  isbnFilter = '';
  bookIdFilter: number | null = null;

  searchValidationMessage = signal('');
  httpErrorMessage = signal('');

  // Traduce los errores HTTP a mensajes comprensibles.
  private getHttpErrorMessage(error: HttpErrorResponse): string {
    switch (error.status) {
      case 0:
        return 'No se pudo conectar con el servidor. Comprueba tu conexión e inténtalo nuevamente.';

      case 400:
        return 'Los datos enviados no son válidos. Revisa la información e inténtalo nuevamente.';

      case 401:
        return 'Tu sesión ha expirado o no es válida. Inicia sesión nuevamente.';

      case 403:
        return 'No tienes permisos para realizar esta operación.';

      case 404:
        return 'No se encontró el recurso solicitado.';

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

  // Limpia los campos y mensajes del formulario de creación.
  clearCreateForm() {
    this.newBook = {
      title: '',
      isbn: '',
      publicationDate: '',
      language: '',
      pages: 1,
      totalCopies: 1
    };

    this.createSuccessMessage.set('');
    this.createErrorMessage.set('');
  }

  // Limpia todos los filtros, resultados y mensajes de consulta.
  clearConsultResults() {
    this.selectedFilters.set([]);

    this.titleFilter = '';
    this.languageFilter = '';
    this.isbnFilter = '';
    this.bookIdFilter = null;

    this.clearConsultOutput();
  }

  // Limpia los resultados y mensajes sin borrar los filtros.
  private clearConsultOutput() {
    this.books = [];
    this.selectedBook.set(null);
    this.showAllBooks.set(false);
    this.noTitleResults.set(false);
    this.searchError.set(false);
    this.invalidId.set(false);

    this.httpErrorMessage.set('');
    this.searchValidationMessage.set('');
  }

  // Limpia los datos y mensajes de búsqueda y edición.
  cancelEdit() {
    this.editingBook.set(null);
    this.editBookId = null;

    this.editBookData = {
      title: '',
      isbn: '',
      publicationDate: '',
      language: '',
      pages: 1,
      totalCopies: 1
    };

    this.editErrorMessage.set('');
    this.editSuccessMessage.set('');
    this.editInvalidId.set(false);
  }

  // Busca un libro por su identificador.
  searchBookById(id: number) {
    this.clearConsultOutput();

    if (!Number.isInteger(id) || id < 1) {
      this.invalidId.set(true);
      return;
    }

    this.bookService.getBookById(id).subscribe({
      next: book => {
        this.selectedBook.set(book);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 404) {
          this.searchError.set(true);
        } else {
          this.httpErrorMessage.set(
            this.getHttpErrorMessage(error)
          );
        }
      }
    });
  }

  // Consulta todos los libros disponibles.
  loadAllBooks() {
    this.clearConsultResults();

    this.bookService.getBooks().subscribe({
      next: books => {
        this.books = books;
        this.showAllBooks.set(true);
        this.noTitleResults.set(books.length === 0);
      },
      error: (error: HttpErrorResponse) => {
        this.httpErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Consulta libros aplicando los filtros seleccionados.
  searchBooks() {
    const filters = this.selectedFilters();

    const title = filters.includes('title')
      ? this.titleFilter.trim()
      : '';

    const language = filters.includes('language')
      ? this.languageFilter
      : '';

    const isbn = filters.includes('isbn')
      ? this.isbnFilter.trim()
      : '';

    const id = filters.includes('id')
      ? this.bookIdFilter
      : null;

    this.clearConsultOutput();

    if (filters.length === 0) {
      this.searchValidationMessage.set(
        'Selecciona al menos un filtro para realizar la búsqueda.'
      );
      return;
    }

    const missingValue =
      (filters.includes('title') && !title) ||
      (filters.includes('language') && !language) ||
      (filters.includes('isbn') && !isbn) ||
      (filters.includes('id') && (id === null || id === undefined));

    if (missingValue) {
      this.searchValidationMessage.set(
        'Completa todos los criterios de búsqueda seleccionados.'
      );
      return;
    }

    if (
      filters.includes('id') &&
      (!Number.isInteger(id) || id! < 1)
    ) {
      this.searchValidationMessage.set(
        'El ID debe ser un número entero positivo.'
      );
      return;
    }

    this.bookService.getBooks(
      title || undefined,
      language || undefined,
      isbn || undefined,
      id ?? undefined
    ).subscribe({
      next: books => {
        this.books = books;
        this.showAllBooks.set(true);
        this.noTitleResults.set(books.length === 0);
      },
      error: (error: HttpErrorResponse) => {
        this.httpErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Elimina un filtro sin modificar los demás.
  removeFilter(filter: string) {
    this.selectedFilters.update(filters =>
      filters.filter(item => item !== filter)
    );

    switch (filter) {
      case 'title':
        this.titleFilter = '';
        break;

      case 'language':
        this.languageFilter = '';
        break;

      case 'isbn':
        this.isbnFilter = '';
        break;

      case 'id':
        this.bookIdFilter = null;
        break;
    }

    this.clearConsultOutput();
  }

  // Busca un libro activo y carga sus datos para editarlos.
  searchBookToEdit() {
    if (!this.canManageBooks()) {
      return;
    }

    this.editErrorMessage.set('');
    this.editSuccessMessage.set('');
    this.editInvalidId.set(false);
    this.editingBook.set(null);

    this.editBookData = {
      title: '',
      isbn: '',
      publicationDate: '',
      language: '',
      pages: 1,
      totalCopies: 1
    };

    if (
      this.editBookId === null ||
      !Number.isInteger(this.editBookId) ||
      this.editBookId < 1
    ) {
      this.editInvalidId.set(true);
      return;
    }

    this.bookService.getBookById(this.editBookId).subscribe({
      next: book => {
        this.editingBook.set(book);

        this.editBookData = {
          title: book.title,
          isbn: book.isbn,
          publicationDate: book.publicationDate,
          language: book.language,
          pages: book.pages,
          totalCopies: book.totalCopies
        };
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 404) {
          this.editErrorMessage.set(
            'No se encontró un libro activo con ese ID.'
          );
        } else {
          this.editErrorMessage.set(
            this.getHttpErrorMessage(error)
          );
        }
      }
    });
  }

  // Actualiza los datos del libro seleccionado.
  updateBook() {
    if (!this.canManageBooks()) {
      return;
    }

    const book = this.editingBook();

    if (!book) {
      this.editErrorMessage.set(
        'Primero debes buscar un libro para modificarlo.'
      );
      return;
    }

    this.editErrorMessage.set('');
    this.editSuccessMessage.set('');

    this.bookService.updateBook(
      book.id,
      this.editBookData
    ).subscribe({
      next: updatedBook => {
        this.editingBook.set(updatedBook);

        this.editBookData = {
          title: updatedBook.title,
          isbn: updatedBook.isbn,
          publicationDate: updatedBook.publicationDate,
          language: updatedBook.language,
          pages: updatedBook.pages,
          totalCopies: updatedBook.totalCopies
        };

        this.editSuccessMessage.set(
          `El libro "${updatedBook.title}" se actualizó correctamente.`
        );
      },
      error: (error: HttpErrorResponse) => {
        this.editErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }

  // Elimina lógicamente un libro después de confirmar la operación.
  deleteBook(book: Book) {
    if (!this.canManageBooks()) {
      return;
    }

    if (this.deletingBookId() !== null) {
      return;
    }

    this.deleteSuccessMessage.set('');
    this.deleteErrorMessage.set('');

    const confirmed = window.confirm(
      `¿Estás seguro de que deseas eliminar el libro "${book.title}" (ID: ${book.id})?`
    );

    if (!confirmed) {
      return;
    }

    this.deletingBookId.set(book.id);

    this.bookService.deleteBook(book.id).subscribe({
      next: () => {
        this.books = this.books.filter(item => item.id !== book.id);

        this.noTitleResults.set(this.books.length === 0);

        if (this.selectedBook()?.id === book.id) {
          this.selectedBook.set(null);
        }

        this.deleteSuccessMessage.set(
          `El libro "${book.title}" se eliminó correctamente.`
        );

        this.deletingBookId.set(null);
      },
      error: (error: HttpErrorResponse) => {
        this.deleteErrorMessage.set(
          this.getHttpErrorMessage(error)
        );

        this.deletingBookId.set(null);
      }
    });
  }

  // Registra un libro y muestra el resultado de la operación.
  createBook() {
    if (!this.canManageBooks()) {
      return;
    }

    this.createSuccessMessage.set('');
    this.createErrorMessage.set('');

    this.bookService.createBook(this.newBook).subscribe({
      next: book => {
        const message =
          `El libro "${book.title}" se registró correctamente.`;

        this.clearCreateForm();
        this.createSuccessMessage.set(message);
      },
      error: (error: HttpErrorResponse) => {
        this.createErrorMessage.set(
          this.getHttpErrorMessage(error)
        );
      }
    });
  }
}