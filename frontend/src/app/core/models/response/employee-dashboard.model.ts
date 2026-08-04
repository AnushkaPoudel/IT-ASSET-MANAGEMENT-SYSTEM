import { ActiveAssignment } from './active-assignment.model';
import { RequestHistory } from './request-history.model';

export interface EmployeeDashboard {
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  department: string;
  designation: string;
  activeAssetCount: number;
  pendingRequestCount: number;
  completedRequestCount: number;
  activeAssignments: ActiveAssignment[];
  recentRequests: RequestHistory[];
}
