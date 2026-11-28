export interface CreateBookRequest {
  title: string;
  isbn: string;
  publicationDate: string;
  language: string;
  pages: number;
  totalCopies: number;
}