import {
  AfterViewInit, Component, DestroyRef, OnInit, ViewChild, computed, effect, inject, signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime } from 'rxjs/operators';
import { MatSort, MatSortModule } from '@angular/material/sort';
import { MatPaginator, MatPaginatorModule } from '@angular/material/paginator';
import { MatTableDataSource, MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';

import { AdminReportsService } from './admin-reports.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { WarrantyReport } from '../../../core/models/response/warranty-report.model';
import {
  DEFAULT_PAGE_SIZE, PAGE_SIZE_OPTIONS, SEARCH_DEBOUNCE_MS,
  WARRANTY_CRITICAL_DAYS, WARRANTY_WARNING_DAYS,
} from '../../../core/constants/app.constants';

@Component({
  selector: 'app-warranty-report-table',
  standalone: true,
  imports: [
    DatePipe, ReactiveFormsModule, MatIconModule, MatButtonModule, MatTooltipModule,
    MatPaginatorModule, MatSortModule, MatTableModule,
    EmptyStateComponent, LoadingPlaceholderComponent,
  ],
  templateUrl: './warranty-report-table.component.html',
  styleUrl: './report-table.component.scss',
})
export class WarrantyReportTableComponent implements OnInit, AfterViewInit {

  private readonly service = inject(AdminReportsService);
  private readonly destroyRef = inject(DestroyRef);

  @ViewChild(MatSort) private sort!: MatSort;
  @ViewChild(MatPaginator) private paginator!: MatPaginator;

  readonly dataSource = new MatTableDataSource<WarrantyReport>([]);
  readonly displayedColumns = ['assetCode', 'assetName', 'category', 'brand', 'purchaseDate', 'warrantyExpiry'];

  readonly loading = signal<boolean>(false);
  readonly items = signal<WarrantyReport[]>([]);
  readonly searchQuery = signal<string>('');
  readonly searchControl = new FormControl<string>('');

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];

  readonly filteredItems = computed(() => {
    const q = this.searchQuery().toLowerCase().trim();
    if (!q) return this.items();
    return this.items().filter(w =>
      w.assetCode.toLowerCase().includes(q) ||
      w.assetName.toLowerCase().includes(q) ||
      w.brand.toLowerCase().includes(q) ||
      w.model.toLowerCase().includes(q)
    );
  });

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    effect(() => {
      this.dataSource.data = this.filteredItems();
      if (this.dataSource.paginator) this.dataSource.paginator.firstPage();
    });
  }

  ngOnInit(): void {
    this.loading.set(true);
    this.service.getWarrantyReport().subscribe({
      next: (data) => { this.items.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  ngAfterViewInit(): void {
    this.dataSource.sort = this.sort;
    this.dataSource.paginator = this.paginator;
  }

  daysUntilExpiry(warrantyExpiry: string): number {
    return Math.ceil((new Date(warrantyExpiry).getTime() - Date.now()) / 86_400_000);
  }

  warrantyUrgency(days: number): 'critical' | 'warning' | 'safe' {
    if (days <= WARRANTY_CRITICAL_DAYS) return 'critical';
    if (days <= WARRANTY_WARNING_DAYS) return 'warning';
    return 'safe';
  }

  clearSearch(): void {
    this.searchControl.setValue('');
  }
}
