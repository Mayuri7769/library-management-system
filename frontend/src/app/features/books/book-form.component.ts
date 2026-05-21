import { Component, OnInit } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { BookService } from '../../core/book.service';
import { AlertComponent } from '../../shared/alert.component';

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [NgIf, ReactiveFormsModule, RouterLink, AlertComponent],
  templateUrl: './book-form.component.html'
})
export class BookFormComponent implements OnInit {
  id?: number;
  error = '';
  saving = false;

  form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.maxLength(180)]],
    author: ['', [Validators.required, Validators.maxLength(140)]],
    isbn: ['', [Validators.required, Validators.maxLength(32)]],
    category: ['', Validators.maxLength(100)],
    totalCopies: [0, [Validators.required, Validators.min(0)]],
    availableCopies: [0, [Validators.required, Validators.min(0)]],
    shelfLocation: ['', Validators.maxLength(80)]
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly bookService: BookService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.id = Number(id);
      this.bookService.get(this.id).subscribe({
        next: (book) => this.form.patchValue(book),
        error: (err) => this.error = err.message
      });
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    this.error = '';
    const request = this.id
      ? this.bookService.update(this.id, this.form.getRawValue())
      : this.bookService.create(this.form.getRawValue());

    request.subscribe({
      next: () => this.router.navigateByUrl('/books'),
      error: (err) => {
        this.error = err.message;
        this.saving = false;
      }
    });
  }
}
