import { inject, Injectable } from '@angular/core';
import { HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { AssetAssignmentResponse } from '../../../core/models/response/asset-assignment-response.model';
import { AssignmentStatus } from '../../../core/enums/assignment-status.enum';

@Injectable({ providedIn: 'root' })
export class AdminAssignmentsService {

  private readonly api = inject(ApiService);

  /** All assignments, optionally filtered by status. Omit for every assignment. */
  getAssignments(status?: AssignmentStatus): Observable<AssetAssignmentResponse[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.api.get<AssetAssignmentResponse[]>(API_ENDPOINTS.ADMIN.ASSIGNMENTS, params);
  }
}
