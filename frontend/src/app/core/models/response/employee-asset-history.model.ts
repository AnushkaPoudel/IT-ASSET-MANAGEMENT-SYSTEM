import { AssetCategory } from '../../enums/asset-category.enum';

export interface EmployeeAssetHistory {
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  assignedDate: string;
  returnedDate: string | null;
  assignmentStatus: string;
}
