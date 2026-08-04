import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { AssetResponse } from '../../../core/models/response/asset-response.model';
import { AssetRequest } from '../../../core/models/request/asset-request.model';

@Injectable({ providedIn: 'root' })
export class AdminAssetsService {

  private readonly api = inject(ApiService);

  getAll(): Observable<AssetResponse[]> {
    return this.api.get<AssetResponse[]>(API_ENDPOINTS.ASSETS.ALL);
  }

  getById(id: number): Observable<AssetResponse> {
    return this.api.get<AssetResponse>(API_ENDPOINTS.ASSETS.BY_ID(id));
  }

  create(payload: AssetRequest): Observable<AssetResponse> {
    return this.api.post<AssetResponse>(API_ENDPOINTS.ASSETS.ALL, payload);
  }

  update(id: number, payload: AssetRequest): Observable<AssetResponse> {
    return this.api.put<AssetResponse>(API_ENDPOINTS.ASSETS.BY_ID(id), payload);
  }

  delete(id: number): Observable<void> {
    return this.api.delete<void>(API_ENDPOINTS.ASSETS.BY_ID(id));
  }
}
