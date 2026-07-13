import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { FineResponse, IssueFineRequest } from '../models/fine.model';

@Injectable({ providedIn: 'root' })
export class FineService {
  private readonly API = `${environment.apiUrl}/fines`;
  constructor(private http: HttpClient) {}

  issueFine(request: IssueFineRequest): Observable<ApiResponse<FineResponse>> {
    return this.http.post<ApiResponse<FineResponse>>(`${this.API}/issue`, request);
  }

  getFineById(id: number): Observable<ApiResponse<FineResponse>> {
    return this.http.get<ApiResponse<FineResponse>>(`${this.API}/${id}`);
  }

  getUserFines(userId: number): Observable<ApiResponse<FineResponse[]>> {
    return this.http.get<ApiResponse<FineResponse[]>>(`${this.API}/user/${userId}`);
  }

  getUserUnpaidFines(userId: number): Observable<ApiResponse<FineResponse[]>> {
    return this.http.get<ApiResponse<FineResponse[]>>(`${this.API}/user/${userId}/unpaid`);
  }

  getMyFines(): Observable<ApiResponse<FineResponse[]>> {
    return this.http.get<ApiResponse<FineResponse[]>>(`${this.API}/my`);
  }

  getMyUnpaidFines(): Observable<ApiResponse<FineResponse[]>> {
    return this.http.get<ApiResponse<FineResponse[]>>(`${this.API}/my/unpaid`);
  }

  payFine(id: number, paymentMethod: string, transactionId: string): Observable<ApiResponse<FineResponse>> {
    const params = new HttpParams()
      .set('paymentMethod', paymentMethod)
      .set('transactionId', transactionId);
    return this.http.post<ApiResponse<FineResponse>>(`${this.API}/${id}/pay`, null, { params });
  }
}
