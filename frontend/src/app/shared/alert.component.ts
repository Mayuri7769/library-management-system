import { Component, Input } from '@angular/core';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-alert',
  standalone: true,
  imports: [NgIf],
  template: `
    <div *ngIf="message" class="alert" [class.alert-danger]="type === 'danger'" [class.alert-success]="type === 'success'">
      {{ message }}
    </div>
  `
})
export class AlertComponent {
  @Input() message = '';
  @Input() type: 'danger' | 'success' = 'danger';
}
