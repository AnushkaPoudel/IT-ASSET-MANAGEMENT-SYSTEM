import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { EmployeeAssetHistory } from '../../../core/models/response/employee-asset-history.model';
import { RequestHistory } from '../../../core/models/response/request-history.model';

@Injectable({ providedIn: 'root' })
export class EmployeeHistoryService {

  private readonly api = inject(ApiService);

  /** Every asset ever assigned to the current employee, active and returned. */
  getMyAssets(): Observable<EmployeeAssetHistory[]> {
    return this.api.get<EmployeeAssetHistory[]>(API_ENDPOINTS.HISTORY.MY_ASSETS);
  }

  /** Every request ever raised by the current employee. */
  getMyRequests(): Observable<RequestHistory[]> {
    return this.api.get<RequestHistory[]>(API_ENDPOINTS.HISTORY.MY_REQUESTS);
  }
}
