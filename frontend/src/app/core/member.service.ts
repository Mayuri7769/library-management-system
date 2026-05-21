import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from './environment';
import { Member, MemberRequest, PageResponse } from '../shared/models';

@Injectable({ providedIn: 'root' })
export class MemberService {
  private readonly baseUrl = `${environment.apiUrl}/members`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Member[]> {
    return this.page(0, 1000, 'name,asc').pipe(map((page) => page.content));
  }

  page(page = 0, size = 10, sort = 'name,asc'): Observable<PageResponse<Member>> {
    const params = new HttpParams().set('page', page).set('size', size).set('sort', sort);
    return this.http.get<PageResponse<Member>>(this.baseUrl, { params });
  }

  get(id: number): Observable<Member> {
    return this.http.get<Member>(`${this.baseUrl}/${id}`);
  }

  create(payload: MemberRequest): Observable<Member> {
    return this.http.post<Member>(this.baseUrl, payload);
  }

  update(id: number, payload: MemberRequest): Observable<Member> {
    return this.http.put<Member>(`${this.baseUrl}/${id}`, payload);
  }

  deactivate(id: number): Observable<Member> {
    return this.http.patch<Member>(`${this.baseUrl}/${id}/deactivate`, {});
  }
}
