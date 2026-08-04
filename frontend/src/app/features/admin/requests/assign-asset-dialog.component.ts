import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { AdminRequestsService } from './admin-requests.service';
import { AdminAssetsService } from '../assets/admin-assets.service';
import { AssetAutocompleteComponent } from '../../../shared/components/asset-autocomplete/asset-autocomplete.component';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AssignAssetRequest } from '../../../core/models/request/assign-asset-request.model';
import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { AssetStatus } from '../../../core/enums/asset-status.enum';
import { toIsoDate } from '../../../core/utils/date.util';

function futureDateValidator(control: AbstractControl): ValidationErrors | null {
  const value = control.value as Date | null;
  if (!value) return null;

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return value > today ? null : { notFuture: true };
}

@Component({
  selector: 'app-assign-asset-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatIconModule,
    MatDividerModule,
    MatProgressSpinnerModule,
    AssetAutocompleteComponent,
  ],
  templateUrl: './assign-asset-dialog.component.html',
  styleUrl: './assign-asset-dialog.component.scss',
})
export class AssignAssetDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<AssignAssetDialogComponent, AssetAssignmentResponse | null>);
  private readonly service = inject(AdminRequestsService);
  private readonly assetsService = inject(AdminAssetsService);
  private readonly auth = inject(AuthService);
  private readonly notification = inject(NotificationService);

  readonly request = inject<RequestResponse>(MAT_DIALOG_DATA);

  readonly allAssets = signal<AssetResponse[]>([]);
  readonly loadingAssets = signal<boolean>(false);
  readonly saving = signal<boolean>(false);

  // Only AVAILABLE assets matching the requested category can fulfil a NEW_ASSET request
  readonly eligibleAssets = computed(() =>
    this.allAssets().filter(a =>
      a.status === AssetStatus.AVAILABLE && a.category === this.request.requestedCategory
    )
  );

  readonly form = this.fb.nonNullable.group({
    assetId:            [null as number | null, Validators.required],
    expectedReturnDate: [null as Date | null, [Validators.required, futureDateValidator]],
    assignedBy:         [this.auth.getCurrentUser()?.employeeName ?? '', [Validators.required, Validators.maxLength(100)]],
    comments:           ['', [Validators.required, Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    this.loadingAssets.set(true);
    this.assetsService.getAll().subscribe({
      next: (assets) => {
        this.allAssets.set(assets);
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

  onAssetSelected(asset: AssetResponse | null): void {
    const control = this.ctrl('assetId');
    control.setValue(asset?.id ?? null);
    control.markAsDirty();
    control.markAsTouched();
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

    const payload: AssignAssetRequest = {
      requestId:           this.request.requestId,
      employeeId:          this.request.employeeId,
      assetId:              raw.assetId!,
      assignedBy:           raw.assignedBy,
      expectedReturnDate:   toIsoDate(raw.expectedReturnDate!),
      comments:             raw.comments,
    };

    this.saving.set(true);
    this.service.assignAsset(payload).subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success(`${result.assetName} was assigned to ${result.employeeName}.`);
        this.dialogRef.close(result);
      },
      error: () => {
        // errorInterceptor shows the user-facing notification
        this.saving.set(false);
      },
    });
  }
}
