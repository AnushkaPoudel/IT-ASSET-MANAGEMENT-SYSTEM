export const ROUTES = {

  // ── Public ──────────────────────────────────────────────────────────────
  LOGIN: '/login',
  HOME: '/',
  UNAUTHORIZED: '/unauthorized',

  // ── Employee ────────────────────────────────────────────────────────────
  EMPLOYEE: {
    DASHBOARD:          '/employee/dashboard',
    ASSETS:             '/employee/assets',
    REQUESTS:           '/employee/requests',
    HISTORY:            '/employee/history',
    PROFILE:            '/employee/profile',

    // Request forms
    REQUEST_NEW_ASSET:  '/employee/requests/new-asset',
    REQUEST_REPAIR:     '/employee/requests/repair',
    REQUEST_REPLACEMENT:'/employee/requests/replacement',
    REQUEST_RETURN:     '/employee/requests/return',
  },

  // ── Manager ──────────────────────────────────────────────────────────────
  MANAGER: {
    DASHBOARD:          '/manager/dashboard',
    APPROVALS:          '/manager/approvals',
    TEAM:               '/manager/team',
    HISTORY:            '/manager/history',
    PROFILE:            '/manager/profile',
  },

  // ── Admin ────────────────────────────────────────────────────────────────
  ADMIN: {
    DASHBOARD:          '/admin/dashboard',
    PENDING_REQUESTS:   '/admin/requests',
    ASSETS:             '/admin/assets',
    ASSIGNMENTS:        '/admin/assignments',
    EMPLOYEES:          '/admin/employees',
    REPAIR:             '/admin/repair',
    REPORTS:            '/admin/reports',
    WARRANTY:           '/admin/reports/warranty',
    DAMAGED:            '/admin/reports/damaged',
    SETTINGS:           '/admin/settings',
    PROFILE:            '/admin/profile',
  },

} as const;
