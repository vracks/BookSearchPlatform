import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { BookAuthorsPipe } from '../../shared/components/book-card/book-authors.pipe';
import { StarRatingComponent } from '../../shared/components/star-rating/star-rating.component';
import { ReviewListComponent } from '../reviews/review-list.component';
import { BookService } from '../../core/services/book.service';
import { Book } from '../../core/models/book.model';

@Component({
  selector: 'app-book-detail',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatChipsModule, MatButtonModule,
    MatIconModule, MatDividerModule, LoadingSpinnerComponent, BookAuthorsPipe,
    StarRatingComponent, ReviewListComponent
  ],
  template: `
    <app-loading-spinner *ngIf="loading"></app-loading-spinner>

    <div *ngIf="!loading && book" class="book-detail">
      <div class="book-header">
        <div class="book-cover-large">
          <img *ngIf="book.coverImageUrl" [src]="book.coverImageUrl" [alt]="book.title" />
          <div *ngIf="!book.coverImageUrl" class="no-cover-large">
            <mat-icon>menu_book</mat-icon>
          </div>
        </div>

        <div class="book-info">
          <h1>{{ book.title }}</h1>
          <h3 *ngIf="book.subtitle" class="subtitle">{{ book.subtitle }}</h3>

          <p class="authors" *ngIf="book.authors?.length">
            by {{ book.authors | bookAuthors }}
          </p>

          <div class="rating-info" *ngIf="book.avgRating">
            <div class="stars">
              <mat-icon *ngFor="let star of getStars(book.avgRating)" [class.filled]="star">
                {{ star ? 'star' : 'star_border' }}
              </mat-icon>
            </div>
            <span class="rating-text">{{ book.avgRating | number:'1.1-1' }}</span>
            <span class="rating-count" *ngIf="book.ratingCount">({{ book.ratingCount }} ratings)</span>
          </div>

          <mat-chip-set *ngIf="book.genres?.length" class="genres">
            <mat-chip *ngFor="let genre of book.genres">{{ genre }}</mat-chip>
          </mat-chip-set>

          <div class="meta-info">
            <p *ngIf="book.publisher"><strong>Publisher:</strong> {{ book.publisher }}</p>
            <p *ngIf="book.publishedDate"><strong>Published:</strong> {{ book.publishedDate }}</p>
            <p *ngIf="book.pageCount"><strong>Pages:</strong> {{ book.pageCount }}</p>
            <p *ngIf="book.isbn13"><strong>ISBN-13:</strong> {{ book.isbn13 }}</p>
            <p *ngIf="book.isbn10"><strong>ISBN-10:</strong> {{ book.isbn10 }}</p>
            <p *ngIf="book.language"><strong>Language:</strong> {{ book.language }}</p>
          </div>

          <div class="actions">
            <button mat-raised-button color="primary">
              <mat-icon>bookmark_add</mat-icon> Add to Reading List
            </button>
            <button mat-stroked-button *ngIf="book.googleBooksId">
              <mat-icon>open_in_new</mat-icon> View on Google Books
            </button>
          </div>
        </div>
      </div>

      <mat-divider></mat-divider>

      <div class="book-description" *ngIf="book.description">
        <h2>Description</h2>
        <div [innerHTML]="book.description"></div>
      </div>

      <mat-divider></mat-divider>

      <app-review-list [bookId]="book.id"></app-review-list>
    </div>

    <div *ngIf="!loading && !book" class="not-found">
      <mat-icon>error_outline</mat-icon>
      <h2>Book not found</h2>
    </div>
  `,
  styles: [`
    .book-detail { max-width: 1000px; margin: 0 auto; padding: 32px 24px; }
    .book-header { display: flex; gap: 32px; margin-bottom: 32px; }
    .book-cover-large {
      flex-shrink: 0;
      width: 300px;
      min-height: 400px;
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 4px 20px rgba(0,0,0,0.2);
    }
    .book-cover-large img { width: 100%; height: auto; }
    .no-cover-large {
      width: 100%;
      height: 100%;
      background: #f5f5f5;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .no-cover-large mat-icon { font-size: 96px; width: 96px; height: 96px; color: #ccc; }
    .book-info { flex: 1; }
    .book-info h1 { margin: 0 0 8px; font-size: 28px; }
    .subtitle { color: #666; margin: 0 0 12px; font-weight: 400; }
    .authors { font-size: 18px; color: #444; margin-bottom: 16px; }
    .rating-info { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
    .stars mat-icon { color: #ccc; }
    .stars mat-icon.filled { color: #f59e0b; }
    .rating-text { font-size: 18px; font-weight: 600; }
    .rating-count { color: #666; }
    .genres { margin-bottom: 16px; }
    .meta-info { margin-bottom: 24px; }
    .meta-info p { margin: 4px 0; color: #555; }
    .actions { display: flex; gap: 12px; flex-wrap: wrap; }
    .book-description { margin-top: 32px; }
    .book-description h2 { margin-bottom: 16px; }
    .not-found { text-align: center; padding: 64px; color: #999; }
    .not-found mat-icon { font-size: 64px; width: 64px; height: 64px; }
    @media (max-width: 768px) {
      .book-header { flex-direction: column; align-items: center; }
      .book-cover-large { width: 200px; min-height: 280px; }
    }
  `]
})
export class BookDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private bookService = inject(BookService);

  book: Book | null = null;
  loading = true;

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const id = params['id'];
      this.loadBook(Number(id));
    });
  }

  loadBook(id: number): void {
    this.loading = true;
    this.bookService.getBook(id).subscribe({
      next: book => {
        this.book = book;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  getStars(rating: number | undefined): boolean[] {
    if (!rating) return [];
    return [1, 2, 3, 4, 5].map(i => i <= Math.round(rating));
  }
}
