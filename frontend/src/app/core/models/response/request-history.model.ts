import { Priority } from '../../enums/priority.enum';
import { RequestStatus } from '../../enums/request-status.enum';
import { RequestType } from '../../enums/request-type.enum';

export interface RequestHistory {
  requestId: number;
  requestType: RequestType;
  assetCode: string | null;
  // RETURN requests carry no priority — nullable on the backend.
  priority: Priority | null;
  status: RequestStatus;
  reason: string;
  createdAt: string;
  updatedAt: string;
}
