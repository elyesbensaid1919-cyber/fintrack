import { Injectable, inject } from '@angular/core';
import { HttpClient }         from '@angular/common/http';
import { Observable }         from 'rxjs';
import { environment }        from '../../../environments/environment';
import { User, UpdateUserRequest } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/users`;

  /** GET /api/v1/users/me — creates the profile on first login */
  getMe(): Observable<User> {
    return this.http.get<User>(`${this.base}/me`);
  }

  /** PUT /api/v1/users/me */
  updateMe(payload: UpdateUserRequest): Observable<User> {
    return this.http.put<User>(`${this.base}/me`, payload);
  }
}
