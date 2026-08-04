import { Routes } from '@angular/router';

import { AuthLayoutComponent } from './layouts/auth-layout/auth-layout.component';
import { MainLayoutComponent } from './layouts/main-layout/main-layout.component';

import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

import { Role } from './core/enums/role.enum';

export const routes: Routes = [

  /* --------------------------------------------------------------------------
   * Default Route
   * -------------------------------------------------------------------------- */

  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'login',
  },

  /* --------------------------------------------------------------------------
   * Authentication
   * -------------------------------------------------------------------------- */

  {
    path: '',
    component: AuthLayoutComponent,
    children: [

      {
        path: 'login',
        loadComponent: () =>
          import('./features/auth/login/login.component')
            .then(m => m.LoginComponent),
      },

      {
        path: 'forgot-password',
        loadComponent: () =>
          import('./features/auth/forgot-password/forgot-password.component')
            .then(m => m.ForgotPasswordComponent),
      },

      {
        path: 'unauthorized',
        loadComponent: () =>
          import('./features/auth/unauthorized/unauthorized.component')
            .then(m => m.UnauthorizedComponent),
      },

    ],
  },

  /* --------------------------------------------------------------------------
   * Protected Routes
   * -------------------------------------------------------------------------- */

  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [authGuard],
    children: [

      /* ==========================================================
       * Employee
       * ========================================================== */

      {
        path: 'employee',
        canActivate: [roleGuard],
        data: { role: Role.EMPLOYEE },
        children: [

          {
            path: 'dashboard',
            loadComponent: () =>
              import('./features/employee/dashboard/dashboard.component')
                .then(m => m.EmployeeDashboardComponent),
          },

          {
            path: 'assets',
            loadComponent: () =>
              import('./features/employee/assets/assets.component')
                .then(m => m.EmployeeAssetsComponent),
          },

          {
            path: 'requests',
            loadComponent: () =>
              import('./features/employee/requests/requests.component')
                .then(m => m.EmployeeRequestsComponent),
          },

          {
            path: 'history',
            loadComponent: () =>
              import('./features/employee/history/history.component')
                .then(m => m.EmployeeHistoryComponent),
          },

          {
            path: 'profile',
            loadComponent: () =>
              import('./features/employee/profile/profile.component')
                .then(m => m.EmployeeProfileComponent),
          },

        ],
      },

      /* ==========================================================
       * Manager
       * ========================================================== */

      {
        path: 'manager',
        canActivate: [roleGuard],
        data: { role: Role.MANAGER },
        children: [

          {
            path: 'dashboard',
            loadComponent: () =>
              import('./features/manager/dashboard/dashboard.component')
                .then(m => m.ManagerDashboardComponent),
          },

          {
            path: 'approvals',
            loadComponent: () =>
              import('./features/manager/approvals/approvals.component')
                .then(m => m.ManagerApprovalsComponent),
          },

          {
            path: 'team',
            loadComponent: () =>
              import('./features/manager/team/team.component')
                .then(m => m.ManagerTeamComponent),
          },

          {
            path: 'history',
            loadComponent: () =>
              import('./features/manager/history/history.component')
                .then(m => m.ManagerHistoryComponent),
          },

          {
            path: 'profile',
            loadComponent: () =>
              import('./features/manager/profile/profile.component')
                .then(m => m.ManagerProfileComponent),
          },

        ],
      },

      /* ==========================================================
       * Admin
       * ========================================================== */

      {
        path: 'admin',
        canActivate: [roleGuard],
        data: { role: Role.ADMIN },
        children: [

          {
            path: 'dashboard',
            loadComponent: () =>
              import('./features/admin/dashboard/dashboard.component')
                .then(m => m.AdminDashboardComponent),
          },

          {
            path: 'requests',
            loadComponent: () =>
              import('./features/admin/requests/requests.component')
                .then(m => m.AdminRequestsComponent),
          },

          {
            path: 'assets',
            loadComponent: () =>
              import('./features/admin/assets/assets.component')
                .then(m => m.AdminAssetsComponent),
          },

          {
            path: 'assignments',
            loadComponent: () =>
              import('./features/admin/assignments/assignments.component')
                .then(m => m.AdminAssignmentsComponent),
          },

          {
            path: 'employees',
            loadComponent: () =>
              import('./features/admin/employees/employees.component')
                .then(m => m.AdminEmployeesComponent),
          },

          {
            path: 'repair',
            loadComponent: () =>
              import('./features/admin/repair/repair.component')
                .then(m => m.AdminRepairComponent),
          },

          {
            path: 'reports',
            loadComponent: () =>
              import('./features/admin/reports/reports.component')
                .then(m => m.AdminReportsComponent),
          },

          {
            path: 'settings',
            loadComponent: () =>
              import('./features/admin/settings/settings.component')
                .then(m => m.AdminSettingsComponent),
          },

          {
            path: 'profile',
            loadComponent: () =>
              import('./features/admin/profile/profile.component')
                .then(m => m.AdminProfileComponent),
          },

        ],
      },

    ],
  },

  /* --------------------------------------------------------------------------
   * Wildcard
   * -------------------------------------------------------------------------- */

  {
    path: '**',
    redirectTo: 'login',
  },

];