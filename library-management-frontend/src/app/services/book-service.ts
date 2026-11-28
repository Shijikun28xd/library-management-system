
import { Service } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Book } from '../models/book';
import { CreateBookRequest } from '../models/create-book-request';

@Service()
export class BookService {

  // Cliente HTTP para comunicarse con el backend.
  private http = inject(HttpClient);

  // Consulta todos los libros o aplica los filtros recibidos.
  getBooks(
    title?: string,
    language?: string,
    isbn?: string,
    id?: number
  ) {
    return this.http.get<Book[]>(
      'http://localhost:8080/books',
      {
        params: {
          ...(title ? { title } : {}),
          ...(language ? { language } : {}),
          ...(isbn ? { isbn } : {}),
          ...(id ? { id } : {})
        }
      }
    );
  }

  // Consulta un libro específico mediante su ID.
  getBookById(id: number) {
    return this.http.get<Book>(
      `http://localhost:8080/books/${id}`
    );
  }

  // Registra un nuevo libro en el sistema.
  createBook(request: CreateBookRequest) {
    return this.http.post<Book>(
      'http://localhost:8080/books',
      request
    );
  }

  // Actualiza los datos de un libro existente.
  updateBook(id: number, request: CreateBookRequest) {
    return this.http.put<Book>(
      `http://localhost:8080/books/${id}`,
      request
    );
  }

  // Desactiva un libro mediante su identificador.
  deleteBook(id: number) {
    return this.http.delete<void>(
      `http://localhost:8080/books/${id}`
    );
  }
}
