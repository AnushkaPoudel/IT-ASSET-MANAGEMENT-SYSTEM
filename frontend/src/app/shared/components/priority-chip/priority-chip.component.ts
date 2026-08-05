import { Component, input } from '@angular/core';
import { Priority } from '../../../core/enums/priority.enum';

@Component({
  selector: 'app-priority-chip',
  standalone: true,
  templateUrl: './priority-chip.component.html',
  styleUrl: './priority-chip.component.scss',
})
export class PriorityChipComponent {
  // RETURN requests have no priority on the backend (nullable column, never
  // set by the raise-return form), so this must tolerate null/undefined.
  readonly priority = input<Priority | null | undefined>();

  get label(): string {
    const priority = this.priority();
    if (!priority) return 'N/A';

    const map: Record<Priority, string> = {
      [Priority.LOW]:    'Low',
      [Priority.MEDIUM]: 'Medium',
      [Priority.HIGH]:   'High',
    };
    return map[priority] ?? priority;
  }

  get cssModifier(): string {
    return (this.priority() ?? 'none').toLowerCase();
  }
}
