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
import { AdminAssetsService } from './admin-assets.service';
import { AddAssetDialogComponent } from './add-asset-dialog.component';
import { ViewAssetDialogComponent } from './view-asset-dialog.component';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../../shared/dialogs/confirm-dialog/confirm-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { NotificationService } from '../../../core/services/notification.service';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { AssetCategory } from '../../../core/enums/asset-category.enum';
import { AssetStatus } from '../../../core/enums/asset-status.enum';
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  SEARCH_DEBOUNCE_MS,
  WARRANTY_CRITICAL_DAYS,
  WARRANTY_WARNING_DAYS,
} from '../../../core/constants/app.constants';

@Component({
  selector: 'app-admin-assets',
  standalone: true,
  imports: [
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
  ],
  templateUrl: './assets.component.html',
  styleUrl: './assets.component.scss',
})
export class AdminAssetsComponent implements OnInit {

  private readonly service = inject(AdminAssetsService);
  private readonly notification = inject(NotificationService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<AssetResponse>([]);
  readonly displayedColumns = [
    'assetCode', 'name', 'serialNumber',
    'status', 'warrantyExpiry', 'location', 'actions',
  ];

  readonly loading = signal<boolean>(false);
  /** id of the row currently being mutated (delete), or null */
  readonly mutatingId = signal<number | null>(null);
  readonly assets = signal<AssetResponse[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedCategory = signal<AssetCategory | ''>('');
  readonly selectedStatus = signal<AssetStatus | ''>('');

  readonly searchControl = new FormControl<string>('');

  readonly filteredAssets = computed(() => {
    let result = this.assets();

    const q = this.searchQuery().toLowerCase().trim();
    if (q) {
      result = result.filter(a =>
        a.assetCode.toLowerCase().includes(q) ||
        a.assetName.toLowerCase().includes(q) ||
        a.serialNumber.toLowerCase().includes(q) ||
        (a.brand ?? '').toLowerCase().includes(q) ||
        (a.model ?? '').toLowerCase().includes(q)
      );
    }

    const category = this.selectedCategory();
    if (category) result = result.filter(a => a.category === category);

    const status = this.selectedStatus();
    if (status !== '') result = result.filter(a => a.status === status);

    return result;
  });

  readonly hasActiveFilters = computed(() =>
    !!this.searchQuery() ||
    !!this.selectedCategory() ||
    this.selectedStatus() !== ''
  );

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];
  readonly categories = Object.values(AssetCategory);
  readonly statuses = Object.values(AssetStatus);

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    // 'name' has no matching property on AssetResponse (it's assetName in the template);
    // other text columns get case-insensitive comparison too.
    this.dataSource.sortingDataAccessor = (item, property) => {
      switch (property) {
        case 'name':           return item.assetName.toLowerCase();
        case 'assetCode':
        case 'serialNumber':
        case 'location':       return (item[property] ?? '').toLowerCase();
        case 'warrantyExpiry': return item.warrantyExpiry ?? '';
        default:                return item[property as keyof AssetResponse] as string;
      }
    };

    effect(() => {
      this.dataSource.data = this.filteredAssets();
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
    this.loadAssets();
  }

  categoryLabel(category: AssetCategory): string {
    return category
      .toLowerCase()
      .split('_')
      .map(w => w.charAt(0).toUpperCase() + w.slice(1))
      .join(' ');
  }

  statusLabel(status: AssetStatus): string {
    const map: Record<AssetStatus, string> = {
      [AssetStatus.AVAILABLE]:    'Available',
      [AssetStatus.ASSIGNED]:     'Assigned',
      [AssetStatus.UNDER_REPAIR]: 'Under Repair',
      [AssetStatus.DAMAGED]:      'Damaged',
      [AssetStatus.RETIRED]:      'Retired',
    };
    return map[status] ?? status;
  }

  daysUntilExpiry(warrantyExpiry: string): number {
    const expiry = new Date(warrantyExpiry);
    return Math.ceil((expiry.getTime() - Date.now()) / 86_400_000);
  }

  warrantyUrgency(days: number): 'critical' | 'warning' | 'safe' {
    if (days <= WARRANTY_CRITICAL_DAYS) return 'critical';
    if (days <= WARRANTY_WARNING_DAYS) return 'warning';
    return 'safe';
  }

  canDelete(asset: AssetResponse): boolean {
    return asset.status === AssetStatus.AVAILABLE;
  }

  clearFilters(): void {
    this.searchControl.setValue('');
    this.selectedCategory.set('');
    this.selectedStatus.set('');
  }

  onAddAsset(): void {
    const ref = this.dialog.open(AddAssetDialogComponent, {
      width: '680px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadAssets();
    });
  }

  onView(asset: AssetResponse): void {
    this.dialog.open(ViewAssetDialogComponent, {
      data: asset,
      width: '520px',
      maxWidth: '95vw',
      panelClass: 'no-padding-dialog',
    });
  }

  onEdit(asset: AssetResponse): void {
    const ref = this.dialog.open(AddAssetDialogComponent, {
      data: asset,
      width: '680px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadAssets();
    });
  }

  onDelete(asset: AssetResponse): void {
    if (!this.canDelete(asset)) return;

    const data: ConfirmDialogData = {
      title:        'Delete Asset',
      message:      `Are you sure you want to delete ${asset.assetName} (${asset.assetCode})? This cannot be undone.`,
      confirmLabel: 'Delete',
      cancelLabel:  'Cancel',
      icon:         'delete_outline',
      danger:       true,
    };
    this.dialog.open(ConfirmDialogComponent, { data, width: '420px', maxWidth: '95vw' })
      .afterClosed().subscribe((confirmed) => {
        if (confirmed) this.deleteAsset(asset);
      });
  }

  private deleteAsset(asset: AssetResponse): void {
    this.mutatingId.set(asset.id);
    this.service.delete(asset.id).subscribe({
      next: () => {
        this.mutatingId.set(null);
        this.notification.success(`${asset.assetName} has been deleted.`);
        this.loadAssets();
      },
      error: () => {
        // errorInterceptor shows the user-facing notification
        this.mutatingId.set(null);
      },
    });
  }

  private loadAssets(): void {
    this.loading.set(true);
    this.service.getAll().subscribe({
      next: (data) => {
        this.assets.set(data);
        this.loading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.loading.set(false);
      },
    });
  }
}
