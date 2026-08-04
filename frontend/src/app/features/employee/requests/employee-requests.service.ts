import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { NewAssetRequest } from '../../../core/models/request/new-asset-request.model';
import { RepairRequest } from '../../../core/models/request/repair-request.model';
import { ReplacementRequest } from '../../../core/models/request/replacement-request.model';
import { ReturnRequest } from '../../../core/models/request/return-request.model';

@Injectable({ providedIn: 'root' })
export class EmployeeRequestsService {

  private readonly api = inject(ApiService);

  raiseNewAsset(payload: NewAssetRequest): Observable<RequestResponse> {
    return this.api.post<RequestResponse>(API_ENDPOINTS.REQUESTS.NEW_ASSET, payload);
  }

  raiseRepair(payload: RepairRequest): Observable<RequestResponse> {
    return this.api.post<RequestResponse>(API_ENDPOINTS.REQUESTS.REPAIR, payload);
  }

  raiseReplacement(payload: ReplacementRequest): Observable<RequestResponse> {
    return this.api.post<RequestResponse>(API_ENDPOINTS.REQUESTS.REPLACEMENT, payload);
  }

  raiseReturn(payload: ReturnRequest): Observable<RequestResponse> {
    return this.api.post<RequestResponse>(API_ENDPOINTS.REQUESTS.RETURN, payload);
  }
}
