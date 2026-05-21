import { Component, OnInit } from '@angular/core';
import { DatePipe, NgFor, NgIf } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MemberService } from '../../core/member.service';
import { Member, PageResponse } from '../../shared/models';
import { AlertComponent } from '../../shared/alert.component';
import { StatusBadgeComponent } from '../../shared/status-badge.component';

@Component({
  selector: 'app-member-list',
  standalone: true,
  imports: [DatePipe, RouterLink, NgFor, NgIf, AlertComponent, StatusBadgeComponent],
  templateUrl: './member-list.component.html'
})
export class MemberListComponent implements OnInit {
  members: Member[] = [];
  page?: PageResponse<Member>;
  loading = false;
  error = '';

  constructor(private readonly memberService: MemberService) {}

  ngOnInit(): void {
    this.load(0);
  }

  load(page = 0): void {
    this.loading = true;
    this.memberService.page(page).subscribe({
      next: (response) => {
        this.page = response;
        this.members = response.content;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message;
        this.loading = false;
      }
    });
  }

  deactivate(member: Member): void {
    this.memberService.deactivate(member.id).subscribe({
      next: () => this.load(this.page?.page ?? 0),
      error: (err) => this.error = err.message
    });
  }
}
