export interface AssignAssetRequest {
  requestId: number;
  employeeId: number;
  assetId: number;
  assignedBy: string;
  expectedReturnDate: string;
  comments: string;
}
