import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api.constants';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  list(endpoint: string): Observable<any[]> {
    return this.http.get<any[]>(`${API_BASE_URL}/${endpoint}`);
  }
  create(endpoint: string, body: unknown): Observable<any> {
    return this.http.post<any>(`${API_BASE_URL}/${endpoint}`, body);
  }
  update(endpoint: string, key: string, body: unknown): Observable<any> {
    return this.http.put<any>(`${API_BASE_URL}/${endpoint}/${key}`, body);
  }
  remove(endpoint: string, key: string): Observable<unknown> {
    return this.http.delete(`${API_BASE_URL}/${endpoint}/${key}`);
  }
}
