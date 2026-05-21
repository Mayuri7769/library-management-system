import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BookService } from '../../core/book.service';
import { Book, PageResponse } from '../../shared/models';
import { AlertComponent } from '../../shared/alert.component';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [DatePipe, FormsModule, RouterLink, NgFor, NgIf, AlertComponent],
  templateUrl: './book-list.component.html'
})
export class BookListComponent implements OnInit {
  books: Book[] = [];
  page?: PageResponse<Book>;
  query = '';
  sort = 'title,asc';
  loading = false;
  error = '';

  constructor(private readonly bookService: BookService) {}

  ngOnInit(): void {
    this.load(0);
  }

  load(page = 0): void {
    this.loading = true;
    this.error = '';
    this.bookService.page(this.query, page, 10, this.sort).subscribe({
      next: (response) => {
        this.page = response;
        this.books = response.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  delete(book: Book): void {
    if (!confirm(`Delete ${book.title}?`)) {
      return;
    }
    this.bookService.delete(book.id).subscribe({
      next: () => this.load(this.page?.page ?? 0),
      error: (err) => this.error = err.message
    });
  }
}
