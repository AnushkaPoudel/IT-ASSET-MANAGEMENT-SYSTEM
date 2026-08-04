import { WarrantyReport } from './warranty-report.model';
import { DamagedAsset } from './damaged-asset.model';

export interface AdminDashboard {
  totalEmployees: number;
  totalManagers: number;
  totalAssets: number;
  availableAssets: number;
  assignedAssets: number;
  damagedAssets: number;
  underRepairAssets: number;
  pendingManagerRequests: number;
  pendingAdminRequests: number;
  activeAssignments: number;
  warrantyReport: WarrantyReport[];
  damagedAssetsList: DamagedAsset[];
}
