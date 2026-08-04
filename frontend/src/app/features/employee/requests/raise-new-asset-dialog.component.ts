import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl } from '@angular/forms';
import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { EmployeeRequestsService } from './employee-requests.service';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { NewAssetRequest } from '../../../core/models/request/new-asset-request.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { AssetCategory } from '../../../core/enums/asset-category.enum';
import { Priority } from '../../../core/enums/priority.enum';
import { REASON_MAX_LENGTH, REASON_MIN_LENGTH } from '../../../core/constants/app.constants';

@Component({
  selector: 'app-raise-new-asset-dialog',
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
  templateUrl: './raise-new-asset-dialog.component.html',
  styleUrl: './request-dialog.component.scss',
})
export class RaiseNewAssetDialogComponent {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<RaiseNewAssetDialogComponent, RequestResponse | null>);
  private readonly service = inject(EmployeeRequestsService);
  private readonly auth = inject(AuthService);
  private readonly notification = inject(NotificationService);

  readonly categories = Object.values(AssetCategory);
  readonly priorities = Object.values(Priority);
  readonly saving = signal<boolean>(false);

  readonly form = this.fb.nonNullable.group({
    requestedCategory: [null as AssetCategory | null, Validators.required],
    priority:          [Priority.MEDIUM as Priority, Validators.required],
    reason:            ['', [Validators.required, Validators.minLength(REASON_MIN_LENGTH), Validators.maxLength(REASON_MAX_LENGTH)]],
  });

  ctrl(name: string): AbstractControl {
    return this.form.get(name)!;
  }

  hasError(field: string, error: string): boolean {
    const c = this.ctrl(field);
    return c.hasError(error) && (c.dirty || c.touched);
  }

  categoryLabel(category: AssetCategory): string {
    return category.toLowerCase().split('_').map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(' ');
  }

  onCancel(): void {
    this.dialogRef.close(null);
  }

  onSave(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const employeeId = this.auth.getCurrentUser()?.employeeId;
    if (!employeeId) return;

    const payload: NewAssetRequest = {
      employeeId,
      requestedCategory: raw.requestedCategory!,
      priority: raw.priority,
      reason: raw.reason,
    };

    this.saving.set(true);
    this.service.raiseNewAsset(payload).subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success('Your request has been submitted for manager approval.');
        this.dialogRef.close(result);
      },
      error: () => this.saving.set(false),
    });
  }
}
