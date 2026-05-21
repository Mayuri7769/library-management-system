import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BookService } from '../../core/book.service';
import { MemberService } from '../../core/member.service';
import { LoanService } from '../../core/loan.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  books = 0;
  members = 0;
  activeLoans = 0;

  constructor(
    private readonly booksApi: BookService,
    private readonly membersApi: MemberService,
    private readonly loansApi: LoanService
  ) {}

  ngOnInit(): void {
    forkJoin({
      books: this.booksApi.list(),
      members: this.membersApi.list(),
      loans: this.loansApi.history()
    }).subscribe(({ books, members, loans }) => {
      this.books = books.length;
      this.members = members.length;
      this.activeLoans = loans.filter((loan) => loan.status !== 'RETURNED').length;
    });
  }
}
