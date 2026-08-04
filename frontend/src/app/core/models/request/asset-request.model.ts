import { AssetCategory } from '../../enums/asset-category.enum';

export interface AssetRequest {
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  brand?: string;
  model?: string;
  serialNumber: string;
  purchaseDate?: string;
  warrantyExpiry?: string;
  location?: string;
  assetCondition?: string;
}
