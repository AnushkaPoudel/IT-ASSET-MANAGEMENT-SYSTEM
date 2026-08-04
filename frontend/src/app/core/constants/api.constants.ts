import { environment } from '../../../environments/environment';

const API_BASE_URL = environment.apiUrl;

export const API_ENDPOINTS = {

  // ── Authentication ────────────────────────────────────────────────────────
  AUTH: {
    /** POST — public — returns JWT token */
    LOGIN: `${API_BASE_URL}/auth/login`,
  },

  // ── Requests (raised by Employee) ────────────────────────────────────────
  REQUESTS: {
    /** POST — EMPLOYEE — raise a new-asset request */
    NEW_ASSET: `${API_BASE_URL}/requests/new-asset`,

    /** POST — EMPLOYEE — raise a repair request */
    REPAIR: `${API_BASE_URL}/requests/repair`,

    /** POST — EMPLOYEE — raise a replacement request */
    REPLACEMENT: `${API_BASE_URL}/requests/replacement`,

    /** POST — EMPLOYEE — raise a return request */
    RETURN: `${API_BASE_URL}/requests/return`,

    /** GET — authenticated — fetch a single request by id */
    BY_ID: (id: number): string => `${API_BASE_URL}/requests/${id}`,
  },

  // ── History ───────────────────────────────────────────────────────────────
  HISTORY: {
    /** GET — EMPLOYEE — returns employee's own asset assignment history */
    MY_ASSETS: `${API_BASE_URL}/history/my-assets`,

    /** GET — EMPLOYEE — returns every request raised by the employee */
    MY_REQUESTS: `${API_BASE_URL}/history/my-requests`,

    /** GET — ADMIN | MANAGER — full ownership history for a single asset */
    ASSET_BY_ID: (assetId: number): string => `${API_BASE_URL}/history/asset/${assetId}`,

    /** GET — ADMIN — all currently active assignments */
    ACTIVE_ASSIGNMENTS: `${API_BASE_URL}/history/active-assignments`,

    /** GET — ADMIN — assets ordered by warranty expiry date */
    WARRANTY: `${API_BASE_URL}/history/warranty`,

    /** GET — ADMIN — all assets with status DAMAGED */
    DAMAGED_ASSETS: `${API_BASE_URL}/history/damaged-assets`,
  },

  // ── Dashboard ─────────────────────────────────────────────────────────────
  DASHBOARD: {
    /** GET — EMPLOYEE — employee-specific dashboard data */
    EMPLOYEE: `${API_BASE_URL}/dashboard/me`,

    /** GET — ADMIN — admin-specific dashboard statistics */
    ADMIN: `${API_BASE_URL}/dashboard/admin`,
  },

  // ── Manager ───────────────────────────────────────────────────────────────
  MANAGER: {
    DASHBOARD: `${API_BASE_URL}/manager/dashboard`,

    /** GET — MANAGER — employees reporting directly to the manager */
    TEAM: `${API_BASE_URL}/manager/team`,

    /** GET — MANAGER — every request raised by the team, optionally ?status= */
    REQUESTS: `${API_BASE_URL}/manager/requests`,

    PENDING_REQUESTS: `${API_BASE_URL}/manager/pending-requests`,

    APPROVE: (requestId: number): string =>
      `${API_BASE_URL}/manager/requests/${requestId}/approve`,

    REJECT: (requestId: number): string =>
      `${API_BASE_URL}/manager/requests/${requestId}/reject`,
  },

  // ── Admin ─────────────────────────────────────────────────────────────────
  ADMIN: {
    /** GET — ADMIN — all requests awaiting admin action */
    PENDING_REQUESTS: `${API_BASE_URL}/admin/pending-requests`,

    /** GET — ADMIN — every request regardless of status (optionally add ?status=) */
    ALL_REQUESTS: `${API_BASE_URL}/admin/requests`,

    /** POST — ADMIN — assign an available asset to complete a new-asset request */
    ASSIGN_ASSET: `${API_BASE_URL}/admin/assign-asset`,

    /** PUT — ADMIN — assign replacement asset; closes old assignment */
    REPLACEMENT: (requestId: number): string =>
      `${API_BASE_URL}/admin/replacement/${requestId}`,

    /** PUT — ADMIN — approve an employee's return request */
    APPROVE_RETURN: (requestId: number): string =>
      `${API_BASE_URL}/admin/return/${requestId}`,

    /** PUT — ADMIN — complete the return; asset becomes AVAILABLE */
    COMPLETE_RETURN: (requestId: number): string =>
      `${API_BASE_URL}/admin/return/complete/${requestId}`,

    /** PUT — ADMIN — start repair; asset becomes UNDER_REPAIR */
    START_REPAIR: (requestId: number): string =>
      `${API_BASE_URL}/admin/repair/start/${requestId}`,

    /** PUT — ADMIN — complete repair; asset becomes ASSIGNED */
    COMPLETE_REPAIR: (requestId: number): string =>
      `${API_BASE_URL}/admin/repair/complete/${requestId}`,

    RETURN_ASSET: (assignmentId: number): string =>
      `${API_BASE_URL}/admin/return-asset/${assignmentId}`,

    ACTIVE_ASSIGNMENTS:
      `${API_BASE_URL}/admin/active-assignments`,

    /** GET — ADMIN — every assignment, optionally ?status=ACTIVE|RETURNED */
    ASSIGNMENTS:
      `${API_BASE_URL}/admin/assignments`,

    REPORTS: {

      WARRANTY:
        `${API_BASE_URL}/admin/reports/warranty`,

      DAMAGED:
        `${API_BASE_URL}/admin/reports/damaged`

    },
  },

  EMPLOYEES: {

    ALL:
      `${API_BASE_URL}/employees`,

    BY_ID: (id:number): string =>
      `${API_BASE_URL}/employees/${id}`,

    MANAGERS:
      `${API_BASE_URL}/employees/managers`

  },

  ASSETS: {

    ALL:
      `${API_BASE_URL}/assets`,

    BY_ID:(id:number): string =>
      `${API_BASE_URL}/assets/${id}`

  },

} as const;
