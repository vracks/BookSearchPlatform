import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Review {
  id: number;
  bookId: number;
  user: { id: number; username: string; displayName?: string; avatarUrl?: string };
  rating: number;
  title?: string;
  content?: string;
  upvoteCount: number;
  downvoteCount: number;
  userVote?: 'UPVOTE' | 'DOWNVOTE';
  createdAt: string;
  updatedAt: string;
}

export interface ReviewPage {
  content: Review[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getBookReviews(bookId: number, page = 0, size = 10, sortBy = 'date'): Observable<ReviewPage> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy);
    return this.http.get<ReviewPage>(`${this.apiUrl}/books/${bookId}/reviews`, { params });
  }

  createReview(bookId: number, data: { rating: number; title?: string; content?: string }): Observable<Review> {
    return this.http.post<Review>(`${this.apiUrl}/books/${bookId}/reviews`, data);
  }

  updateReview(reviewId: number, data: { rating: number; title?: string; content?: string }): Observable<Review> {
    return this.http.put<Review>(`${this.apiUrl}/reviews/${reviewId}`, data);
  }

  deleteReview(reviewId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/reviews/${reviewId}`);
  }

  vote(reviewId: number, voteType: 'UPVOTE' | 'DOWNVOTE'): Observable<Review> {
    return this.http.post<Review>(`${this.apiUrl}/reviews/${reviewId}/vote`, null, {
      params: { voteType }
    });
  }
}
