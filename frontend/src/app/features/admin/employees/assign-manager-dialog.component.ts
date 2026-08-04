import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators, AbstractControl } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

import { AdminEmployeesService } from './admin-employees.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmployeeRequest } from '../../../core/models/request/employee-request.model';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';

@Component({
  selector: 'app-assign-manager-dialog',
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
  templateUrl: './assign-manager-dialog.component.html',
  styleUrl: './assign-manager-dialog.component.scss',
})
export class AssignManagerDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<AssignManagerDialogComponent, EmployeeResponse | null>);
  private readonly service = inject(AdminEmployeesService);
  private readonly notification = inject(NotificationService);

  readonly employee = inject<EmployeeResponse>(MAT_DIALOG_DATA);

  readonly managers = signal<EmployeeResponse[]>([]);
  readonly loadingManagers = signal<boolean>(false);
  readonly saving = signal<boolean>(false);

  // An employee cannot be assigned to themselves as manager
  readonly assignableManagers = computed(() =>
    this.managers().filter(m => m.employeeId !== this.employee.employeeId)
  );

  readonly form = this.fb.nonNullable.group({
    managerId: [this.employee.managerId ?? null as number | null],
    password:  ['', [Validators.required, Validators.minLength(8), Validators.maxLength(100)]],
  });

  get fullName(): string {
    return `${this.employee.firstName} ${this.employee.lastName ?? ''}`.trim();
  }

  ngOnInit(): void {
    this.loadingManagers.set(true);
    this.service.getManagers().subscribe({
      next: (list) => {
        this.managers.set(list);
        this.loadingManagers.set(false);
      },
      error: () => this.loadingManagers.set(false),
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

    const raw = this.form.getRawValue();
    const emp = this.employee;

    const payload: EmployeeRequest = {
      employeeCode: emp.employeeCode,
      firstName:    emp.firstName,
      lastName:     emp.lastName || undefined,
      email:        emp.email,
      password:     raw.password,
      phone:        emp.phone || undefined,
      department:   emp.department,
      designation:  emp.designation,
      joiningDate:  emp.joiningDate || undefined,
      role:         emp.role,
      status:       emp.status,
      managerId:    raw.managerId ?? undefined,
    };

    this.saving.set(true);
    this.service.update(emp.employeeId, payload).subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success(`Manager updated for ${this.fullName}.`);
        this.dialogRef.close(result);
      },
      error: () => {
        // errorInterceptor shows the user-facing notification
        this.saving.set(false);
      },
    });
  }
}
