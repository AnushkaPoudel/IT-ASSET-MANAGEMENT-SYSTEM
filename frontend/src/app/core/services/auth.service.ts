import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { StorageService } from './storage.service';
import { API_ENDPOINTS } from '../constants/api.constants';
import { ROUTES } from '../constants/route.constants';
import {
  JWT_TOKEN_KEY,
  USER_ID_KEY,
  USER_ROLE_KEY,
  USER_NAME_KEY,
  USER_EMAIL_KEY,
  EMPLOYEE_CODE_KEY,
} from '../constants/storage.constants';
import { LoginRequest } from '../models/auth/login-request.model';
import { LoginResponse } from '../models/auth/login-response.model';
import { Role } from '../enums/role.enum';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly api = inject(ApiService);
  private readonly storage = inject(StorageService);
  private readonly router = inject(Router);

  private readonly _currentUser$ = new BehaviorSubject<LoginResponse | null>(
    this.restoreUserFromStorage()
  );

  readonly currentUser$: Observable<LoginResponse | null> =
    this._currentUser$.asObservable();

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.api.post<LoginResponse>(API_ENDPOINTS.AUTH.LOGIN, request).pipe(
      tap((response) => this.persistSession(response))
    );
  }

  logout(): void {
    this.storage.removeItem(JWT_TOKEN_KEY);
    this.storage.removeItem(USER_ID_KEY);
    this.storage.removeItem(USER_ROLE_KEY);
    this.storage.removeItem(USER_NAME_KEY);
    this.storage.removeItem(USER_EMAIL_KEY);
    this.storage.removeItem(EMPLOYEE_CODE_KEY);
    this._currentUser$.next(null);
    this.router.navigate([ROUTES.LOGIN]);
  }

  isLoggedIn(): boolean {
    return !!this.storage.getItem(JWT_TOKEN_KEY);
  }

  getToken(): string | null {
    return this.storage.getItem(JWT_TOKEN_KEY);
  }

  getRole(): Role | null {
    const role = this.storage.getItem(USER_ROLE_KEY);

    return role ? (role as Role) : null;
  }

  getEmployeeId(): number | null {
    const id = this.storage.getItem(USER_ID_KEY);
    return id ? Number(id) : null;
  }

  getCurrentUser(): LoginResponse | null {
    return this._currentUser$.getValue();
  }

  private persistSession(response: LoginResponse): void {
    this.storage.setItem(JWT_TOKEN_KEY, response.token);
    this.storage.setItem(USER_ID_KEY, String(response.employeeId));
    this.storage.setItem(USER_ROLE_KEY, response.role);
    this.storage.setItem(USER_NAME_KEY, response.employeeName);
    this.storage.setItem(USER_EMAIL_KEY, response.email);
    this.storage.setItem(EMPLOYEE_CODE_KEY, response.employeeCode);
    this._currentUser$.next(response);
  }

  // Reconstructs user state on page refresh if a token is present in storage
  private restoreUserFromStorage(): LoginResponse | null {
    const token = this.storage.getItem(JWT_TOKEN_KEY);
    if (!token) return null;

    const employeeId = this.storage.getItem(USER_ID_KEY);
    const role = this.storage.getItem(USER_ROLE_KEY) as Role;
    const employeeName = this.storage.getItem(USER_NAME_KEY);
    const email = this.storage.getItem(USER_EMAIL_KEY);
    const employeeCode = this.storage.getItem(EMPLOYEE_CODE_KEY);

    if (!employeeId || !role || !employeeName || !email || !employeeCode) {
      return null;
    }

    return { token, employeeId: Number(employeeId), employeeCode, employeeName, email, role };
  }
}
