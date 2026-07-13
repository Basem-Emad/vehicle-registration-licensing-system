import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';
import { PageResponse } from '../models/page.model';
import { UserRecord } from '../models/user.model';

@Injectable({
    providedIn: 'root'
})
export class UserService {

    private readonly API = `${environment.apiUrl}/users`;

    constructor(private http: HttpClient) {}

    getAllUsers(page: number = 0, size: number = 100): Observable<ApiResponse<PageResponse<UserRecord>>> {
        return this.http.get<ApiResponse<PageResponse<UserRecord>>>(
            `${this.API}?page=${page}&size=${size}`
        );
    }

    getCurrentUserProfile(): Observable<ApiResponse<UserRecord>> {
        return this.http.get<ApiResponse<UserRecord>>(`${this.API}/me`);
    }
}
