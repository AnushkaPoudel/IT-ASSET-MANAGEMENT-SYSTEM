import { Component, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

import { PendingApproval } from '../../../core/models/response/pending-approval.model';
import { ManagerDecisionRequest } from '../../../core/models/request/manager-decision-request.model';
import { RequestType } from '../../../core/enums/request-type.enum';

export type ManagerDecisionAction = 'APPROVE' | 'REJECT';

export interface ManagerDecisionDialogData {
  action: ManagerDecisionAction;
  request: PendingApproval;
}

const REQUEST_TYPE_LABELS: Record<RequestType, string> = {
  [RequestType.NEW_ASSET]:   'New Asset',
  [RequestType.REPAIR]:      'Repair',
  [RequestType.REPLACEMENT]: 'Replacement',
  [RequestType.RETURN]:      'Return',
};

@Component({
  selector: 'app-manager-decision-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './manager-decision-dialog.component.html',
  styleUrl: './manager-decision-dialog.component.scss',
})
export class ManagerDecisionDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ManagerDecisionDialogComponent, ManagerDecisionRequest | false>);
  readonly data: ManagerDecisionDialogData = inject(MAT_DIALOG_DATA);

  readonly commentsControl = new FormControl('', {
    nonNullable: true,
    validators: [Validators.maxLength(500)],
  });

  get isApprove(): boolean {
    return this.data.action === 'APPROVE';
  }

  get requestTypeLabel(): string {
    return REQUEST_TYPE_LABELS[this.data.request.requestType] ?? this.data.request.requestType;
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }

  onConfirm(): void {
    if (this.commentsControl.invalid) {
      this.commentsControl.markAsTouched();
      return;
    }
    const managerComments = this.commentsControl.value.trim();
    this.dialogRef.close({ managerComments: managerComments || undefined });
  }
}
