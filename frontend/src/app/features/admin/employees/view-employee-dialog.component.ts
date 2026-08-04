import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { StatusChipComponent } from '../../../shared/components/status-chip/status-chip.component';
import { Role } from '../../../core/enums/role.enum';

@Component({
  selector: 'app-view-employee-dialog',
  standalone: true,
  imports: [
    DatePipe,
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    MatDividerModule,
    StatusChipComponent,
  ],
  templateUrl: './view-employee-dialog.component.html',
  styleUrl: './view-employee-dialog.component.scss',
})
export class ViewEmployeeDialogComponent {
  readonly dialogRef = inject(MatDialogRef<ViewEmployeeDialogComponent>);
  readonly employee: EmployeeResponse = inject(MAT_DIALOG_DATA);

  get initials(): string {
    return ((this.employee.firstName[0] ?? '') + (this.employee.lastName?.[0] ?? '')).toUpperCase();
  }

  get fullName(): string {
    return `${this.employee.firstName} ${this.employee.lastName ?? ''}`.trim();
  }

  get roleLabel(): string {
    const map: Record<Role, string> = {
      [Role.EMPLOYEE]: 'Employee',
      [Role.MANAGER]:  'Manager',
      [Role.ADMIN]:    'Admin',
    };
    return map[this.employee.role] ?? this.employee.role;
  }
}
