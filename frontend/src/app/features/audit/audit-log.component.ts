import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { AuditLogService } from '../../core/audit-log.service';
import { AlertComponent } from '../../shared/alert.component';
import { AuditLog, PageResponse } from '../../shared/models';

@Component({
  selector: 'app-audit-log',
  standalone: true,
  imports: [DatePipe, NgFor, NgIf, AlertComponent],
  templateUrl: './audit-log.component.html'
})
export class AuditLogComponent implements OnInit {
  logs: AuditLog[] = [];
  page?: PageResponse<AuditLog>;
  error = '';
  loading = false;

  constructor(private readonly auditLogService: AuditLogService) {}

  ngOnInit(): void {
    this.load(0);
  }

  load(page: number): void {
    this.loading = true;
    this.error = '';
    this.auditLogService.page(page).subscribe({
      next: (response) => {
        this.page = response;
        this.logs = response.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }
}
