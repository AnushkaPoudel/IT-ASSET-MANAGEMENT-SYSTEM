import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { API_ENDPOINTS } from '../../../core/constants/api.constants';
import { EmployeeResponse } from '../../../core/models/response/employee-response.model';
import { EmployeeRequest } from '../../../core/models/request/employee-request.model';

@Injectable({ providedIn: 'root' })
export class AdminEmployeesService {

  private readonly api = inject(ApiService);

  getAll(): Observable<EmployeeResponse[]> {
    return this.api.get<EmployeeResponse[]>(API_ENDPOINTS.EMPLOYEES.ALL);
  }

  getById(id: number): Observable<EmployeeResponse> {
    return this.api.get<EmployeeResponse>(API_ENDPOINTS.EMPLOYEES.BY_ID(id));
  }

  getManagers(): Observable<EmployeeResponse[]> {
    return this.api.get<EmployeeResponse[]>(API_ENDPOINTS.EMPLOYEES.MANAGERS);
  }

  create(payload: EmployeeRequest): Observable<EmployeeResponse> {
    return this.api.post<EmployeeResponse>(API_ENDPOINTS.EMPLOYEES.ALL, payload);
  }

  update(id: number, payload: EmployeeRequest): Observable<EmployeeResponse> {
    return this.api.put<EmployeeResponse>(API_ENDPOINTS.EMPLOYEES.BY_ID(id), payload);
  }
}
