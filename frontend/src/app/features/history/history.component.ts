import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { BookService } from '../../core/book.service';
import { LoanService } from '../../core/loan.service';
import { MemberService } from '../../core/member.service';
import { AlertComponent } from '../../shared/alert.component';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { Book, LoanTransaction, Member } from '../../shared/models';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [DatePipe, FormsModule, NgFor, NgIf, AlertComponent, StatusBadgeComponent],
  templateUrl: './history.component.html'
})
export class HistoryComponent implements OnInit {
  books: Book[] = [];
  members: Member[] = [];
  loans: LoanTransaction[] = [];
  memberId = 0;
  bookId = 0;
  error = '';
  loading = false;

  constructor(
    private readonly bookService: BookService,
    private readonly memberService: MemberService,
    private readonly loanService: LoanService
  ) {}

  ngOnInit(): void {
    forkJoin({
      books: this.bookService.list(),
      members: this.memberService.list()
    }).subscribe({
      next: ({ books, members }) => {
        this.books = books;
        this.members = members;
        this.load();
      },
      error: (err) => this.error = err.message
    });
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.loanService.history({
      memberId: this.memberId || undefined,
      bookId: this.bookId || undefined
    }).subscribe({
      next: (loans) => {
        this.loans = loans;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }
}
