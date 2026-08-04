import {
  Component,
  computed,
  DestroyRef,
  effect,
  inject,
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
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { AdminAssignmentsService } from './admin-assignments.service';
import { ViewAssignmentDialogComponent } from './view-assignment-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  SEARCH_DEBOUNCE_MS,
} from '../../../core/constants/app.constants';

type StatusFilter = AssignmentStatus | 'ALL';

@Component({
  selector: 'app-admin-assignments',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatFormFieldModule,
    MatIconModule,
    MatPaginatorModule,
    MatSortModule,
    MatTableModule,
    MatTooltipModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
  ],
  templateUrl: './assignments.component.html',
  styleUrl: './assignments.component.scss',
})
export class AdminAssignmentsComponent {

  private readonly service = inject(AdminAssignmentsService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<AssetAssignmentResponse>([]);
  readonly displayedColumns = [
    'employee', 'asset', 'assignedDate', 'returnInfo', 'status', 'actions',
  ];

  readonly loading = signal<boolean>(false);
  readonly assignments = signal<AssetAssignmentResponse[]>([]);
  readonly searchQuery = signal<string>('');
  readonly statusFilter = signal<StatusFilter>(AssignmentStatus.ACTIVE);

  readonly searchControl = new FormControl<string>('');

  readonly AssignmentStatus = AssignmentStatus;

  readonly filteredAssignments = computed(() => {
    let result = this.assignments();

    const q = this.searchQuery().toLowerCase().trim();
    if (q) {
      result = result.filter(a =>
        a.employeeName.toLowerCase().includes(q) ||
        a.employeeCode.toLowerCase().includes(q) ||
        a.assetName.toLowerCase().includes(q) ||
        a.assetCode.toLowerCase().includes(q)
      );
    }

    return result;
  });

  readonly hasActiveFilters = computed(() => !!this.searchQuery());

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    this.dataSource.sortingDataAccessor = (item, property) => {
      switch (property) {
        case 'employee':   return item.employeeName.toLowerCase();
        case 'asset':      return item.assetName.toLowerCase();
        case 'returnInfo': return item.returnedDate ?? item.expectedReturnDate;
        default:            return item[property as keyof AssetAssignmentResponse] as string;
      }
    };

    effect(() => {
      this.dataSource.data = this.filteredAssignments();
      if (this.dataSource.paginator) this.dataSource.paginator.firstPage();
    });

    // Refetch whenever the Active/Returned/All toggle changes (runs once immediately too)
    effect(() => {
      const status = this.statusFilter();
      this.loadAssignments(status);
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

  clearFilters(): void {
    this.searchControl.setValue('');
  }

  onView(a: AssetAssignmentResponse): void {
    this.dialog.open(ViewAssignmentDialogComponent, {
      data: a,
      width: '560px',
      maxWidth: '95vw',
      panelClass: 'no-padding-dialog',
    });
  }

  private loadAssignments(status: StatusFilter): void {
    this.loading.set(true);
    this.service.getAssignments(status === 'ALL' ? undefined : status).subscribe({
      next: (data) => {
        this.assignments.set(data);
        this.loading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.loading.set(false);
      },
    });
  }
}
