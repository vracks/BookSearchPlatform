import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Book, BookSearchRequest, BookSearchResponse, AutocompleteResponse } from '../models/book.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class BookService {
  private apiUrl = `${environment.apiUrl}/books`;

  constructor(private http: HttpClient) {}

  searchBooks(request: BookSearchRequest): Observable<BookSearchResponse> {
    let params = new HttpParams();
    if (request.query) params = params.set('query', request.query);
    if (request.genres?.length) params = params.set('genres', request.genres.join(','));
    if (request.yearFrom) params = params.set('yearFrom', request.yearFrom.toString());
    if (request.yearTo) params = params.set('yearTo', request.yearTo.toString());
    if (request.language) params = params.set('language', request.language);
    if (request.minRating) params = params.set('minRating', request.minRating.toString());
    if (request.maxRating) params = params.set('maxRating', request.maxRating.toString());
    if (request.page !== undefined) params = params.set('page', request.page.toString());
    if (request.size) params = params.set('size', request.size.toString());
    if (request.sortBy) params = params.set('sortBy', request.sortBy);
    if (request.sortDirection) params = params.set('sortDirection', request.sortDirection);
    return this.http.get<BookSearchResponse>(`${this.apiUrl}/search`, { params });
  }

  getBook(id: number): Observable<Book> {
    return this.http.get<Book>(`${this.apiUrl}/${id}`);
  }

  getBookByGoogleId(googleBooksId: string): Observable<Book> {
    return this.http.get<Book>(`${this.apiUrl}/google/${googleBooksId}`);
  }

  autocomplete(prefix: string): Observable<AutocompleteResponse> {
    return this.http.get<AutocompleteResponse>(`${this.apiUrl}/autocomplete`, {
      params: { prefix }
    });
  }
}
