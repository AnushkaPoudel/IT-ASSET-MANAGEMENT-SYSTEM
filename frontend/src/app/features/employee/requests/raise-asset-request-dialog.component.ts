import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { EmployeeRequestsService } from './employee-requests.service';
import { EmployeeHistoryService } from '../history/employee-history.service';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { EmployeeAssetHistory } from '../../../core/models/response/employee-asset-history.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';
import { Priority } from '../../../core/enums/priority.enum';
import { REASON_MAX_LENGTH, REASON_MIN_LENGTH } from '../../../core/constants/app.constants';

export type AssetRequestType = 'REPAIR' | 'REPLACEMENT' | 'RETURN';

export interface RaiseAssetRequestData {
  /** Pre-selected asset (opened from an asset's own action menu). Omit to let the employee pick one. */
  asset?: EmployeeAssetHistory;
  type: AssetRequestType;
}

const COPY: Record<AssetRequestType, { title: string; subtitle: string; icon: string; reasonPlaceholder: string }> = {
  REPAIR: {
    title: 'Report an Issue',
    subtitle: 'Request a repair for an asset',
    icon: 'build',
    reasonPlaceholder: 'What\'s wrong with this asset?',
  },
  REPLACEMENT: {
    title: 'Request a Replacement',
    subtitle: 'Ask for an asset to be swapped out',
    icon: 'sync_alt',
    reasonPlaceholder: 'Why does this asset need to be replaced?',
  },
  RETURN: {
    title: 'Return an Asset',
    subtitle: 'Request to hand an asset back',
    icon: 'assignment_return',
    reasonPlaceholder: 'Why are you returning this asset?',
  },
};

@Component({
  selector: 'app-raise-asset-request-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatIconModule,
    MatDividerModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './raise-asset-request-dialog.component.html',
  styleUrl: './request-dialog.component.scss',
})
export class RaiseAssetRequestDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<RaiseAssetRequestDialogComponent, RequestResponse | null>);
  private readonly service = inject(EmployeeRequestsService);
  private readonly historyService = inject(EmployeeHistoryService);
  private readonly auth = inject(AuthService);
  private readonly notification = inject(NotificationService);

  readonly data = inject<RaiseAssetRequestData>(MAT_DIALOG_DATA);
  readonly copy = COPY[this.data.type];

  /** RETURN has no priority field on the backend request DTO */
  readonly needsPriority = this.data.type !== 'RETURN';
  readonly needsAssetPicker = !this.data.asset;

  readonly priorities = Object.values(Priority);
  readonly saving = signal<boolean>(false);
  readonly loadingAssets = signal<boolean>(false);
  readonly myAssets = signal<EmployeeAssetHistory[]>([]);

  readonly eligibleAssets = computed(() =>
    this.myAssets().filter(a => a.assignmentStatus === AssignmentStatus.ACTIVE)
  );

  readonly form = this.fb.nonNullable.group({
    assetId:  [this.data.asset?.assetId ?? null as number | null, Validators.required],
    priority: [Priority.MEDIUM as Priority],
    reason:   ['', [Validators.required, Validators.minLength(REASON_MIN_LENGTH), Validators.maxLength(REASON_MAX_LENGTH)]],
  });

  ngOnInit(): void {
    if (!this.needsAssetPicker) return;

    this.loadingAssets.set(true);
    this.historyService.getMyAssets().subscribe({
      next: (data) => {
        this.myAssets.set(data);
        this.loadingAssets.set(false);
      },
      error: () => this.loadingAssets.set(false),
    });
  }

  ctrl(name: string): AbstractControl {
    return this.form.get(name)!;
  }

  hasError(field: string, error: string): boolean {
    const c = this.ctrl(field);
    return c.hasError(error) && (c.dirty || c.touched);
  }

  onCancel(): void {
    this.dialogRef.close(null);
  }

  onSave(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }

    const employeeId = this.auth.getCurrentUser()?.employeeId;
    if (!employeeId) return;

    const raw = this.form.getRawValue();
    const assetId = raw.assetId!;

    this.saving.set(true);

    const request$ = this.data.type === 'REPAIR'
      ? this.service.raiseRepair({ employeeId, assetId, reason: raw.reason, priority: raw.priority })
      : this.data.type === 'REPLACEMENT'
        ? this.service.raiseReplacement({ employeeId, assetId, reason: raw.reason, priority: raw.priority })
        : this.service.raiseReturn({ employeeId, assetId, reason: raw.reason });

    request$.subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success('Your request has been submitted for manager approval.');
        this.dialogRef.close(result);
      },
      error: () => this.saving.set(false),
    });
  }
}
