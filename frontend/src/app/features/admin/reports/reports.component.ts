import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTabsModule } from '@angular/material/tabs';

import { AdminDashboardService } from '../dashboard/admin-dashboard.service';
import { StatCardComponent } from '../../../shared/components/stat-card/stat-card.component';
import { WarrantyReportTableComponent } from './warranty-report-table.component';
import { DamagedAssetsTableComponent } from './damaged-assets-table.component';
import { ActiveAssignmentsTableComponent } from './active-assignments-table.component';
import { AdminDashboard } from '../../../core/models/response/admin-dashboard.model';

@Component({
  selector: 'app-admin-reports',
  standalone: true,
  imports: [
    MatTabsModule,
    StatCardComponent,
    WarrantyReportTableComponent,
    DamagedAssetsTableComponent,
    ActiveAssignmentsTableComponent,
  ],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss',
})
export class AdminReportsComponent implements OnInit {

  private readonly dashboardService = inject(AdminDashboardService);

  readonly loading = signal<boolean>(false);
  readonly dashboard = signal<AdminDashboard | null>(null);

  ngOnInit(): void {
    this.loading.set(true);
    this.dashboardService.getDashboard().subscribe({
      next: (data) => { this.dashboard.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }
}
