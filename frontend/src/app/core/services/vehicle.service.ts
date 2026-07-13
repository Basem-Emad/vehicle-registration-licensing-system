import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { PageResponse } from '../models/page.model';
import { VehicleRequest, VehicleResponse } from '../models/vehicle.model';

@Injectable({ providedIn: 'root' })
export class VehicleService {
  private readonly API = `${environment.apiUrl}/vehicles`;
  constructor(private http: HttpClient) {}

  registerVehicle(request: VehicleRequest): Observable<ApiResponse<VehicleResponse>> {
    return this.http.post<ApiResponse<VehicleResponse>>(`${this.API}/register`, request);
  }

  getVehicleById(id: number): Observable<ApiResponse<VehicleResponse>> {
    return this.http.get<ApiResponse<VehicleResponse>>(`${this.API}/${id}`);
  }

  getMyVehicles(): Observable<ApiResponse<VehicleResponse[]>> {
    return this.http.get<ApiResponse<VehicleResponse[]>>(`${this.API}/my/vehicles`);
  }

  approveVehicle(id: number): Observable<ApiResponse<VehicleResponse>> {
    return this.http.put<ApiResponse<VehicleResponse>>(`${this.API}/${id}/approve`, {});
  }

  getAllVehicles(page: number = 0, size: number = 100): Observable<ApiResponse<PageResponse<VehicleResponse>>> {
    return this.http.get<ApiResponse<PageResponse<VehicleResponse>>>(
      `${this.API}?page=${page}&size=${size}`
    );
  }
}
