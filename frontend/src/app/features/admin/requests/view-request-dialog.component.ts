import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { RequestResponse } from '../../../core/models/response/request-response.model';
import { RequestType } from '../../../core/enums/request-type.enum';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';

const REQUEST_TYPE_ICONS: Record<RequestType, string> = {
  [RequestType.NEW_ASSET]:   'add_box',
  [RequestType.REPAIR]:      'build',
  [RequestType.REPLACEMENT]: 'sync_alt',
  [RequestType.RETURN]:      'assignment_return',
};

@Component({
  selector: 'app-view-request-dialog',
  standalone: true,
  imports: [
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
    PriorityChipComponent,
    RequestStatusChipComponent,
  ],
  templateUrl: './view-request-dialog.component.html',
  styleUrl: './view-request-dialog.component.scss',
})
export class ViewRequestDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ViewRequestDialogComponent>);
  readonly request: RequestResponse = inject(MAT_DIALOG_DATA);

  get typeIcon(): string {
    return REQUEST_TYPE_ICONS[this.request.requestType] ?? 'assignment';
  }

  get typeLabel(): string {
    const map: Record<RequestType, string> = {
      [RequestType.NEW_ASSET]:   'New Asset',
      [RequestType.REPAIR]:      'Repair',
      [RequestType.REPLACEMENT]: 'Replacement',
      [RequestType.RETURN]:      'Return',
    };
    return map[this.request.requestType] ?? this.request.requestType;
  }
}
