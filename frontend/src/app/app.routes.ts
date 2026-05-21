import { Routes } from '@angular/router';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { BookListComponent } from './features/books/book-list.component';
import { BookFormComponent } from './features/books/book-form.component';
import { MemberListComponent } from './features/members/member-list.component';
import { MemberFormComponent } from './features/members/member-form.component';
import { CirculationComponent } from './features/circulation/circulation.component';
import { HistoryComponent } from './features/history/history.component';
import { LoginComponent } from './features/login/login.component';
import { AuditLogComponent } from './features/audit/audit-log.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: '', component: DashboardComponent },
  { path: 'books', component: BookListComponent },
  { path: 'books/new', component: BookFormComponent },
  { path: 'books/:id/edit', component: BookFormComponent },
  { path: 'members', component: MemberListComponent },
  { path: 'members/new', component: MemberFormComponent },
  { path: 'members/:id/edit', component: MemberFormComponent },
  { path: 'circulation', component: CirculationComponent },
  { path: 'history', component: HistoryComponent },
  { path: 'audit', component: AuditLogComponent },
  { path: '**', redirectTo: '' }
];
