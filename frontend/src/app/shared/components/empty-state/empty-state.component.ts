import { Component, input, output } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [MatButtonModule, MatIconModule],
  templateUrl: './empty-state.component.html',
  styleUrl: './empty-state.component.scss',
})
export class EmptyStateComponent {
  readonly icon        = input<string>('inbox');
  readonly title       = input.required<string>();
  readonly message     = input<string>('');
  readonly actionLabel = input<string>('');
  readonly actionIcon  = input<string>('add');
  readonly action      = output<void>();
}
