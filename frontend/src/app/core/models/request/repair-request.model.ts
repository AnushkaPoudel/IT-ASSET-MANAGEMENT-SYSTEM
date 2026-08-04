import { Priority } from '../../enums/priority.enum';

export interface RepairRequest {
  employeeId: number;
  assetId: number;
  reason: string;
  priority: Priority;
}
