import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { CompleteInspectionRequest, InspectionResponse, ScheduleInspectionRequest } from '../models/inspection.model';

@Injectable({ providedIn: 'root' })
export class InspectionService {
  private readonly API = `${environment.apiUrl}/inspections`;
  constructor(private http: HttpClient) {}

  scheduleInspection(request: ScheduleInspectionRequest): Observable<ApiResponse<InspectionResponse>> {
    return this.http.post<ApiResponse<InspectionResponse>>(`${this.API}/schedule`, request);
  }

  getInspectionById(id: number): Observable<ApiResponse<InspectionResponse>> {
    return this.http.get<ApiResponse<InspectionResponse>>(`${this.API}/${id}`);
  }

  getVehicleInspections(vehicleId: number): Observable<ApiResponse<InspectionResponse[]>> {
    return this.http.get<ApiResponse<InspectionResponse[]>>(`${this.API}/vehicle/${vehicleId}`);
  }

  completeInspection(id: number, request: CompleteInspectionRequest): Observable<ApiResponse<InspectionResponse>> {
    return this.http.put<ApiResponse<InspectionResponse>>(`${this.API}/${id}/complete`, request);
  }
}
