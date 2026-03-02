import { Component, Input, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatDividerModule } from '@angular/material/divider';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { StarRatingComponent } from '../../shared/components/star-rating/star-rating.component';
import { ReviewService, Review } from '../../core/services/review.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-review-list',
  standalone: true,
  imports: [
    CommonModule, FormsModule,
    MatCardModule, MatButtonModule, MatIconModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatDividerModule, MatSnackBarModule,
    StarRatingComponent
  ],
  template: `
    <div class="reviews-section">
      <div class="reviews-header">
        <h2>Reviews</h2>
        <mat-form-field appearance="outline" class="sort-select">
          <mat-label>Sort by</mat-label>
          <mat-select [(ngModel)]="sortBy" (selectionChange)="loadReviews()">
            <mat-option value="date">Most Recent</mat-option>
            <mat-option value="helpful">Most Helpful</mat-option>
            <mat-option value="rating">Highest Rated</mat-option>
          </mat-select>
        </mat-form-field>
      </div>

      <!-- Write Review Form -->
      <mat-card *ngIf="authService.isAuthenticated() && !showReviewForm" class="write-review-prompt">
        <button mat-raised-button color="primary" (click)="showReviewForm = true">
          <mat-icon>rate_review</mat-icon> Write a Review
        </button>
      </mat-card>

      <mat-card *ngIf="showReviewForm" class="review-form-card">
        <mat-card-header>
          <mat-card-title>{{ editingReview ? 'Edit Review' : 'Write a Review' }}</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <div class="rating-input">
            <span>Your Rating:</span>
            <app-star-rating [value]="newReview.rating" [interactive]="true"
                             (ratingChange)="newReview.rating = $event">
            </app-star-rating>
          </div>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Review Title</mat-label>
            <input matInput [(ngModel)]="newReview.title" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Your Review</mat-label>
            <textarea matInput [(ngModel)]="newReview.content" rows="4"></textarea>
          </mat-form-field>
          <div class="form-actions">
            <button mat-raised-button color="primary" (click)="submitReview()"
                    [disabled]="!newReview.rating">
              {{ editingReview ? 'Update' : 'Submit' }}
            </button>
            <button mat-button (click)="cancelReview()">Cancel</button>
          </div>
        </mat-card-content>
      </mat-card>

      <!-- Reviews List -->
      <div *ngFor="let review of reviews" class="review-item">
        <div class="review-header">
          <div class="reviewer-info">
            <mat-icon>account_circle</mat-icon>
            <span class="reviewer-name">{{ review.user.displayName || review.user.username }}</span>
            <app-star-rating [value]="review.rating"></app-star-rating>
          </div>
          <span class="review-date">{{ review.createdAt | date:'mediumDate' }}</span>
        </div>
        <h4 *ngIf="review.title" class="review-title">{{ review.title }}</h4>
        <p *ngIf="review.content" class="review-content">{{ review.content }}</p>
        <div class="review-actions">
          <button mat-button (click)="vote(review, 'UPVOTE')"
                  [color]="review.userVote === 'UPVOTE' ? 'primary' : ''">
            <mat-icon>thumb_up</mat-icon> {{ review.upvoteCount }}
          </button>
          <button mat-button (click)="vote(review, 'DOWNVOTE')"
                  [color]="review.userVote === 'DOWNVOTE' ? 'warn' : ''">
            <mat-icon>thumb_down</mat-icon> {{ review.downvoteCount }}
          </button>
          <button mat-button *ngIf="isOwnReview(review)" (click)="editReview(review)">
            <mat-icon>edit</mat-icon> Edit
          </button>
          <button mat-button *ngIf="isOwnReview(review)" color="warn" (click)="deleteReview(review)">
            <mat-icon>delete</mat-icon>
          </button>
        </div>
        <mat-divider></mat-divider>
      </div>

      <div *ngIf="reviews.length === 0" class="no-reviews">
        <p>No reviews yet. Be the first to review this book!</p>
      </div>

      <button mat-button *ngIf="hasMore" (click)="loadMore()">Load More Reviews</button>
    </div>
  `,
  styles: [`
    .reviews-section { margin-top: 32px; }
    .reviews-header { display: flex; justify-content: space-between; align-items: center; }
    .sort-select { width: 180px; }
    .write-review-prompt { margin-bottom: 16px; padding: 16px; }
    .review-form-card { margin-bottom: 24px; }
    .rating-input { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
    .full-width { width: 100%; }
    .form-actions { display: flex; gap: 8px; }
    .review-item { padding: 16px 0; }
    .review-header { display: flex; justify-content: space-between; align-items: center; }
    .reviewer-info { display: flex; align-items: center; gap: 8px; }
    .reviewer-name { font-weight: 500; }
    .review-date { color: #999; font-size: 13px; }
    .review-title { margin: 8px 0 4px; }
    .review-content { color: #555; line-height: 1.6; }
    .review-actions { display: flex; gap: 4px; margin-top: 8px; }
    .no-reviews { text-align: center; padding: 32px; color: #999; }
  `]
})
export class ReviewListComponent implements OnInit {
  @Input({ required: true }) bookId!: number;

  authService = inject(AuthService);
  private reviewService = inject(ReviewService);
  private snackBar = inject(MatSnackBar);

  reviews: Review[] = [];
  sortBy = 'date';
  currentPage = 0;
  hasMore = false;
  showReviewForm = false;
  editingReview: Review | null = null;
  newReview = { rating: 0, title: '', content: '' };

  ngOnInit(): void {
    this.loadReviews();
  }

  loadReviews(): void {
    this.currentPage = 0;
    this.reviewService.getBookReviews(this.bookId, 0, 10, this.sortBy).subscribe(page => {
      this.reviews = page.content;
      this.hasMore = page.number < page.totalPages - 1;
    });
  }

  loadMore(): void {
    this.currentPage++;
    this.reviewService.getBookReviews(this.bookId, this.currentPage, 10, this.sortBy).subscribe(page => {
      this.reviews.push(...page.content);
      this.hasMore = page.number < page.totalPages - 1;
    });
  }

  submitReview(): void {
    if (this.editingReview) {
      this.reviewService.updateReview(this.editingReview.id, this.newReview).subscribe(updated => {
        const idx = this.reviews.findIndex(r => r.id === updated.id);
        if (idx >= 0) this.reviews[idx] = updated;
        this.cancelReview();
        this.snackBar.open('Review updated!', 'Close', { duration: 3000 });
      });
    } else {
      this.reviewService.createReview(this.bookId, this.newReview).subscribe(review => {
        this.reviews.unshift(review);
        this.cancelReview();
        this.snackBar.open('Review submitted!', 'Close', { duration: 3000 });
      });
    }
  }

  editReview(review: Review): void {
    this.editingReview = review;
    this.newReview = { rating: review.rating, title: review.title || '', content: review.content || '' };
    this.showReviewForm = true;
  }

  cancelReview(): void {
    this.showReviewForm = false;
    this.editingReview = null;
    this.newReview = { rating: 0, title: '', content: '' };
  }

  deleteReview(review: Review): void {
    this.reviewService.deleteReview(review.id).subscribe(() => {
      this.reviews = this.reviews.filter(r => r.id !== review.id);
      this.snackBar.open('Review deleted', 'Close', { duration: 3000 });
    });
  }

  vote(review: Review, voteType: 'UPVOTE' | 'DOWNVOTE'): void {
    if (!this.authService.isAuthenticated()) return;
    this.reviewService.vote(review.id, voteType).subscribe(updated => {
      const idx = this.reviews.findIndex(r => r.id === updated.id);
      if (idx >= 0) this.reviews[idx] = updated;
    });
  }

  isOwnReview(review: Review): boolean {
    return this.authService.user()?.username === review.user.username;
  }
}
