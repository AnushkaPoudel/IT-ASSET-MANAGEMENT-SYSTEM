import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl } from '@angular/forms';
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

import { AdminEmployeesService } from './admin-employees.service';
import { NotificationService } from '../../../core/services/notification.service';
import { EmployeeRequest } from '../../../core/models/request/employee-request.model';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { Role } from '../../../core/enums/role.enum';
import { EmployeeStatus } from '../../../core/enums/employee-status.enum';
import { parseIsoDate, toIsoDate } from '../../../core/utils/date.util';

@Component({
  selector: 'app-add-employee-dialog',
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
  templateUrl: './add-employee-dialog.component.html',
  styleUrl: './add-employee-dialog.component.scss',
})
export class AddEmployeeDialogComponent implements OnInit {

  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<AddEmployeeDialogComponent, EmployeeResponse | null>);
  private readonly service = inject(AdminEmployeesService);
  private readonly notification = inject(NotificationService);

  // null → Add mode; EmployeeResponse → Edit mode
  readonly employee = inject<EmployeeResponse | null>(MAT_DIALOG_DATA, { optional: true }) ?? null;
  readonly isEditMode = !!this.employee;

  readonly roles = Object.values(Role);
  readonly statuses = Object.values(EmployeeStatus);
  readonly managers = signal<EmployeeResponse[]>([]);
  readonly saving = signal<boolean>(false);

  readonly form = this.fb.nonNullable.group({
    employeeCode: ['', [Validators.required, Validators.pattern(/^[A-Za-z0-9_-]{2,20}$/)]],
    firstName:    ['', [Validators.required, Validators.maxLength(50)]],
    lastName:     ['', [Validators.maxLength(50)]],
    email:        ['', [Validators.required, Validators.email, Validators.maxLength(100)]],
    password:     ['', [Validators.required, Validators.minLength(8), Validators.maxLength(100)]],
    phone:        ['', [Validators.pattern(/^\+?[0-9\s\-()]{7,20}$/)]],
    joiningDate:  [null as Date | null],
    department:   ['', Validators.required],
    designation:  ['', [Validators.required, Validators.maxLength(100)]],
    role:         [Role.EMPLOYEE as Role, Validators.required],
    managerId:    [null as number | null],
    status:       [EmployeeStatus.ACTIVE as EmployeeStatus, Validators.required],
  });

  ngOnInit(): void {
    this.service.getManagers().subscribe({
      next: list => this.managers.set(list),
      error: () => {},
    });
    if (this.employee) this.populateForm(this.employee);
  }

  private populateForm(emp: EmployeeResponse): void {
    this.form.patchValue({
      employeeCode: emp.employeeCode,
      firstName:    emp.firstName,
      lastName:     emp.lastName,
      email:        emp.email,
      phone:        emp.phone ?? '',
      joiningDate:  emp.joiningDate ? parseIsoDate(emp.joiningDate) : null,
      department:   emp.department,
      designation:  emp.designation,
      role:         emp.role,
      managerId:    emp.managerId ?? null,
      status:       emp.status,
    });
    this.form.get('employeeCode')?.disable();
  }

  ctrl(name: string): AbstractControl {
    return this.form.get(name)!;
  }

  hasError(field: string, error: string): boolean {
    const c = this.ctrl(field);
    return c.hasError(error) && (c.dirty || c.touched);
  }

  roleLabel(role: Role): string {
    const map: Record<Role, string> = {
      [Role.EMPLOYEE]: 'Employee',
      [Role.MANAGER]:  'Manager',
      [Role.ADMIN]:    'Admin',
    };
    return map[role] ?? role;
  }

  statusLabel(status: EmployeeStatus): string {
    const map: Record<EmployeeStatus, string> = {
      [EmployeeStatus.ACTIVE]:   'Active',
      [EmployeeStatus.INACTIVE]: 'Inactive',
      [EmployeeStatus.ON_LEAVE]: 'On Leave',
      [EmployeeStatus.RESIGNED]: 'Resigned',
    };
    return map[status] ?? status;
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

    const payload: EmployeeRequest = {
      employeeCode: raw.employeeCode,
      firstName:    raw.firstName,
      lastName:     raw.lastName || undefined,
      email:        raw.email,
      password:     raw.password,
      phone:        raw.phone || undefined,
      department:   raw.department,
      designation:  raw.designation,
      joiningDate:  raw.joiningDate ? toIsoDate(raw.joiningDate) : undefined,
      role:         raw.role,
      status:       raw.status,
      managerId:    raw.managerId ?? undefined,
    };

    this.saving.set(true);

    const request$ = this.isEditMode
      ? this.service.update(this.employee!.employeeId, payload)
      : this.service.create(payload);

    request$.subscribe({
      next: (result) => {
        this.saving.set(false);
        this.notification.success(
          this.isEditMode
            ? `${result.firstName} ${result.lastName ?? ''}'s details were updated.`
            : `${result.firstName} ${result.lastName ?? ''} was added successfully.`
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
