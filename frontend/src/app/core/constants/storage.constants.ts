import { environment } from '../../../environments/environment';

// ── Token Storage ──────────────────────────────────────────────────────────

/** localStorage key for the JWT access token */
export const JWT_TOKEN_KEY: string = environment.jwtStorageKey;

/** localStorage key for the refresh token (reserved for future use) */
export const REFRESH_TOKEN_KEY: string = environment.refreshTokenKey;

// ── User Session ───────────────────────────────────────────────────────────

/** localStorage key for the authenticated user's role */
export const USER_ROLE_KEY: string = 'user_role';

/** localStorage key for the authenticated employee's id */
export const USER_ID_KEY: string = 'user_id';

/** localStorage key for the authenticated employee code */
export const EMPLOYEE_CODE_KEY: string = 'employee_code';

/** localStorage key for the authenticated user's display name */
export const USER_NAME_KEY: string = 'user_name';

/** localStorage key for the authenticated user's email */
export const USER_EMAIL_KEY: string = 'user_email';