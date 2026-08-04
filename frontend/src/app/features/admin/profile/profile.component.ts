import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { AdminEmployeesService } from '../employees/admin-employees.service';
import { AuthService } from '../../../core/services/auth.service';
import { StatusChipComponent } from '../../../shared/components/status-chip/status-chip.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';

@Component({
  selector: 'app-admin-profile',
  standalone: true,
  imports: [DatePipe, MatIconModule, MatDividerModule, StatusChipComponent, LoadingPlaceholderComponent],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class AdminProfileComponent implements OnInit {

  private readonly employeesService = inject(AdminEmployeesService);

  private readonly currentUser = toSignal(inject(AuthService).currentUser$);

  readonly loading = signal<boolean>(false);
  readonly employee = signal<EmployeeResponse | null>(null);

  readonly employeeName = computed(() =>
    this.employee() ? `${this.employee()!.firstName} ${this.employee()!.lastName}` : this.currentUser()?.employeeName ?? ''
  );
  readonly role = computed(() => this.currentUser()?.role ?? '');

  readonly initials = computed(() => {
    const parts = this.employeeName().split(' ').filter(Boolean);
    return parts.map(p => p[0]).slice(0, 2).join('').toUpperCase();
  });

  ngOnInit(): void {
    const employeeId = this.currentUser()?.employeeId;
    if (!employeeId) return;

    this.loading.set(true);
    this.employeesService.getById(employeeId).subscribe({
      next: (data) => { this.employee.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }
}
