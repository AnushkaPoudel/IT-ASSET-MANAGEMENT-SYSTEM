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
    SETTINGS:           '/admin/settings',
    PROFILE:            '/admin/profile',
  },

} as const;
