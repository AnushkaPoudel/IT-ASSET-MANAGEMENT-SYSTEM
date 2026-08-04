import { Component, input } from '@angular/core';
import { EmployeeStatus } from '../../../core/enums/employee-status.enum';

@Component({
  selector: 'app-status-chip',
  standalone: true,
  templateUrl: './status-chip.component.html',
  styleUrl: './status-chip.component.scss',
})
export class StatusChipComponent {
  readonly status = input.required<EmployeeStatus>();

  get label(): string {
    const map: Record<EmployeeStatus, string> = {
      [EmployeeStatus.ACTIVE]:   'Active',
      [EmployeeStatus.INACTIVE]: 'Inactive',
      [EmployeeStatus.ON_LEAVE]: 'On Leave',
      [EmployeeStatus.RESIGNED]: 'Resigned',
    };
    return map[this.status()] ?? this.status();
  }
}
