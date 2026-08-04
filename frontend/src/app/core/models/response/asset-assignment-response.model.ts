import { AssignmentStatus } from '../../enums/assignment-status.enum';
import { RequestType } from '../../enums/request-type.enum';

export interface AssetAssignmentResponse {
  assignmentId: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  assetId: number;
  assetCode: string;
  assetName: string;
  requestId: number;
  requestType: RequestType;
  assignedDate: string;
  expectedReturnDate: string;
  returnedDate: string | null;
  status: AssignmentStatus;
  assignedBy: string;
  comments: string;
}
