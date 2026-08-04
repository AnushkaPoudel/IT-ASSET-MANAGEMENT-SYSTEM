import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MatTabsModule } from '@angular/material/tabs';
import { MatIconModule } from '@angular/material/icon';

import { EmployeeHistoryService } from './employee-history.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';
import { EmployeeAssetHistory } from '../../../core/models/response/employee-asset-history.model';
import { RequestHistory } from '../../../core/models/response/request-history.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';
import { RequestType } from '../../../core/enums/request-type.enum';

@Component({
  selector: 'app-employee-history',
  standalone: true,
  imports: [
    DatePipe,
    MatTabsModule,
    MatIconModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
    RequestStatusChipComponent,
  ],
  templateUrl: './history.component.html',
  styleUrl: './history.component.scss',
})
export class EmployeeHistoryComponent implements OnInit {

  private readonly service = inject(EmployeeHistoryService);

  readonly AssignmentStatus = AssignmentStatus;

  readonly loadingAssets = signal<boolean>(false);
  readonly assetHistory = signal<EmployeeAssetHistory[]>([]);

  readonly loadingRequests = signal<boolean>(false);
  readonly requestHistory = signal<RequestHistory[]>([]);

  ngOnInit(): void {
    this.loadingAssets.set(true);
    this.service.getMyAssets().subscribe({
      next: (data) => { this.assetHistory.set(data); this.loadingAssets.set(false); },
      error: () => this.loadingAssets.set(false),
    });

    this.loadingRequests.set(true);
    this.service.getMyRequests().subscribe({
      next: (data) => { this.requestHistory.set(data); this.loadingRequests.set(false); },
      error: () => this.loadingRequests.set(false),
    });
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
}
