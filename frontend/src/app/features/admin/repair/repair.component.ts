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
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { AdminRequestsService } from '../requests/admin-requests.service';
import { ViewRequestDialogComponent } from '../requests/view-request-dialog.component';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../../shared/dialogs/confirm-dialog/confirm-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';
import { NotificationService } from '../../../core/services/notification.service';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { RequestType } from '../../../core/enums/request-type.enum';
import { RequestStatus } from '../../../core/enums/request-status.enum';
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  SEARCH_DEBOUNCE_MS,
} from '../../../core/constants/app.constants';

@Component({
  selector: 'app-admin-repair',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatDividerModule,
    MatFormFieldModule,
    MatIconModule,
    MatMenuModule,
    MatPaginatorModule,
    MatSelectModule,
    MatSortModule,
    MatTableModule,
    MatTooltipModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
    PriorityChipComponent,
    RequestStatusChipComponent,
  ],
  templateUrl: './repair.component.html',
  styleUrl: './repair.component.scss',
})
export class AdminRepairComponent implements OnInit {

  private readonly service = inject(AdminRequestsService);
  private readonly notification = inject(NotificationService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<RequestResponse>([]);
  readonly displayedColumns = [
    'requestId', 'employee', 'asset', 'priority', 'status', 'createdAt', 'actions',
  ];

  readonly loading = signal<boolean>(false);
  /** id of the row currently being mutated (action in flight), or null */
  readonly mutatingId = signal<number | null>(null);
  readonly requests = signal<RequestResponse[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedStatus = signal<RequestStatus | ''>('');

  readonly searchControl = new FormControl<string>('');

  /** Only REPAIR-type requests belong on this focused view. */
  readonly repairRequests = computed(() =>
    this.requests().filter(r => r.requestType === RequestType.REPAIR)
  );

  readonly filteredRequests = computed(() => {
    let result = this.repairRequests();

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

    const status = this.selectedStatus();
    if (status !== '') result = result.filter(r => r.status === status);

    return result;
  });

  readonly hasActiveFilters = computed(() =>
    !!this.searchQuery() || this.selectedStatus() !== ''
  );

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];
  readonly requestStatuses = Object.values(RequestStatus);

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    // 'employee'/'asset' have no matching property on RequestResponse (computed in the template)
    this.dataSource.sortingDataAccessor = (item, property) => {
      switch (property) {
        case 'employee': return item.employeeName.toLowerCase();
        case 'asset':    return (item.assetName ?? '').toLowerCase();
        default:          return item[property as keyof RequestResponse] as string;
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

  canStartRepair(r: RequestResponse): boolean {
    return r.status === RequestStatus.PENDING_ADMIN;
  }

  canCompleteRepair(r: RequestResponse): boolean {
    return r.status === RequestStatus.IN_PROGRESS;
  }

  clearFilters(): void {
    this.searchControl.setValue('');
    this.selectedStatus.set('');
  }

  onView(r: RequestResponse): void {
    this.dialog.open(ViewRequestDialogComponent, {
      data: r,
      width: '560px',
      maxWidth: '95vw',
      panelClass: 'no-padding-dialog',
    });
  }

  onStartRepair(r: RequestResponse): void {
    const data: ConfirmDialogData = {
      title:        'Start Repair',
      message:      `Start repair for ${r.assetName} (${r.assetCode})? The asset will be marked Under Repair.`,
      confirmLabel: 'Start Repair',
      icon:         'build',
    };
    this.dialog.open(ConfirmDialogComponent, { data, width: '420px', maxWidth: '95vw' })
      .afterClosed().subscribe((confirmed) => {
        if (!confirmed) return;
        this.mutatingId.set(r.requestId);
        this.service.startRepair(r.requestId).subscribe({
          next: () => {
            this.mutatingId.set(null);
            this.notification.success(`Repair started for ${r.assetName}.`);
            this.patchRequestStatus(r.requestId, RequestStatus.IN_PROGRESS);
          },
          error: () => this.mutatingId.set(null),
        });
      });
  }

  onCompleteRepair(r: RequestResponse): void {
    const data: ConfirmDialogData = {
      title:        'Complete Repair',
      message:      `Mark repair complete for ${r.assetName} (${r.assetCode})? The asset will be reassigned to ${r.employeeName}.`,
      confirmLabel: 'Complete Repair',
      icon:         'task_alt',
    };
    this.dialog.open(ConfirmDialogComponent, { data, width: '420px', maxWidth: '95vw' })
      .afterClosed().subscribe((confirmed) => {
        if (!confirmed) return;
        this.mutatingId.set(r.requestId);
        this.service.completeRepair(r.requestId).subscribe({
          next: () => {
            this.mutatingId.set(null);
            this.notification.success(`Repair completed for ${r.assetName}.`);
            this.patchRequestStatus(r.requestId, RequestStatus.COMPLETED);
          },
          error: () => this.mutatingId.set(null),
        });
      });
  }

  private patchRequestStatus(requestId: number, status: RequestStatus): void {
    this.requests.update(list =>
      list.map(r => r.requestId === requestId ? { ...r, status } : r)
    );
  }

  private loadRequests(): void {
    this.loading.set(true);
    this.service.getAllRequests().subscribe({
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
