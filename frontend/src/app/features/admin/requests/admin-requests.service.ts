import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { AssignAssetRequest } from '../../../core/models/request/assign-asset-request.model';
import { AssignReplacementRequest } from '../../../core/models/request/assign-replacement-request.model';

@Injectable({ providedIn: 'root' })
export class AdminRequestsService {

  private readonly api = inject(ApiService);

  /** Every request regardless of status, so the Status filter has real data to show. */
  getAllRequests(): Observable<RequestResponse[]> {
    return this.api.get<RequestResponse[]>(API_ENDPOINTS.ADMIN.ALL_REQUESTS);
  }

  assignAsset(payload: AssignAssetRequest): Observable<AssetAssignmentResponse> {
    return this.api.post<AssetAssignmentResponse>(API_ENDPOINTS.ADMIN.ASSIGN_ASSET, payload);
  }

  replaceAsset(requestId: number, payload: AssignReplacementRequest): Observable<AssetAssignmentResponse> {
    return this.api.put<AssetAssignmentResponse>(API_ENDPOINTS.ADMIN.REPLACEMENT(requestId), payload);
  }

  approveReturn(requestId: number): Observable<RequestResponse> {
    return this.api.put<RequestResponse>(API_ENDPOINTS.ADMIN.APPROVE_RETURN(requestId), {});
  }

  completeReturn(requestId: number): Observable<AssetAssignmentResponse> {
    return this.api.put<AssetAssignmentResponse>(API_ENDPOINTS.ADMIN.COMPLETE_RETURN(requestId), {});
  }

  startRepair(requestId: number): Observable<AssetResponse> {
    return this.api.put<AssetResponse>(API_ENDPOINTS.ADMIN.START_REPAIR(requestId), {});
  }

  completeRepair(requestId: number): Observable<AssetResponse> {
    return this.api.put<AssetResponse>(API_ENDPOINTS.ADMIN.COMPLETE_REPAIR(requestId), {});
  }
}
