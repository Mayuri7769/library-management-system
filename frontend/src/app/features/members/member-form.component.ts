import { Component, OnInit } from '@angular/core';
import { NgIf } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MemberService } from '../../core/member.service';
import { AlertComponent } from '../../shared/alert.component';

@Component({
  selector: 'app-member-form',
  standalone: true,
  imports: [NgIf, ReactiveFormsModule, RouterLink, AlertComponent],
  templateUrl: './member-form.component.html'
})
export class MemberFormComponent implements OnInit {
  id?: number;
  error = '';
  saving = false;

  form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(140)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(180)]],
    status: this.fb.nonNullable.control<'ACTIVE' | 'INACTIVE'>('ACTIVE', Validators.required)
  });

  constructor(
    private readonly fb: FormBuilder,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly memberService: MemberService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.id = Number(id);
      this.memberService.get(this.id).subscribe({
        next: (member) => this.form.patchValue(member),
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
    const request = this.id
      ? this.memberService.update(this.id, this.form.getRawValue())
      : this.memberService.create(this.form.getRawValue());

    request.subscribe({
      next: () => this.router.navigateByUrl('/members'),
      error: (err) => {
        this.error = err.message;
        this.saving = false;
      }
    });
  }
}
