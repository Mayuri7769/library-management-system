import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  template: `<span class="status-pill {{ cssClass }}">{{ status }}</span>`
})
export class StatusBadgeComponent {
  @Input({ required: true }) status = '';

  get cssClass(): string {
    return `status-${this.status.toLowerCase()}`;
  }
}
