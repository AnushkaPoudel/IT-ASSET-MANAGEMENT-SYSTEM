import { ROUTES } from '../constants/route.constants';
import { NavigationItem } from '../../shared/interfaces/navigation-item.interface';

export const EMPLOYEE_NAVIGATION: NavigationItem[] = [

  {
    label: 'Dashboard',
    icon: 'dashboard',
    route: ROUTES.EMPLOYEE.DASHBOARD,
  },

  {
    label: 'My Assets',
    icon: 'inventory_2',
    route: ROUTES.EMPLOYEE.ASSETS,
  },

  {
    label: 'Requests',
    icon: 'assignment',
    route: ROUTES.EMPLOYEE.REQUESTS,
  },

  {
    label: 'History',
    icon: 'history',
    route: ROUTES.EMPLOYEE.HISTORY,
  },

  {
    label: 'Profile',
    icon: 'person',
    route: ROUTES.EMPLOYEE.PROFILE,
  },

];

export const MANAGER_NAVIGATION: NavigationItem[] = [

  {
    label: 'Dashboard',
    icon: 'dashboard',
    route: ROUTES.MANAGER.DASHBOARD,
  },

  {
    label: 'Approvals',
    icon: 'fact_check',
    route: ROUTES.MANAGER.APPROVALS,
  },

  {
    label: 'Team',
    icon: 'groups',
    route: ROUTES.MANAGER.TEAM,
  },

  {
    label: 'History',
    icon: 'history',
    route: ROUTES.MANAGER.HISTORY,
  },

  {
    label: 'Profile',
    icon: 'person',
    route: ROUTES.MANAGER.PROFILE,
  },

];

export const ADMIN_NAVIGATION: NavigationItem[] = [

  {
    label: 'Dashboard',
    icon: 'dashboard',
    route: ROUTES.ADMIN.DASHBOARD,
  },

  {
    label: 'Employees',
    icon: 'groups',
    route: ROUTES.ADMIN.EMPLOYEES,
  },

  {
    label: 'Assets',
    icon: 'inventory_2',
    route: ROUTES.ADMIN.ASSETS,
  },

  {
    label: 'Requests',
    icon: 'assignment',
    route: ROUTES.ADMIN.PENDING_REQUESTS,
  },

  {
    label: 'Assignments',
    icon: 'assignment_ind',
    route: ROUTES.ADMIN.ASSIGNMENTS,
  },

  {
    label: 'Repair',
    icon: 'build',
    route: ROUTES.ADMIN.REPAIR,
  },

  {
    label: 'Reports',
    icon: 'analytics',
    route: ROUTES.ADMIN.REPORTS,
  },

  {
    label: 'Settings',
    icon: 'settings',
    route: ROUTES.ADMIN.SETTINGS,
  },

  {
    label: 'Profile',
    icon: 'person',
    route: ROUTES.ADMIN.PROFILE,
  },

];