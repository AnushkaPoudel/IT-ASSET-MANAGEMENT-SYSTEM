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
import { AdminEmployeesService } from './admin-employees.service';
import { AddEmployeeDialogComponent } from './add-employee-dialog.component';
import { ViewEmployeeDialogComponent } from './view-employee-dialog.component';
import { AssignManagerDialogComponent } from './assign-manager-dialog.component';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
  ConfirmDialogResult,
} from '../../../shared/dialogs/confirm-dialog/confirm-dialog.component';
import { StatusChipComponent } from '../../../shared/components/status-chip/status-chip.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingPlaceholderComponent } from '../../../shared/components/loading-placeholder/loading-placeholder.component';
import { NotificationService } from '../../../core/services/notification.service';
import { EmployeeRequest } from '../../../core/models/request/employee-request.model';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { Role } from '../../../core/enums/role.enum';
import { EmployeeStatus } from '../../../core/enums/employee-status.enum';
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZE_OPTIONS,
  SEARCH_DEBOUNCE_MS,
} from '../../../core/constants/app.constants';

@Component({
  selector: 'app-admin-employees',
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
    StatusChipComponent,
    EmptyStateComponent,
    LoadingPlaceholderComponent,
  ],
  templateUrl: './employees.component.html',
  styleUrl: './employees.component.scss',
})
export class AdminEmployeesComponent implements OnInit {

  private readonly service = inject(AdminEmployeesService);
  private readonly notification = inject(NotificationService);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  private readonly sortRef = viewChild(MatSort);
  private readonly paginatorRef = viewChild(MatPaginator);

  readonly dataSource = new MatTableDataSource<EmployeeResponse>([]);
  readonly displayedColumns = [
    'employeeCode', 'name', 'email', 'department',
    'managerName', 'role', 'status', 'actions',
  ];

  readonly loading = signal<boolean>(false);
  /** employeeId of the row currently being mutated (disable/assign-manager), or null */
  readonly mutatingId = signal<number | null>(null);
  readonly employees = signal<EmployeeResponse[]>([]);
  readonly searchQuery = signal<string>('');
  readonly selectedDepartment = signal<string>('');
  readonly selectedRole = signal<Role | ''>('');
  readonly selectedStatus = signal<EmployeeStatus | ''>('');

  readonly searchControl = new FormControl<string>('');

  readonly departments = computed(() =>
    [...new Set(this.employees().map(e => e.department))].sort()
  );

  readonly filteredEmployees = computed(() => {
    let result = this.employees();

    const q = this.searchQuery().toLowerCase().trim();
    if (q) {
      result = result.filter(e =>
        e.employeeCode.toLowerCase().includes(q) ||
        `${e.firstName} ${e.lastName ?? ''}`.toLowerCase().includes(q) ||
        e.email.toLowerCase().includes(q) ||
        e.department.toLowerCase().includes(q)
      );
    }

    const dept = this.selectedDepartment();
    if (dept) result = result.filter(e => e.department === dept);

    const role = this.selectedRole();
    if (role !== '') result = result.filter(e => e.role === role);

    const status = this.selectedStatus();
    if (status !== '') result = result.filter(e => e.status === status);

    return result;
  });

  readonly hasActiveFilters = computed(() =>
    !!this.searchQuery() ||
    !!this.selectedDepartment() ||
    this.selectedRole() !== '' ||
    this.selectedStatus() !== ''
  );

  readonly pageSize = DEFAULT_PAGE_SIZE;
  readonly pageSizeOptions = [...PAGE_SIZE_OPTIONS];
  readonly roles = Object.values(Role);
  readonly statuses = Object.values(EmployeeStatus);

  constructor() {
    this.searchControl.valueChanges.pipe(
      debounceTime(SEARCH_DEBOUNCE_MS),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(v => this.searchQuery.set(v ?? ''));

    // 'name' has no matching property on EmployeeResponse (it's firstName + lastName in the template),
    // so the default accessor can't sort it; other text columns get case-insensitive comparison too.
    this.dataSource.sortingDataAccessor = (item, property) => {
      switch (property) {
        case 'name':        return this.getFullName(item).toLowerCase();
        case 'managerName': return (item.managerName ?? '').toLowerCase();
        case 'employeeCode':
        case 'email':
        case 'department':  return (item[property] ?? '').toLowerCase();
        default:            return item[property as keyof EmployeeResponse] as string;
      }
    };

    effect(() => {
      this.dataSource.data = this.filteredEmployees();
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
    this.loadEmployees();
  }

  getFullName(e: EmployeeResponse): string {
    return `${e.firstName} ${e.lastName ?? ''}`.trim();
  }

  getInitials(e: EmployeeResponse): string {
    return ((e.firstName[0] ?? '') + (e.lastName?.[0] ?? '')).toUpperCase();
  }

  roleLabel(role: Role): string {
    const map: Record<Role, string> = {
      [Role.EMPLOYEE]: 'Employee',
      [Role.MANAGER]:  'Manager',
      [Role.ADMIN]:    'Admin',
    };
    return map[role] ?? role;
  }

  statusLabel(status: EmployeeStatus): string {
    const map: Record<EmployeeStatus, string> = {
      [EmployeeStatus.ACTIVE]:   'Active',
      [EmployeeStatus.INACTIVE]: 'Inactive',
      [EmployeeStatus.ON_LEAVE]: 'On Leave',
      [EmployeeStatus.RESIGNED]: 'Resigned',
    };
    return map[status] ?? status;
  }

  clearFilters(): void {
    this.searchControl.setValue('');
    this.selectedDepartment.set('');
    this.selectedRole.set('');
    this.selectedStatus.set('');
  }

  onAddEmployee(): void {
    const ref = this.dialog.open(AddEmployeeDialogComponent, {
      width: '680px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadEmployees();
    });
  }

  onView(e: EmployeeResponse): void {
    this.dialog.open(ViewEmployeeDialogComponent, {
      data: e,
      width: '520px',
      maxWidth: '95vw',
      panelClass: 'no-padding-dialog',
    });
  }

  onEdit(e: EmployeeResponse): void {
    const ref = this.dialog.open(AddEmployeeDialogComponent, {
      data: e,
      width: '680px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadEmployees();
    });
  }

  onAssignManager(e: EmployeeResponse): void {
    const ref = this.dialog.open(AssignManagerDialogComponent, {
      data: e,
      width: '480px',
      maxWidth: '95vw',
      autoFocus: 'first-tabbable',
      restoreFocus: true,
    });
    ref.afterClosed().subscribe(result => {
      if (result) this.loadEmployees();
    });
  }

  onDisable(e: EmployeeResponse): void {
    const data: ConfirmDialogData = {
      title:            'Deactivate Employee',
      message:          `Are you sure you want to deactivate ${this.getFullName(e)}? They will lose access to the system.`,
      confirmLabel:     'Deactivate',
      cancelLabel:      'Cancel',
      icon:             'block',
      danger:           true,
      requirePassword:  true,
      passwordLabel:    'Password',
      passwordHint:     `This resets ${this.getFullName(e)}'s login password to the value entered here.`,
    };
    this.dialog.open<ConfirmDialogComponent, ConfirmDialogData, ConfirmDialogResult>(
      ConfirmDialogComponent, { data, width: '420px', maxWidth: '95vw' }
    ).afterClosed().subscribe((result) => {
      if (!result) return;
      this.deactivateEmployee(e, result as string);
    });
  }

  private deactivateEmployee(e: EmployeeResponse, password: string): void {
    const payload: EmployeeRequest = {
      employeeCode: e.employeeCode,
      firstName:    e.firstName,
      lastName:     e.lastName || undefined,
      email:        e.email,
      password,
      phone:        e.phone || undefined,
      department:   e.department,
      designation:  e.designation,
      joiningDate:  e.joiningDate || undefined,
      role:         e.role,
      status:       EmployeeStatus.INACTIVE,
      managerId:    e.managerId ?? undefined,
    };

    this.mutatingId.set(e.employeeId);
    this.service.update(e.employeeId, payload).subscribe({
      next: () => {
        this.mutatingId.set(null);
        this.notification.success(`${this.getFullName(e)} has been deactivated.`);
        this.loadEmployees();
      },
      error: () => {
        // errorInterceptor shows the user-facing notification
        this.mutatingId.set(null);
      },
    });
  }

  private loadEmployees(): void {
    this.loading.set(true);
    this.service.getAll().subscribe({
      next: (data) => {
        this.employees.set(data);
        this.loading.set(false);
      },
      error: () => {
        // errorInterceptor handles the user-facing notification
        this.loading.set(false);
      },
    });
  }
}
