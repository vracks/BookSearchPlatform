import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class UserService {
  private apiUrl = `${environment.apiUrl}/users`;

  constructor(private http: HttpClient) {}

  getProfile(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${id}/profile`);
  }

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/me`);
  }

  updateProfile(data: { displayName?: string; avatarUrl?: string }): Observable<User> {
    return this.http.put<User>(`${this.apiUrl}/profile`, data);
  }
}
