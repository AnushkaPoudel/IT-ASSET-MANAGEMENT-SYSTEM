import { Component, input } from '@angular/core';
import { Priority } from '../../../core/enums/priority.enum';

@Component({
  selector: 'app-priority-chip',
  standalone: true,
  templateUrl: './priority-chip.component.html',
  styleUrl: './priority-chip.component.scss',
})
export class PriorityChipComponent {
  readonly priority = input.required<Priority>();

  get label(): string {
    const map: Record<Priority, string> = {
      [Priority.LOW]:    'Low',
      [Priority.MEDIUM]: 'Medium',
      [Priority.HIGH]:   'High',
    };
    return map[this.priority()] ?? this.priority();
  }
}
