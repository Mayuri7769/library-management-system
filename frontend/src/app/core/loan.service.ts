import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from './environment';
import { IssueBookRequest, LoanTransaction, PageResponse } from '../shared/models';

@Injectable({ providedIn: 'root' })
export class LoanService {
  private readonly baseUrl = `${environment.apiUrl}/loans`;

  constructor(private readonly http: HttpClient) {}

  issue(payload: IssueBookRequest): Observable<LoanTransaction> {
    return this.http.post<LoanTransaction>(`${this.baseUrl}/issue`, payload);
  }

  returnBook(id: number): Observable<LoanTransaction> {
    return this.http.patch<LoanTransaction>(`${this.baseUrl}/${id}/return`, {});
  }

  history(filters: { memberId?: number; bookId?: number } = {}): Observable<LoanTransaction[]> {
    return this.historyPage(filters, 0, 1000).pipe(map((page) => page.content));
  }

  historyPage(filters: { memberId?: number; bookId?: number } = {}, page = 0, size = 10, sort = 'issuedAt,desc'): Observable<PageResponse<LoanTransaction>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);
    if (filters.memberId) {
      params = params.set('memberId', filters.memberId);
    }
    if (filters.bookId) {
      params = params.set('bookId', filters.bookId);
    }
    return this.http.get<PageResponse<LoanTransaction>>(this.baseUrl, { params });
  }
}
