import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { WarrantyReport } from '../../../core/models/response/warranty-report.model';
import { DamagedAsset } from '../../../core/models/response/damaged-asset.model';
import { ActiveAssignment } from '../../../core/models/response/active-assignment.model';

@Injectable({ providedIn: 'root' })
export class AdminReportsService {

  private readonly api = inject(ApiService);

  getWarrantyReport(): Observable<WarrantyReport[]> {
    return this.api.get<WarrantyReport[]>(API_ENDPOINTS.ADMIN.REPORTS.WARRANTY);
  }

  getDamagedAssets(): Observable<DamagedAsset[]> {
    return this.api.get<DamagedAsset[]>(API_ENDPOINTS.ADMIN.REPORTS.DAMAGED);
  }

  getActiveAssignments(): Observable<ActiveAssignment[]> {
    return this.api.get<ActiveAssignment[]>(API_ENDPOINTS.ADMIN.ACTIVE_ASSIGNMENTS);
  }
}
