import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from './environment';
import { Member, MemberRequest } from '../shared/models';

@Injectable({ providedIn: 'root' })
export class MemberService {
  private readonly baseUrl = `${environment.apiUrl}/members`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Member[]> {
    return this.http.get<Member[]>(this.baseUrl);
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
