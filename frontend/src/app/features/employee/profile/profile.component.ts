import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';

import { EmployeeDashboardService } from '../dashboard/employee-dashboard.service';
import { AuthService } from '../../../core/services/auth.service';
import { EmployeeDashboard } from '../../../core/models/response/employee-dashboard.model';

@Component({
  selector: 'app-employee-profile',
  standalone: true,
  imports: [MatIconModule, MatDividerModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class EmployeeProfileComponent implements OnInit {

  private readonly dashboardService = inject(EmployeeDashboardService);

  private readonly currentUser = toSignal(inject(AuthService).currentUser$);

  readonly loading = signal<boolean>(false);
  readonly dashboard = signal<EmployeeDashboard | null>(null);

  readonly employeeName = computed(() => this.currentUser()?.employeeName ?? '');
  readonly employeeCode = computed(() => this.currentUser()?.employeeCode ?? '');
  readonly email = computed(() => this.currentUser()?.email ?? '');
  readonly role = computed(() => this.currentUser()?.role ?? '');

  readonly initials = computed(() => {
    const parts = this.employeeName().split(' ').filter(Boolean);
    return parts.map(p => p[0]).slice(0, 2).join('').toUpperCase();
  });

  ngOnInit(): void {
    this.loading.set(true);
    this.dashboardService.getDashboard().subscribe({
      next: (data) => { this.dashboard.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }
}
