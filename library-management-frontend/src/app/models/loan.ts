
export interface Loan {
  loanId: number;
  bookId: number;

  // NUEVO: identificación del usuario que tiene el préstamo
  userId: number;
  userEmail: string;

  loanDate: string;
  dueDate: string;
  returnDate: string | null;
}
