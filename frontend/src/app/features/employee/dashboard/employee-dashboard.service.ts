import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { EmployeeDashboard } from '../../../core/models/response/employee-dashboard.model';

@Injectable({ providedIn: 'root' })
export class EmployeeDashboardService {

  private readonly api = inject(ApiService);

  getDashboard(): Observable<EmployeeDashboard> {
    return this.api.get<EmployeeDashboard>(API_ENDPOINTS.DASHBOARD.EMPLOYEE);
  }
}
