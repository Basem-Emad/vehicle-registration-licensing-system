import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { IssueLicenseRequest, LicenseResponse, RenewLicenseRequest } from '../models/license.model';

@Injectable({ providedIn: 'root' })
export class LicenseService {
  private readonly API = `${environment.apiUrl}/licenses`;
  constructor(private http: HttpClient) {}

  issueLicense(request: IssueLicenseRequest): Observable<ApiResponse<LicenseResponse>> {
    return this.http.post<ApiResponse<LicenseResponse>>(`${this.API}/issue`, request);
  }

  renewLicense(request: RenewLicenseRequest): Observable<ApiResponse<LicenseResponse>> {
    return this.http.post<ApiResponse<LicenseResponse>>(`${this.API}/renew`, request);
  }

  getLicenseById(id: number): Observable<ApiResponse<LicenseResponse>> {
    return this.http.get<ApiResponse<LicenseResponse>>(`${this.API}/${id}`);
  }

  getExpiredLicenses(): Observable<ApiResponse<LicenseResponse[]>> {
    return this.http.get<ApiResponse<LicenseResponse[]>>(`${this.API}/expired`);
  }

  payLicenseFee(id: number, paymentMethod: string, transactionId: string): Observable<ApiResponse<LicenseResponse>> {
    const params = new HttpParams()
      .set('paymentMethod', paymentMethod)
      .set('transactionId', transactionId);
    return this.http.post<ApiResponse<LicenseResponse>>(`${this.API}/${id}/pay`, null, { params });
  }
}
