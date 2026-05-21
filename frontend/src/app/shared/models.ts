export type MemberStatus = 'ACTIVE' | 'INACTIVE';
export type LoanStatus = 'ISSUED' | 'RETURNED' | 'OVERDUE';

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface Book {
  id: number;
  title: string;
  author: string;
  isbn: string;
  category?: string;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string;
  createdAt: string;
  updatedAt: string;
}

export interface BookRequest {
  title: string;
  author: string;
  isbn: string;
  category?: string;
  totalCopies: number;
  availableCopies: number;
  shelfLocation?: string;
}

export interface Member {
  id: number;
  name: string;
  email: string;
  status: MemberStatus;
  createdAt: string;
  updatedAt: string;
}

export interface MemberRequest {
  name: string;
  email: string;
  status: MemberStatus;
}

export interface LoanTransaction {
  id: number;
  bookId: number;
  bookTitle: string;
  isbn: string;
  memberId: number;
  memberName: string;
  memberEmail: string;
  issuedAt: string;
  dueDate: string;
  returnedAt?: string;
  status: LoanStatus;
  fineAmount: number;
}

export interface IssueBookRequest {
  bookId: number;
  memberId: number;
  dueDate: string;
}

export interface AuditLog {
  id: number;
  action: string;
  entityType: string;
  entityId: number;
  actor: string;
  details: string;
  createdAt: string;
}
