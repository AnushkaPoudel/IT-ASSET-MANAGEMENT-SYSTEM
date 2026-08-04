import { AssetCategory } from '../../enums/asset-category.enum';
import { AssetStatus } from '../../enums/asset-status.enum';

export interface WarrantyReport {
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  brand: string;
  model: string;
  purchaseDate: string;
  warrantyExpiry: string;
  status: AssetStatus;
}
