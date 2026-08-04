import { AssignmentStatus } from '../../enums/assignment-status.enum';

export interface AssetAllocationHistory {
  employeeCode: string;
  employeeName: string;
  department: string;
  assignedDate: string;
  returnedDate: string | null;
  assignmentStatus: AssignmentStatus;
}
