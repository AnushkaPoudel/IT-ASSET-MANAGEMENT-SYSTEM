import { computed, Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';
import { AdminDashboardService } from './admin-dashboard.service';
import { AuthService } from '../../../core/services/auth.service';
import { ROUTES } from '../../../core/constants/route.constants';
import { WARRANTY_CRITICAL_DAYS, WARRANTY_WARNING_DAYS } from '../../../core/constants/app.constants';
import { AdminDashboard } from '../../../core/models/response/admin-dashboard.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { RequestType } from '../../../core/enums/request-type.enum';

/** Rows shown in the Recent Requests panel */
const RECENT_REQUESTS_LIMIT = 6;

interface QuickAction {
  icon: string;
  title: string;
  description: string;
  route: string;
  colorClass: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    DatePipe,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    StatCardComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
    RequestStatusChipComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class AdminDashboardComponent implements OnInit {

  private readonly dashboardService = inject(AdminDashboardService);
  private readonly router = inject(Router);

  // currentUser$ is a BehaviorSubject-backed observable; toSignal gets its initial value synchronously
  private readonly _currentUser = toSignal(inject(AuthService).currentUser$);

  readonly today = new Date();
  readonly routes = ROUTES;

  readonly adminName = computed(() => this._currentUser()?.employeeName ?? 'Administrator');
  readonly loading = signal<boolean>(false);
  readonly dashboard = signal<AdminDashboard | null>(null);

  readonly requestsLoading = signal<boolean>(false);
  readonly recentRequests = signal<RequestResponse[]>([]);

  readonly pendingTotal = computed(() => {
    const d = this.dashboard();
    return d ? d.pendingManagerRequests + d.pendingAdminRequests : 0;
  });

  readonly warrantyAlerts = computed(() =>
    (this.dashboard()?.warrantyReport ?? []).slice(0, 6)
  );

  readonly recentRequestsList = computed(() =>
    [...this.recentRequests()]
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, RECENT_REQUESTS_LIMIT)
  );

  readonly quickActions: QuickAction[] = [
    {
      icon: 'add_box',
      title: 'Add Asset',
      description: 'Register a new asset into the system',
      route: ROUTES.ADMIN.ASSETS,
      colorClass: 'primary',
    },
    {
      icon: 'person_add',
      title: 'Add Employee',
      description: 'Onboard a new team member',
      route: ROUTES.ADMIN.EMPLOYEES,
      colorClass: 'success',
    },
    {
      icon: 'assignment_turned_in',
      title: 'Assign Asset',
      description: 'Assign assets to employees',
      route: ROUTES.ADMIN.ASSIGNMENTS,
      colorClass: 'info',
    },
    {
      icon: 'assessment',
      title: 'View Reports',
      description: 'Analyse detailed asset reports',
      route: ROUTES.ADMIN.REPORTS,
      colorClass: 'warning',
    },
  ];

  ngOnInit(): void {
    this.loadDashboard();
    this.loadRecentRequests();
  }

  navigate(route: string): void {
    this.router.navigate([route]);
  }

  requestTypeLabel(type: RequestType): string {
    const map: Record<RequestType, string> = {
      [RequestType.NEW_ASSET]:   'New Asset',
      [RequestType.REPAIR]:      'Repair',
      [RequestType.REPLACEMENT]: 'Replacement',
      [RequestType.RETURN]:      'Return',
    };
    return map[type] ?? type;
  }

  daysUntilExpiry(warrantyExpiry: string): number {
    const expiry = new Date(warrantyExpiry);
    return Math.ceil((expiry.getTime() - this.today.getTime()) / 86_400_000);
  }

  warrantyUrgency(days: number): 'critical' | 'warning' | 'safe' {
    if (days <= WARRANTY_CRITICAL_DAYS) return 'critical';
    if (days <= WARRANTY_WARNING_DAYS) return 'warning';
    return 'safe';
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

  private loadRecentRequests(): void {
    this.requestsLoading.set(true);
    this.dashboardService.getPendingRequests().subscribe({
      next: (data) => {
        this.recentRequests.set(data);
        this.requestsLoading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.requestsLoading.set(false);
      },
    });
  }
}
