import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { ManagerDashboardService } from './manager-dashboard.service';
import { ROUTES } from '../../../core/constants/route.constants';
import { ManagerDashboard } from '../../../core/models/response/manager-dashboard.model';
import { RequestType } from '../../../core/enums/request-type.enum';

@Component({
  selector: 'app-manager-dashboard',
  standalone: true,
  imports: [
    DatePipe,
    MatButtonModule,
    MatIconModule,
    StatCardComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class ManagerDashboardComponent implements OnInit {

  private readonly dashboardService = inject(ManagerDashboardService);
  private readonly router = inject(Router);

  readonly today = new Date();
  readonly routes = ROUTES;

  readonly loading = signal<boolean>(false);
  readonly dashboard = signal<ManagerDashboard | null>(null);

  readonly managerName = computed(() => this.dashboard()?.managerName ?? 'there');
  readonly pendingRequests = computed(() => (this.dashboard()?.pendingRequests ?? []).slice(0, 5));

  ngOnInit(): void {
    this.loadDashboard();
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

  private loadDashboard(): void {
    this.loading.set(true);
    this.dashboardService.getDashboard().subscribe({
      next: (data) => { this.dashboard.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }
}
