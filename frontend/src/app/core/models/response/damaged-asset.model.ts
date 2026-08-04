import { AssetCategory } from '../../enums/asset-category.enum';
import { AssetStatus } from '../../enums/asset-status.enum';

export interface DamagedAsset {
  assetCode: string;
  assetName: string;
  category: AssetCategory;
  brand: string;
  model: string;
  location: string;
  assetCondition: string;
  status: AssetStatus;
}
