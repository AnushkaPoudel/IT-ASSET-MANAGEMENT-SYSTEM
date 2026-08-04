import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
  OnInit,
  signal,
  viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime } from 'rxjs/operators';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { ManagerDashboardService } from '../dashboard/manager-dashboard.service';
import { ManagerDecisionDialogComponent, ManagerDecisionDialogData } from './manager-decision-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { NotificationService } from '../../../core/services/notification.service';
import { PendingApproval } from '../../../core/models/response/pending-approval.model';
import { RequestType } from '../../../core/enums/request-type.enum';
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  SEARCH_DEBOUNCE_MS,
} from '../../../core/constants/app.constants';

@Component({
  selector: 'app-manager-approvals',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatPaginatorModule,
    MatSelectModule,
    MatSortModule,
    MatTableModule,
    MatTooltipModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
  ],
  templateUrl: './approvals.component.html',
  styleUrl: './approvals.component.scss',
})
export class ManagerApprovalsComponent implements OnInit {

  private readonly service = inject(ManagerDashboardService);
  private readonly notification = inject(NotificationService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<PendingApproval>([]);
  readonly displayedColumns = [
    'requestId', 'employee', 'requestType', 'asset', 'priority', 'requestedAt', 'actions',
  ];

  readonly loading = signal<boolean>(false);
  /** id of the row currently being mutated (action in flight), or null */
  readonly mutatingId = signal<number | null>(null);
  readonly requests = signal<PendingApproval[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedType = signal<RequestType | ''>('');

  readonly searchControl = new FormControl<string>('');

  readonly filteredRequests = computed(() => {
    let result = this.requests();

    const q = this.searchQuery().toLowerCase().trim();
    if (q) {
      result = result.filter(r =>
        String(r.requestId).includes(q) ||
        r.employeeName.toLowerCase().includes(q) ||
        r.employeeCode.toLowerCase().includes(q) ||
        (r.assetName ?? '').toLowerCase().includes(q) ||
        (r.assetCode ?? '').toLowerCase().includes(q)
      );
    }

    const type = this.selectedType();
    if (type) result = result.filter(r => r.requestType === type);

    return result;
  });

  readonly hasActiveFilters = computed(() =>
    !!this.searchQuery() || !!this.selectedType()
  );

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];
  readonly requestTypes = Object.values(RequestType);

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    // 'employee'/'asset' have no matching property on PendingApproval (computed in the template)
    this.dataSource.sortingDataAccessor = (item, property) => {
      switch (property) {
        case 'employee': return item.employeeName.toLowerCase();
        case 'asset':    return (item.assetName ?? '').toLowerCase();
        default:          return item[property as keyof PendingApproval] as string;
      }
    };

    effect(() => {
      this.dataSource.data = this.filteredRequests();
      if (this.dataSource.paginator) this.dataSource.paginator.firstPage();
    });

    // The table (and its MatSort/MatPaginator) only mounts once loading() flips to
    // false, so ngAfterViewInit runs too early to see them — reconnect reactively
    // whenever the view queries resolve instead.
    effect(() => {
      const sort = this.sortRef();
      const paginator = this.paginatorRef();
      if (sort) this.dataSource.sort = sort;
      if (paginator) this.dataSource.paginator = paginator;
    });
  }

  ngOnInit(): void {
    this.loadRequests();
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

  clearFilters(): void {
    this.searchControl.setValue('');
    this.selectedType.set('');
  }

  onApprove(r: PendingApproval): void {
    this.openDecisionDialog('APPROVE', r);
  }

  onReject(r: PendingApproval): void {
    this.openDecisionDialog('REJECT', r);
  }

  private openDecisionDialog(action: 'APPROVE' | 'REJECT', r: PendingApproval): void {
    const data: ManagerDecisionDialogData = { action, request: r };
    this.dialog.open(ManagerDecisionDialogComponent, { data, width: '480px', maxWidth: '95vw' })
      .afterClosed().subscribe((result) => {
        if (!result) return;
        this.mutatingId.set(r.requestId);
        const call$ = action === 'APPROVE'
          ? this.service.approve(r.requestId, result)
          : this.service.reject(r.requestId, result);

        call$.subscribe({
          next: () => {
            this.mutatingId.set(null);
            this.notification.success(
              action === 'APPROVE'
                ? `Request approved for ${r.employeeName}.`
                : `Request rejected for ${r.employeeName}.`
            );
            this.requests.update(list => list.filter(item => item.requestId !== r.requestId));
          },
          error: () => this.mutatingId.set(null),
        });
      });
  }

  private loadRequests(): void {
    this.loading.set(true);
    this.service.getPendingRequests().subscribe({
      next: (data) => {
        this.requests.set(data);
        this.loading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.loading.set(false);
      },
    });
  }
}
