import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { BookService } from '../../core/book.service';
import { LoanService } from '../../core/loan.service';
import { MemberService } from '../../core/member.service';
import { AlertComponent } from '../../shared/alert.component';
import { StatusBadgeComponent } from '../../shared/status-badge.component';
import { Book, LoanTransaction, Member } from '../../shared/models';

@Component({
  selector: 'app-circulation',
  standalone: true,
  imports: [DatePipe, NgFor, NgIf, ReactiveFormsModule, AlertComponent, StatusBadgeComponent],
  templateUrl: './circulation.component.html'
})
export class CirculationComponent implements OnInit {
  books: Book[] = [];
  members: Member[] = [];
  loans: LoanTransaction[] = [];
  error = '';
  success = '';
  saving = false;

  form = this.fb.nonNullable.group({
    bookId: [0, [Validators.required, Validators.min(1)]],
    memberId: [0, [Validators.required, Validators.min(1)]],
    dueDate: ['', Validators.required]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly bookService: BookService,
    private readonly memberService: MemberService,
    private readonly loanService: LoanService
  ) {}

  ngOnInit(): void {
    this.load();
    const due = new Date();
    due.setDate(due.getDate() + 14);
    this.form.patchValue({ dueDate: due.toISOString().slice(0, 10) });
  }

  load(): void {
    forkJoin({
      books: this.bookService.list(),
      members: this.memberService.list(),
      loans: this.loanService.history()
    }).subscribe({
      next: ({ books, members, loans }) => {
        this.books = books;
        this.members = members.filter((member) => member.status === 'ACTIVE');
        this.loans = loans.filter((loan) => loan.status !== 'RETURNED');
      },
      error: (err) => this.error = err.message
    });
  }

  issue(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.error = '';
    this.success = '';
    this.loanService.issue(this.form.getRawValue()).subscribe({
      next: () => {
        this.success = 'Book issued successfully';
        this.saving = false;
        this.load();
      },
      error: (err) => {
        this.error = err.message;
        this.saving = false;
      }
    });
  }

  returnBook(loan: LoanTransaction): void {
    this.loanService.returnBook(loan.id).subscribe({
      next: () => {
        this.success = 'Book returned successfully';
        this.load();
      },
      error: (err) => this.error = err.message
    });
  }
}
