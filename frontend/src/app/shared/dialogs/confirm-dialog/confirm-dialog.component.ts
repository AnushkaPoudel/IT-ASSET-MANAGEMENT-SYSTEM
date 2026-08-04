import { Component, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

export interface ConfirmDialogData {
  title: string;
  message: string;
  confirmLabel?: string;
  cancelLabel?: string;
  icon?: string;
  danger?: boolean;
  /** When true, the dialog also collects a password and returns it (instead of `true`) on confirm. */
  requirePassword?: boolean;
  passwordLabel?: string;
  passwordHint?: string;
}

/** `false` on cancel; `true` on confirm; the entered password string on confirm when `requirePassword` is set. */
export type ConfirmDialogResult = boolean | string;

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
  ],
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss',
})
export class ConfirmDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ConfirmDialogComponent, ConfirmDialogResult>);
  readonly data: ConfirmDialogData = inject(MAT_DIALOG_DATA);

  readonly passwordControl = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.minLength(8), Validators.maxLength(100)],
  });

  onCancel(): void {
    this.dialogRef.close(false);
  }

  onConfirm(): void {
    if (this.data.requirePassword) {
      if (this.passwordControl.invalid) {
        this.passwordControl.markAsTouched();
        return;
      }
      this.dialogRef.close(this.passwordControl.value);
      return;
    }
    this.dialogRef.close(true);
  }
}
