/** Mirror of the backend Role enum — never rename these values */
export const ROLES = {
  EMPLOYEE: 'EMPLOYEE',
  MANAGER:  'MANAGER',
  ADMIN:    'ADMIN',
} as const;

export type Role = typeof ROLES[keyof typeof ROLES];
