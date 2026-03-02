import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSliderModule } from '@angular/material/slider';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatChipsModule } from '@angular/material/chips';
import { BookCardComponent } from '../../shared/components/book-card/book-card.component';
import { BookAuthorsPipe } from '../../shared/components/book-card/book-authors.pipe';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { BookService } from '../../core/services/book.service';
import { Book, BookSearchRequest, BookSearchResponse } from '../../core/models/book.model';

@Component({
  selector: 'app-search',
  standalone: true,
  imports: [
    CommonModule, FormsModule,
    MatSidenavModule, MatCheckboxModule, MatSliderModule, MatSelectModule,
    MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule,
    MatPaginatorModule, MatChipsModule,
    BookCardComponent, BookAuthorsPipe, LoadingSpinnerComponent
  ],
  template: `
    <div class="search-page">
      <mat-drawer-container>
        <mat-drawer mode="side" opened class="filter-sidebar">
          <h3>Filters</h3>

          <div class="filter-section">
            <h4>Genre</h4>
            <mat-checkbox *ngFor="let genre of availableGenres"
                          [checked]="selectedGenres.includes(genre)"
                          (change)="toggleGenre(genre)">
              {{ genre }}
            </mat-checkbox>
          </div>

          <div class="filter-section">
            <h4>Year Range</h4>
            <div class="year-range">
              <mat-form-field appearance="outline">
                <mat-label>From</mat-label>
                <input matInput type="number" [(ngModel)]="yearFrom" placeholder="1900" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>To</mat-label>
                <input matInput type="number" [(ngModel)]="yearTo" placeholder="2026" />
              </mat-form-field>
            </div>
          </div>

          <div class="filter-section">
            <h4>Minimum Rating</h4>
            <mat-slider min="0" max="5" step="0.5" discrete>
              <input matSliderThumb [(ngModel)]="minRating" />
            </mat-slider>
            <span>{{ minRating }}+</span>
          </div>

          <div class="filter-section">
            <h4>Language</h4>
            <mat-select [(ngModel)]="selectedLanguage" placeholder="Any">
              <mat-option value="">Any</mat-option>
              <mat-option value="en">English</mat-option>
              <mat-option value="es">Spanish</mat-option>
              <mat-option value="fr">French</mat-option>
              <mat-option value="de">German</mat-option>
              <mat-option value="zh">Chinese</mat-option>
              <mat-option value="ja">Japanese</mat-option>
            </mat-select>
          </div>

          <button mat-raised-button color="primary" (click)="applyFilters()">
            Apply Filters
          </button>
          <button mat-button (click)="clearFilters()">Clear</button>
        </mat-drawer>

        <mat-drawer-content class="search-content">
          <div class="search-header">
            <h2 *ngIf="query">Search results for "{{ query }}"</h2>
            <h2 *ngIf="!query">Browse Books</h2>
            <p class="result-count" *ngIf="searchResponse">
              {{ searchResponse.totalHits }} results found
            </p>
          </div>

          <div *ngIf="searchResponse?.suggestion" class="did-you-mean">
            Did you mean:
            <a (click)="searchFor(searchResponse!.suggestion!)">{{ searchResponse!.suggestion }}</a>?
          </div>

          <div *ngIf="selectedGenres.length" class="active-filters">
            <mat-chip-set>
              <mat-chip *ngFor="let genre of selectedGenres"
                        (removed)="toggleGenre(genre)">
                {{ genre }}
                <mat-icon matChipRemove>cancel</mat-icon>
              </mat-chip>
            </mat-chip-set>
          </div>

          <app-loading-spinner *ngIf="loading"></app-loading-spinner>

          <div *ngIf="!loading" class="results-grid">
            <app-book-card *ngFor="let book of books" [book]="book"></app-book-card>
          </div>

          <div *ngIf="!loading && books.length === 0" class="no-results">
            <mat-icon>search_off</mat-icon>
            <h3>No books found</h3>
            <p>Try adjusting your search or filters</p>
          </div>

          <mat-paginator *ngIf="searchResponse && searchResponse.totalHits > 0"
                         [length]="searchResponse.totalHits"
                         [pageSize]="pageSize"
                         [pageIndex]="currentPage"
                         [pageSizeOptions]="[10, 20, 50]"
                         (page)="onPageChange($event)">
          </mat-paginator>
        </mat-drawer-content>
      </mat-drawer-container>
    </div>
  `,
  styles: [`
    .search-page { height: calc(100vh - 64px); }
    mat-drawer-container { height: 100%; }
    .filter-sidebar {
      width: 280px;
      padding: 20px;
      border-right: 1px solid #e0e0e0;
    }
    .filter-sidebar h3 { margin-bottom: 16px; font-weight: 600; }
    .filter-sidebar h4 { margin: 16px 0 8px; font-size: 14px; color: #555; }
    .filter-section { margin-bottom: 16px; }
    .filter-section mat-checkbox { display: block; margin: 4px 0; }
    .year-range { display: flex; gap: 8px; }
    .year-range mat-form-field { width: 50%; }
    .search-content { padding: 24px; }
    .search-header { margin-bottom: 24px; }
    .search-header h2 { margin: 0; }
    .result-count { color: #666; margin-top: 4px; }
    .did-you-mean {
      background: #fff3cd;
      padding: 12px 16px;
      border-radius: 8px;
      margin-bottom: 16px;
    }
    .did-you-mean a { color: #1976d2; cursor: pointer; font-weight: 500; }
    .active-filters { margin-bottom: 16px; }
    .results-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
    }
    .no-results {
      text-align: center;
      padding: 64px 24px;
      color: #999;
    }
    .no-results mat-icon { font-size: 64px; width: 64px; height: 64px; }
  `]
})
export class SearchComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private bookService = inject(BookService);

  query = '';
  books: Book[] = [];
  searchResponse: BookSearchResponse | null = null;
  loading = false;
  currentPage = 0;
  pageSize = 20;

  selectedGenres: string[] = [];
  yearFrom: number | null = null;
  yearTo: number | null = null;
  minRating = 0;
  selectedLanguage = '';

  availableGenres = [
    'Fiction', 'Non-Fiction', 'Science Fiction', 'Fantasy', 'Mystery',
    'Thriller', 'Romance', 'Horror', 'Biography', 'History',
    'Science', 'Technology', 'Self-Help', 'Business', 'Poetry'
  ];

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.query = params['q'] || '';
      this.currentPage = parseInt(params['page'] || '0', 10);
      this.search();
    });
  }

  search(): void {
    this.loading = true;
    const request: BookSearchRequest = {
      query: this.query || undefined,
      genres: this.selectedGenres.length ? this.selectedGenres : undefined,
      yearFrom: this.yearFrom || undefined,
      yearTo: this.yearTo || undefined,
      language: this.selectedLanguage || undefined,
      minRating: this.minRating > 0 ? this.minRating : undefined,
      page: this.currentPage,
      size: this.pageSize
    };

    this.bookService.searchBooks(request).subscribe({
      next: response => {
        this.searchResponse = response;
        this.books = response.books;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.books = [];
      }
    });
  }

  toggleGenre(genre: string): void {
    const idx = this.selectedGenres.indexOf(genre);
    if (idx >= 0) {
      this.selectedGenres.splice(idx, 1);
    } else {
      this.selectedGenres.push(genre);
    }
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.search();
  }

  clearFilters(): void {
    this.selectedGenres = [];
    this.yearFrom = null;
    this.yearTo = null;
    this.minRating = 0;
    this.selectedLanguage = '';
    this.search();
  }

  searchFor(term: string): void {
    this.router.navigate(['/search'], { queryParams: { q: term } });
  }

  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.search();
  }
}
