import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';
import { EmployeeDashboardService } from './employee-dashboard.service';
import { AuthService } from '../../../core/services/auth.service';
import { ROUTES } from '../../../core/constants/route.constants';
import { EmployeeDashboard } from '../../../core/models/response/employee-dashboard.model';

@Component({
  selector: 'app-employee-dashboard',
  standalone: true,
  imports: [
    DatePipe,
    MatButtonModule,
    MatIconModule,
    StatCardComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
    RequestStatusChipComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class EmployeeDashboardComponent implements OnInit {

  private readonly dashboardService = inject(EmployeeDashboardService);
  private readonly router = inject(Router);

  private readonly _currentUser = toSignal(inject(AuthService).currentUser$);

  readonly today = new Date();
  readonly routes = ROUTES;

  readonly employeeName = computed(() => this._currentUser()?.employeeName ?? 'there');
  readonly loading = signal<boolean>(false);
  readonly dashboard = signal<EmployeeDashboard | null>(null);

  readonly recentRequests = computed(() => (this.dashboard()?.recentRequests ?? []).slice(0, 5));
  readonly activeAssignments = computed(() => (this.dashboard()?.activeAssignments ?? []).slice(0, 5));

  ngOnInit(): void {
    this.loadDashboard();
  }

  navigate(route: string): void {
    this.router.navigate([route]);
  }

  private loadDashboard(): void {
    this.loading.set(true);
    this.dashboardService.getDashboard().subscribe({
      next: (data) => {
        this.dashboard.set(data);
        this.loading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.loading.set(false);
      },
    });
  }
}
