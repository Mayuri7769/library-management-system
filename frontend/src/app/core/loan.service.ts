import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from './environment';
import { IssueBookRequest, LoanTransaction } from '../shared/models';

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
    let params = new HttpParams();
    if (filters.memberId) {
      params = params.set('memberId', filters.memberId);
    }
    if (filters.bookId) {
      params = params.set('bookId', filters.bookId);
    }
    return this.http.get<LoanTransaction[]>(this.baseUrl, { params });
  }
}
