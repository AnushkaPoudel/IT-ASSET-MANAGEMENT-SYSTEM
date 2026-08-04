import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { AdminRequestsService } from './admin-requests.service';
import { AdminAssetsService } from '../assets/admin-assets.service';
import { AssetAutocompleteComponent } from '../../../shared/components/asset-autocomplete/asset-autocomplete.component';
import { AuthService } from '../../../core/services/auth.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AssignReplacementRequest } from '../../../core/models/request/assign-replacement-request.model';
import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { AssetStatus } from '../../../core/enums/asset-status.enum';

@Component({
  selector: 'app-assign-replacement-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatDividerModule,
    MatProgressSpinnerModule,
    AssetAutocompleteComponent,
  ],
  templateUrl: './assign-replacement-dialog.component.html',
  styleUrl: './assign-replacement-dialog.component.scss',
})
export class AssignReplacementDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<AssignReplacementDialogComponent, AssetAssignmentResponse | null>);
  private readonly service = inject(AdminRequestsService);
  private readonly assetsService = inject(AdminAssetsService);
  private readonly auth = inject(AuthService);
  private readonly notification = inject(NotificationService);

  readonly request = inject<RequestResponse>(MAT_DIALOG_DATA);

  readonly allAssets = signal<AssetResponse[]>([]);
  readonly loadingAssets = signal<boolean>(false);
  readonly saving = signal<boolean>(false);

  // The asset currently held by the employee, looked up from the full asset list so we
  // know its category (RequestResponse doesn't carry the category of a linked asset).
  readonly currentAsset = computed(() =>
    this.allAssets().find(a => a.id === this.request.assetId) ?? null
  );

  // Same-category available assets, like New Asset requests load available assets for
  // the requested category. Falls back to any available asset if the current asset's
  // category can't be determined, rather than showing an empty list.
  readonly eligibleAssets = computed(() => {
    const current = this.currentAsset();
    return this.allAssets().filter(a =>
      a.status === AssetStatus.AVAILABLE &&
      a.id !== this.request.assetId &&
      (current ? a.category === current.category : true)
    );
  });

  readonly form = this.fb.nonNullable.group({
    replacementAssetId: [null as number | null, Validators.required],
    assignedBy:          [this.auth.getCurrentUser()?.employeeName ?? '', [Validators.required, Validators.maxLength(100)]],
    comments:             ['', [Validators.required, Validators.maxLength(100)]],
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
    const control = this.ctrl('replacementAssetId');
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

    const payload: AssignReplacementRequest = {
      replacementAssetId: raw.replacementAssetId!,
      assignedBy:          raw.assignedBy,
      comments:             raw.comments,
    };

    this.saving.set(true);
    this.service.replaceAsset(this.request.requestId, payload).subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success(`${result.assetName} was assigned to ${result.employeeName} as a replacement.`);
        this.dialogRef.close(result);
      },
      error: () => {
        // errorInterceptor shows the user-facing notification
        this.saving.set(false);
      },
    });
  }
}
