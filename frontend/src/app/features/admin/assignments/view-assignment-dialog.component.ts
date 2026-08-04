import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';
import { RequestType } from '../../../core/enums/request-type.enum';

@Component({
  selector: 'app-view-assignment-dialog',
  standalone: true,
  imports: [
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
  ],
  templateUrl: './view-assignment-dialog.component.html',
  styleUrl: './view-assignment-dialog.component.scss',
})
export class ViewAssignmentDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ViewAssignmentDialogComponent>);
  readonly assignment: AssetAssignmentResponse = inject(MAT_DIALOG_DATA);

  readonly AssignmentStatus = AssignmentStatus;

  get requestTypeLabel(): string {
    const map: Record<RequestType, string> = {
      [RequestType.NEW_ASSET]:   'New Asset',
      [RequestType.REPAIR]:      'Repair',
      [RequestType.REPLACEMENT]: 'Replacement',
      [RequestType.RETURN]:      'Return',
    };
    return map[this.assignment.requestType] ?? this.assignment.requestType;
  }
}
