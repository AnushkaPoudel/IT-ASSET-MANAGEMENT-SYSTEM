import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { timeout } from 'rxjs/operators';
import { HTTP_TIMEOUT_MS } from '../constants/app.constants';

@Injectable({ providedIn: 'root' })
export class ApiService {

  private readonly http = inject(HttpClient);

  get<T>(url: string, params?: HttpParams): Observable<T> {
    return this.http.get<T>(url, { params }).pipe(timeout(HTTP_TIMEOUT_MS));
  }

  post<T>(url: string, body: unknown): Observable<T> {
    return this.http.post<T>(url, body).pipe(timeout(HTTP_TIMEOUT_MS));
  }

  put<T>(url: string, body: unknown): Observable<T> {
    return this.http.put<T>(url, body).pipe(timeout(HTTP_TIMEOUT_MS));
  }

  delete<T>(url: string): Observable<T> {
    return this.http.delete<T>(url).pipe(timeout(HTTP_TIMEOUT_MS));
  }
}
