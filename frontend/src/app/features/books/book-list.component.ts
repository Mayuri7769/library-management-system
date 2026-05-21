import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BookService } from '../../core/book.service';
import { Book } from '../../shared/models';
import { AlertComponent } from '../../shared/alert.component';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [DatePipe, FormsModule, RouterLink, NgFor, NgIf, AlertComponent],
  templateUrl: './book-list.component.html'
})
export class BookListComponent implements OnInit {
  books: Book[] = [];
  query = '';
  loading = false;
  error = '';

  constructor(private readonly bookService: BookService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.bookService.list(this.query).subscribe({
      next: (books) => {
        this.books = books;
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
      next: () => this.load(),
      error: (err) => this.error = err.message
    });
  }
}
