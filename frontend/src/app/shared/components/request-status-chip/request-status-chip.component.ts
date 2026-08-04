import { Component, input } from '@angular/core';
import { RequestStatus } from '../../../core/enums/request-status.enum';

@Component({
  selector: 'app-request-status-chip',
  standalone: true,
  templateUrl: './request-status-chip.component.html',
  styleUrl: './request-status-chip.component.scss',
})
export class RequestStatusChipComponent {
  readonly status = input.required<RequestStatus>();

  get label(): string {
    const map: Record<RequestStatus, string> = {
      [RequestStatus.PENDING_MANAGER]: 'Pending Manager',
      [RequestStatus.PENDING_ADMIN]:   'Pending Admin',
      [RequestStatus.APPROVED]:        'Approved',
      [RequestStatus.REJECTED]:        'Rejected',
      [RequestStatus.IN_PROGRESS]:     'In Progress',
      [RequestStatus.COMPLETED]:       'Completed',
      [RequestStatus.ON_HOLD]:         'On Hold',
    };
    return map[this.status()] ?? this.status();
  }
}
