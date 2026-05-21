import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from './environment';
import { Book, BookRequest, PageResponse } from '../shared/models';

@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly baseUrl = `${environment.apiUrl}/books`;

  constructor(private readonly http: HttpClient) {}

  list(query = ''): Observable<Book[]> {
    return this.page(query, 0, 1000, 'title,asc').pipe(map((page) => page.content));
  }

  page(query = '', page = 0, size = 10, sort = 'title,asc'): Observable<PageResponse<Book>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);
    if (query) {
      params = params.set('query', query);
    }
    return this.http.get<PageResponse<Book>>(this.baseUrl, { params });
  }

  get(id: number): Observable<Book> {
    return this.http.get<Book>(`${this.baseUrl}/${id}`);
  }

  create(payload: BookRequest): Observable<Book> {
    return this.http.post<Book>(this.baseUrl, payload);
  }

  update(id: number, payload: BookRequest): Observable<Book> {
    return this.http.put<Book>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
