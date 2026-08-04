import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { debounceTime } from 'rxjs/operators';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDialog } from '@angular/material/dialog';

import { EmployeeHistoryService } from '../history/employee-history.service';
import {
  RaiseAssetRequestDialogComponent,
  AssetRequestType,
} from '../requests/raise-asset-request-dialog.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { EmployeeAssetHistory } from '../../../core/models/response/employee-asset-history.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';
import { SEARCH_DEBOUNCE_MS } from '../../../core/constants/app.constants';

@Component({
  selector: 'app-employee-assets',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatTooltipModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
  ],
  templateUrl: './assets.component.html',
  styleUrl: './assets.component.scss',
})
export class EmployeeAssetsComponent implements OnInit {

  private readonly service = inject(EmployeeHistoryService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal<boolean>(false);
  readonly assets = signal<EmployeeAssetHistory[]>([]);
  readonly searchQuery = signal<string>('');
  readonly searchControl = new FormControl<string>('');

  readonly activeAssets = computed(() =>
    this.assets().filter(a => a.assignmentStatus === AssignmentStatus.ACTIVE)
  );

  readonly filteredAssets = computed(() => {
    const q = this.searchQuery().toLowerCase().trim();
    if (!q) return this.activeAssets();
    return this.activeAssets().filter(a =>
      a.assetName.toLowerCase().includes(q) ||
      a.assetCode.toLowerCase().includes(q) ||
      a.category.toLowerCase().includes(q)
    );
  });

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));
  }

  ngOnInit(): void {
    this.loadAssets();
  }

  raiseRequest(asset: EmployeeAssetHistory, type: AssetRequestType): void {
    const ref = this.dialog.open(RaiseAssetRequestDialogComponent, {
      data: { asset, type },
      width: '560px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadAssets();
    });
  }

  clearSearch(): void {
    this.searchControl.setValue('');
  }

  private loadAssets(): void {
    this.loading.set(true);
    this.service.getMyAssets().subscribe({
      next: (data) => {
        this.assets.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
