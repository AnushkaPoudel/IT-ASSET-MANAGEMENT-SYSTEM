import { Priority } from '../../enums/priority.enum';
import { RequestType } from '../../enums/request-type.enum';

export interface PendingApproval {
  requestId: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  department: string;
  assetId: number | null;
  assetCode: string | null;
  assetName: string | null;
  requestType: RequestType;
  priority: Priority;
  reason: string;
  requestedAt: string;
}
