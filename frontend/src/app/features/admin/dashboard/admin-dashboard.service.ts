import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { AdminDashboard } from '../../../core/models/response/admin-dashboard.model';

@Injectable({ providedIn: 'root' })
export class AdminDashboardService {

  private readonly api = inject(ApiService);

  getDashboard(): Observable<AdminDashboard> {
    return this.api.get<AdminDashboard>(API_ENDPOINTS.DASHBOARD.ADMIN);
  }
}
