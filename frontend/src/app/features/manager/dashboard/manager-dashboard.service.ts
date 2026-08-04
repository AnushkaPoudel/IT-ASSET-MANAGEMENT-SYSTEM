import { inject, Injectable } from '@angular/core';
import { HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { ManagerDashboard } from '../../../core/models/response/manager-dashboard.model';
import { PendingApproval } from '../../../core/models/response/pending-approval.model';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';
import { ManagerDecisionRequest } from '../../../core/models/request/manager-decision-request.model';
import { RequestStatus } from '../../../core/enums/request-status.enum';

@Injectable({ providedIn: 'root' })
export class ManagerDashboardService {

  private readonly api = inject(ApiService);

  getDashboard(): Observable<ManagerDashboard> {
    return this.api.get<ManagerDashboard>(API_ENDPOINTS.MANAGER.DASHBOARD);
  }

  getTeam(): Observable<EmployeeResponse[]> {
    return this.api.get<EmployeeResponse[]>(API_ENDPOINTS.MANAGER.TEAM);
  }

  getPendingRequests(): Observable<PendingApproval[]> {
    return this.api.get<PendingApproval[]>(API_ENDPOINTS.MANAGER.PENDING_REQUESTS);
  }

  /** Every request raised by the team, optionally filtered by status. */
  getTeamRequests(status?: RequestStatus): Observable<RequestResponse[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.api.get<RequestResponse[]>(API_ENDPOINTS.MANAGER.REQUESTS, params);
  }

  approve(requestId: number, payload: ManagerDecisionRequest): Observable<RequestResponse> {
    return this.api.put<RequestResponse>(API_ENDPOINTS.MANAGER.APPROVE(requestId), payload);
  }

  reject(requestId: number, payload: ManagerDecisionRequest): Observable<RequestResponse> {
    return this.api.put<RequestResponse>(API_ENDPOINTS.MANAGER.REJECT(requestId), payload);
  }
}
