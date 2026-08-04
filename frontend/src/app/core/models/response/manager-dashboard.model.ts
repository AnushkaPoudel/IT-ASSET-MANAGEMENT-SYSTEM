import { PendingApproval } from './pending-approval.model';

export interface ManagerDashboard {
  managerId: number;
  managerName: string;
  totalTeamMembers: number;
  pendingApprovalCount: number;
  approvedToday: number;
  rejectedToday: number;
  pendingRequests: PendingApproval[];
}
