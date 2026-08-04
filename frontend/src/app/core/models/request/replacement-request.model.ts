import { Priority } from '../../enums/priority.enum';

export interface ReplacementRequest {
  employeeId: number;
  assetId: number;
  priority: Priority;
  reason: string;
}
