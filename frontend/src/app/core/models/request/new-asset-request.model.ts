import { AssetCategory } from '../../enums/asset-category.enum';
import { Priority } from '../../enums/priority.enum';

export interface NewAssetRequest {
  employeeId: number;
  requestedCategory: AssetCategory;
  priority: Priority;
  reason: string;
}
