import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { AdminAssetsService } from './admin-assets.service';
import { NotificationService } from '../../../core/services/notification.service';
import { AssetRequest } from '../../../core/models/request/asset-request.model';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { AssetCategory } from '../../../core/enums/asset-category.enum';
import { parseIsoDate, toIsoDate } from '../../../core/utils/date.util';

function warrantyAfterPurchaseValidator(group: AbstractControl): ValidationErrors | null {
  const purchaseDate = group.get('purchaseDate')?.value as Date | null;
  const warrantyExpiry = group.get('warrantyExpiry')?.value as Date | null;

  if (!purchaseDate || !warrantyExpiry) return null;

  return warrantyExpiry < purchaseDate ? { warrantyBeforePurchase: true } : null;
}

@Component({
  selector: 'app-add-asset-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatIconModule,
    MatDividerModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './add-asset-dialog.component.html',
  styleUrl: './add-asset-dialog.component.scss',
})
export class AddAssetDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<AddAssetDialogComponent, AssetResponse | null>);
  private readonly service = inject(AdminAssetsService);
  private readonly notification = inject(NotificationService);

  // null → Add mode; AssetResponse → Edit mode
  readonly asset = inject<AssetResponse | null>(MAT_DIALOG_DATA, { optional: true }) ?? null;
  readonly isEditMode = !!this.asset;

  readonly categories = Object.values(AssetCategory);
  readonly saving = signal<boolean>(false);

  readonly form = this.fb.nonNullable.group({
    assetCode:      ['', [Validators.required, Validators.maxLength(50)]],
    assetName:      ['', [Validators.required, Validators.maxLength(100)]],
    category:       [AssetCategory.LAPTOP as AssetCategory, Validators.required],
    brand:          ['', [Validators.maxLength(50)]],
    model:          ['', [Validators.maxLength(50)]],
    serialNumber:   ['', [Validators.required, Validators.maxLength(100)]],
    purchaseDate:   [null as Date | null],
    warrantyExpiry: [null as Date | null],
    location:       ['', [Validators.maxLength(100)]],
    assetCondition: ['', [Validators.maxLength(50)]],
  }, { validators: warrantyAfterPurchaseValidator });

  ngOnInit(): void {
    if (this.asset) this.populateForm(this.asset);
  }

  private populateForm(asset: AssetResponse): void {
    this.form.patchValue({
      assetCode:      asset.assetCode,
      assetName:      asset.assetName,
      category:       asset.category,
      brand:          asset.brand ?? '',
      model:          asset.model ?? '',
      serialNumber:   asset.serialNumber,
      purchaseDate:   asset.purchaseDate ? parseIsoDate(asset.purchaseDate) : null,
      warrantyExpiry: asset.warrantyExpiry ? parseIsoDate(asset.warrantyExpiry) : null,
      location:       asset.location ?? '',
      assetCondition: asset.assetCondition ?? '',
    });
  }

  ctrl(name: string): AbstractControl {
    return this.form.get(name)!;
  }

  hasError(field: string, error: string): boolean {
    const c = this.ctrl(field);
    return c.hasError(error) && (c.dirty || c.touched);
  }

  categoryLabel(category: AssetCategory): string {
    return category
      .toLowerCase()
      .split('_')
      .map(w => w.charAt(0).toUpperCase() + w.slice(1))
      .join(' ');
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

    const payload: AssetRequest = {
      assetCode:      raw.assetCode,
      assetName:      raw.assetName,
      category:       raw.category,
      brand:          raw.brand || undefined,
      model:          raw.model || undefined,
      serialNumber:   raw.serialNumber,
      purchaseDate:   raw.purchaseDate ? toIsoDate(raw.purchaseDate) : undefined,
      warrantyExpiry: raw.warrantyExpiry ? toIsoDate(raw.warrantyExpiry) : undefined,
      location:       raw.location || undefined,
      assetCondition: raw.assetCondition || undefined,
    };

    this.saving.set(true);

    const request$ = this.isEditMode
      ? this.service.update(this.asset!.id, payload)
      : this.service.create(payload);

    request$.subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success(
          this.isEditMode
            ? `${result.assetName} was updated successfully.`
            : `${result.assetName} was added successfully.`
        );
        this.dialogRef.close(result);
      },
      error: () => {
        // errorInterceptor shows the user-facing notification (incl. backend validation messages)
        this.saving.set(false);
      },
    });
  }
}
