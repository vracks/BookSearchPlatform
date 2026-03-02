import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface ActivityEvent {
  id: number;
  user: { id: number; username: string; displayName?: string };
  eventType: string;
  entityType: string;
  entityId: number;
  dataJson: string;
  createdAt: string;
}

export interface ActivityPage {
  content: ActivityEvent[];
  totalElements: number;
  totalPages: number;
}

@Injectable({ providedIn: 'root' })
export class SocialService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  followUser(userId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/users/${userId}/follow`, {});
  }

  unfollowUser(userId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/users/${userId}/follow`);
  }

  followAuthor(authorId: number): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/authors/${authorId}/follow`, {});
  }

  unfollowAuthor(authorId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/authors/${authorId}/follow`);
  }

  getFeed(page = 0, size = 20): Observable<ActivityPage> {
    return this.http.get<ActivityPage>(`${this.apiUrl}/feed`, {
      params: { page: page.toString(), size: size.toString() }
    });
  }

  getAuthorFollowStatus(authorId: number): Observable<{ following: boolean; followerCount: number }> {
    return this.http.get<{ following: boolean; followerCount: number }>(
      `${this.apiUrl}/authors/${authorId}/follow-status`
    );
  }
}
