import { AssetCategory } from '../../enums/asset-category.enum';
import { Priority } from '../../enums/priority.enum';
import { RequestStatus } from '../../enums/request-status.enum';
import { RequestType } from '../../enums/request-type.enum';

export interface RequestResponse {
  requestId: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  assetId: number | null;
  assetCode: string | null;
  assetName: string | null;
  requestedCategory: AssetCategory | null;
  requestType: RequestType;
  status: RequestStatus;
  // RETURN requests carry no priority — nullable on the backend.
  priority: Priority | null;
  reason: string;
  managerComments: string | null;
  createdAt: string;
  updatedAt: string;
}
