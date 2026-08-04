import { environment } from '../../../environments/environment';

// ── Application Identity ───────────────────────────────────────────────────

export const APP_NAME: string = environment.appName;
export const APP_VERSION: string = environment.version;

// ── HTTP ───────────────────────────────────────────────────────────────────

/** Milliseconds before an HTTP request is considered timed out */
export const HTTP_TIMEOUT_MS: number = environment.apiTimeout;

/** Milliseconds to debounce search-input keystrokes before firing a request */
export const SEARCH_DEBOUNCE_MS: number = 300;

// ── Pagination ─────────────────────────────────────────────────────────────

/** Default number of rows shown per table page */
export const DEFAULT_PAGE_SIZE: number = 10;

/** Options rendered in the Material paginator page-size selector */
export const PAGE_SIZE_OPTIONS: readonly number[] = [5, 10, 25, 50] as const;

// ── Date & Time ────────────────────────────────────────────────────────────

/** Human-readable date format used in tables and cards (e.g. 15 Jan 2026) */
export const DISPLAY_DATE_FORMAT: string = 'dd MMM yyyy';

/** Human-readable datetime format used in request timelines */
export const DISPLAY_DATETIME_FORMAT: string = 'dd MMM yyyy, hh:mm a';

/** ISO date format sent to and received from the backend */
export const API_DATE_FORMAT: string = 'yyyy-MM-dd';

// ── Form Validation Lengths ────────────────────────────────────────────────

/** Minimum character length for reason / comment fields */
export const REASON_MIN_LENGTH: number = 10;

/** Maximum character length for reason fields */
export const REASON_MAX_LENGTH: number = 500;

/** Maximum character length for manager / admin comment fields */
export const COMMENTS_MAX_LENGTH: number = 300;

// ── Toast Notifications (ngx-toastr) ──────────────────────────────────────

/** Milliseconds before a toast auto-dismisses */
export const TOAST_DURATION_MS: number = 5000;

/** Toastr position class — top-right as per UI_GUIDELINES.md */
export const TOAST_POSITION_CLASS: string = 'toast-top-right';

// ── Warranty Thresholds ────────────────────────────────────────────────────

/** Days remaining below which a warranty is highlighted red (critical) */
export const WARRANTY_CRITICAL_DAYS: number = 30;

/** Days remaining below which a warranty is highlighted amber (warning) */
export const WARRANTY_WARNING_DAYS: number = 90;


/** Default sort direction for Material tables */
export const DEFAULT_SORT_DIRECTION = 'asc' as const;

/** Standard animation duration across the application */
export const DEFAULT_ANIMATION_DURATION_MS = 250;

/** Default Material dialog width */
export const DEFAULT_DIALOG_WIDTH = '600px';
