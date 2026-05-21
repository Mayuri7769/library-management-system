import { Component, OnInit } from '@angular/core';
import { DatePipe, DecimalPipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { BookService } from '../../core/book.service';
import { LoanService } from '../../core/loan.service';
import { MemberService } from '../../core/member.service';
import { AlertComponent } from '../../shared/alert.component';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { Book, LoanTransaction, Member, PageResponse } from '../../shared/models';

@Component({
  selector: 'app-history',
  standalone: true,
  imports: [DatePipe, DecimalPipe, FormsModule, NgFor, NgIf, AlertComponent, StatusBadgeComponent],
  templateUrl: './history.component.html'
})
export class HistoryComponent implements OnInit {
  books: Book[] = [];
  members: Member[] = [];
  loans: LoanTransaction[] = [];
  page?: PageResponse<LoanTransaction>;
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
        this.load(0);
      },
      error: (err) => this.error = err.message
    });
  }

  load(page = 0): void {
    this.loading = true;
    this.error = '';
    this.loanService.historyPage({
      memberId: this.memberId || undefined,
      bookId: this.bookId || undefined
    }, page).subscribe({
      next: (response) => {
        this.page = response;
        this.loans = response.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }
}
