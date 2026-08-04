import { computed, Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { AdminDashboardService } from './admin-dashboard.service';
import { AuthService } from '../../../core/services/auth.service';
import { ROUTES } from '../../../core/constants/route.constants';
import { WARRANTY_CRITICAL_DAYS, WARRANTY_WARNING_DAYS } from '../../../core/constants/app.constants';
import { AdminDashboard } from '../../../core/models/response/admin-dashboard.model';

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
    StatCardComponent,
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

  readonly pendingTotal = computed(() => {
    const d = this.dashboard();
    return d ? d.pendingManagerRequests + d.pendingAdminRequests : 0;
  });

  readonly warrantyAlerts = computed(() =>
    (this.dashboard()?.warrantyReport ?? []).slice(0, 6)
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
  }

  navigate(route: string): void {
    this.router.navigate([route]);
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
}
