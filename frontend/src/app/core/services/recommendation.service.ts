import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Book } from '../models/book.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RecommendationService {
  private apiUrl = `${environment.apiUrl}/books`;

  constructor(private http: HttpClient) {}

  getRecommendations(bookId: number, limit = 10): Observable<Book[]> {
    return this.http.get<Book[]>(`${this.apiUrl}/${bookId}/recommendations`, {
      params: { limit: limit.toString() }
    });
  }

  getTrending(limit = 20): Observable<Book[]> {
    return this.http.get<Book[]>(`${this.apiUrl}/trending`, {
      params: { limit: limit.toString() }
    });
  }
}
