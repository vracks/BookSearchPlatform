import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface ReadingList {
  id: number;
  name: string;
  description?: string;
  isPublic: boolean;
  createdAt: string;
  items: ReadingListItem[];
}

export interface ReadingListItem {
  id: number;
  book: { id: number; title: string; coverImageUrl?: string; avgRating?: number };
  status: 'WANT_TO_READ' | 'READING' | 'FINISHED';
  position: number;
  addedAt: string;
}

@Injectable({ providedIn: 'root' })
export class ReadingListService {
  private apiUrl = `${environment.apiUrl}/reading-lists`;

  constructor(private http: HttpClient) {}

  getMyLists(): Observable<ReadingList[]> {
    return this.http.get<ReadingList[]>(this.apiUrl);
  }

  getList(id: number): Observable<ReadingList> {
    return this.http.get<ReadingList>(`${this.apiUrl}/${id}`);
  }

  createList(name: string, description?: string, isPublic = true): Observable<ReadingList> {
    return this.http.post<ReadingList>(this.apiUrl, { name, description, isPublic });
  }

  updateList(id: number, data: { name: string; description?: string; isPublic?: boolean }): Observable<ReadingList> {
    return this.http.put<ReadingList>(`${this.apiUrl}/${id}`, data);
  }

  deleteList(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  addBook(listId: number, bookId: number, status = 'WANT_TO_READ'): Observable<ReadingListItem> {
    return this.http.post<ReadingListItem>(`${this.apiUrl}/${listId}/books`, { bookId, status });
  }

  removeBook(listId: number, bookId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${listId}/books/${bookId}`);
  }

  updateItemStatus(itemId: number, status: string): Observable<ReadingListItem> {
    return this.http.put<ReadingListItem>(`${this.apiUrl}/items/${itemId}/status`, null, {
      params: { status }
    });
  }
}
