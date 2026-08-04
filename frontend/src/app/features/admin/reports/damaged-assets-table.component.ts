import {
  Component, DestroyRef, OnInit, computed, effect, inject, signal, viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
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
import { DamagedAsset } from '../../../core/models/response/damaged-asset.model';
import { DEFAULT_PAGE_SIZE, PAGE_SIZE_OPTIONS, SEARCH_DEBOUNCE_MS } from '../../../core/constants/app.constants';

@Component({
  selector: 'app-damaged-assets-table',
  standalone: true,
  imports: [
    ReactiveFormsModule, MatIconModule, MatButtonModule, MatTooltipModule,
    MatPaginatorModule, MatSortModule, MatTableModule,
    EmptyStateComponent, LoadingPlaceholderComponent,
  ],
  templateUrl: './damaged-assets-table.component.html',
  styleUrl: './report-table.component.scss',
})
export class DamagedAssetsTableComponent implements OnInit {

  private readonly service = inject(AdminReportsService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<DamagedAsset>([]);
  readonly displayedColumns = ['assetCode', 'assetName', 'category', 'brand', 'location', 'assetCondition'];

  readonly loading = signal<boolean>(false);
  readonly items = signal<DamagedAsset[]>([]);
  readonly searchQuery = signal<string>('');
  readonly searchControl = new FormControl<string>('');

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];

  readonly filteredItems = computed(() => {
    const q = this.searchQuery().toLowerCase().trim();
    if (!q) return this.items();
    return this.items().filter(d =>
      d.assetCode.toLowerCase().includes(q) ||
      d.assetName.toLowerCase().includes(q) ||
      d.brand.toLowerCase().includes(q) ||
      d.location.toLowerCase().includes(q)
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
    this.loading.set(true);
    this.service.getDamagedAssets().subscribe({
      next: (data) => { this.items.set(data); this.loading.set(false); },
      error: () => this.loading.set(false),
    });
  }

  clearSearch(): void {
    this.searchControl.setValue('');
  }
}
