import {
  Component, DestroyRef, OnInit, computed, effect, inject, signal, viewChild,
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
import { MatMenuModule } from '@angular/material/menu';
import { MatSelectModule } from '@angular/material/select';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { EmployeeHistoryService } from '../history/employee-history.service';
import { RaiseNewAssetDialogComponent } from './raise-new-asset-dialog.component';
import { RaiseAssetRequestDialogComponent, AssetRequestType } from './raise-asset-request-dialog.component';
import { ViewMyRequestDialogComponent } from './view-my-request-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { PriorityChipComponent } from '../../../shared/components/priority-chip/priority-chip.component';
import { RequestStatusChipComponent } from '../../../shared/components/request-status-chip/request-status-chip.component';
import { RequestHistory } from '../../../core/models/response/request-history.model';
import { RequestType } from '../../../core/enums/request-type.enum';
import { RequestStatus } from '../../../core/enums/request-status.enum';
import { DEFAULT_PAGE_SIZE, PAGE_SIZE_OPTIONS, SEARCH_DEBOUNCE_MS } from '../../../core/constants/app.constants';

@Component({
  selector: 'app-employee-requests',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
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
  templateUrl: './requests.component.html',
  styleUrl: './requests.component.scss',
})
export class EmployeeRequestsComponent implements OnInit {

  private readonly service = inject(EmployeeHistoryService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<RequestHistory>([]);
  readonly displayedColumns = ['requestId', 'requestType', 'assetCode', 'priority', 'status', 'createdAt', 'actions'];

  readonly loading = signal<boolean>(false);
  readonly requests = signal<RequestHistory[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedType = signal<RequestType | ''>('');
  readonly selectedStatus = signal<RequestStatus | ''>('');

  readonly searchControl = new FormControl<string>('');

  readonly requestTypes = Object.values(RequestType);
  readonly requestStatuses = Object.values(RequestStatus);
  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];

  readonly filteredRequests = computed(() => {
    let result = this.requests();

    const q = this.searchQuery().toLowerCase().trim();
    if (q) {
      result = result.filter(r =>
        String(r.requestId).includes(q) ||
        (r.assetCode ?? '').toLowerCase().includes(q) ||
        r.reason.toLowerCase().includes(q)
      );
    }

    const type = this.selectedType();
    if (type) result = result.filter(r => r.requestType === type);

    const status = this.selectedStatus();
    if (status !== '') result = result.filter(r => r.status === status);

    return result;
  });

  readonly hasActiveFilters = computed(() =>
    !!this.searchQuery() || !!this.selectedType() || this.selectedStatus() !== ''
  );

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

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
    this.selectedStatus.set('');
  }

  onView(r: RequestHistory): void {
    this.dialog.open(ViewMyRequestDialogComponent, {
      data: r,
      width: '480px',
      maxWidth: '95vw',
      panelClass: 'no-padding-dialog',
    });
  }

  onRaiseNewAsset(): void {
    const ref = this.dialog.open(RaiseNewAssetDialogComponent, {
      width: '560px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => { if (result) this.loadRequests(); });
  }

  onRaiseAssetRequest(type: AssetRequestType): void {
    const ref = this.dialog.open(RaiseAssetRequestDialogComponent, {
      data: { type },
      width: '560px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => { if (result) this.loadRequests(); });
  }

  private loadRequests(): void {
    this.loading.set(true);
    this.service.getMyRequests().subscribe({
      next: (data) => {
        this.requests.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
