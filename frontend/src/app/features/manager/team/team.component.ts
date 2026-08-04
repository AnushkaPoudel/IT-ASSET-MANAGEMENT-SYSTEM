import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { debounceTime } from 'rxjs/operators';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

import { ManagerDashboardService } from '../dashboard/manager-dashboard.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { StatusChipComponent } from '../../../shared/components/status-chip/status-chip.component';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { SEARCH_DEBOUNCE_MS } from '../../../core/constants/app.constants';

@Component({
  selector: 'app-manager-team',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatIconModule,
    MatTooltipModule,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
    StatusChipComponent,
  ],
  templateUrl: './team.component.html',
  styleUrl: './team.component.scss',
})
export class ManagerTeamComponent implements OnInit {

  private readonly service = inject(ManagerDashboardService);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal<boolean>(false);
  readonly team = signal<EmployeeResponse[]>([]);
  readonly searchQuery = signal<string>('');
  readonly searchControl = new FormControl<string>('');

  readonly filteredTeam = computed(() => {
    const q = this.searchQuery().toLowerCase().trim();
    if (!q) return this.team();
    return this.team().filter(e =>
      `${e.firstName} ${e.lastName}`.toLowerCase().includes(q) ||
      e.employeeCode.toLowerCase().includes(q) ||
      e.designation.toLowerCase().includes(q) ||
      e.department.toLowerCase().includes(q)
    );
  });

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));
  }

  ngOnInit(): void {
    this.loadTeam();
  }

  initials(e: EmployeeResponse): string {
    return `${e.firstName[0] ?? ''}${e.lastName[0] ?? ''}`.toUpperCase();
  }

  clearSearch(): void {
    this.searchControl.setValue('');
  }

  private loadTeam(): void {
    this.loading.set(true);
    this.service.getTeam().subscribe({
      next: (data) => {
        this.team.set(data);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
