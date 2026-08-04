import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

export type StatCardColor = 'primary' | 'info' | 'warning' | 'error' | 'success';

@Component({
  selector: 'app-stat-card',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './stat-card.component.html',
  styleUrl: './stat-card.component.scss',
})
export class StatCardComponent {
  readonly icon = input.required<string>();
  readonly title = input.required<string>();
  readonly value = input<number | string>(0);
  readonly subtitle = input<string>('');
  readonly color = input<StatCardColor>('primary');
  readonly loading = input<boolean>(false);
}
