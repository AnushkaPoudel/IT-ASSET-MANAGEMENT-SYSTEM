import { AssetCategory } from '../../enums/asset-category.enum';
import { AssetStatus } from '../../enums/asset-status.enum';

export interface AssetResponse {
  id: number;
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  brand?: string;
  model?: string;
  serialNumber: string;
  purchaseDate?: string;
  warrantyExpiry?: string;
  status: AssetStatus;
  location?: string;
  assetCondition?: string;
}
