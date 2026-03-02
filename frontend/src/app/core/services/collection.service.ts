import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Book } from '../models/book.model';
import { environment } from '../../../environments/environment';

export interface Collection {
  id: number;
  owner: { id: number; username: string; displayName?: string };
  name: string;
  description?: string;
  isPublic: boolean;
  createdAt: string;
  books: Book[];
  bookCount: number;
}

@Injectable({ providedIn: 'root' })
export class CollectionService {
  private apiUrl = `${environment.apiUrl}/collections`;

  constructor(private http: HttpClient) {}

  getMyCollections(): Observable<Collection[]> {
    return this.http.get<Collection[]>(this.apiUrl);
  }

  getCollection(id: number): Observable<Collection> {
    return this.http.get<Collection>(`${this.apiUrl}/${id}`);
  }

  createCollection(data: { name: string; description?: string; isPublic?: boolean }): Observable<Collection> {
    return this.http.post<Collection>(this.apiUrl, data);
  }

  updateCollection(id: number, data: { name: string; description?: string; isPublic?: boolean }): Observable<Collection> {
    return this.http.put<Collection>(`${this.apiUrl}/${id}`, data);
  }

  deleteCollection(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  addBook(collectionId: number, bookId: number): Observable<Collection> {
    return this.http.post<Collection>(`${this.apiUrl}/${collectionId}/books/${bookId}`, {});
  }

  removeBook(collectionId: number, bookId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${collectionId}/books/${bookId}`);
  }
}
