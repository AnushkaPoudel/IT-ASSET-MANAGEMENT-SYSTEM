import { AssetCategory } from '../../enums/asset-category.enum';

export interface ActiveAssignment {
  assignmentId: number;
  employeeCode: string;
  employeeName: string;
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  assignedDate: string;
  expectedReturnDate: string;
  assignedBy: string;
}
