import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { AdminDashboard } from '../../../core/models/response/admin-dashboard.model';
import { RequestResponse } from '../../../core/models/response/request-response.model';

@Injectable({ providedIn: 'root' })
export class AdminDashboardService {

  private readonly api = inject(ApiService);

  getDashboard(): Observable<AdminDashboard> {
    return this.api.get<AdminDashboard>(API_ENDPOINTS.DASHBOARD.ADMIN);
  }

  /** Requests awaiting admin action — used to populate the dashboard's Recent Requests panel */
  getPendingRequests(): Observable<RequestResponse[]> {
    return this.api.get<RequestResponse[]>(API_ENDPOINTS.ADMIN.PENDING_REQUESTS);
  }
}
