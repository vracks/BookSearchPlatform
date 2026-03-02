import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { BookCardComponent } from '../../shared/components/book-card/book-card.component';
import { AuthService } from '../../core/services/auth.service';
import { SocialService } from '../../core/services/social.service';
import { Author, Book } from '../../core/models/book.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-author-detail',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatButtonModule, MatIconModule,
    MatChipsModule, MatSnackBarModule, LoadingSpinnerComponent, BookCardComponent
  ],
  template: `
    <app-loading-spinner *ngIf="loading"></app-loading-spinner>

    <div *ngIf="!loading && author" class="author-page">
      <mat-card class="author-header-card">
        <div class="author-info">
          <div class="author-photo">
            <img *ngIf="author.photoUrl" [src]="author.photoUrl" [alt]="author.name" />
            <mat-icon *ngIf="!author.photoUrl">person</mat-icon>
          </div>
          <div class="author-details">
            <h1>{{ author.name }}</h1>
            <p *ngIf="author.bio" class="bio">{{ author.bio }}</p>
            <div class="author-meta">
              <mat-chip>{{ followerCount }} followers</mat-chip>
              <button mat-raised-button
                      [color]="isFollowing ? '' : 'primary'"
                      (click)="toggleFollow()"
                      *ngIf="authService.isAuthenticated()">
                <mat-icon>{{ isFollowing ? 'person_remove' : 'person_add' }}</mat-icon>
                {{ isFollowing ? 'Unfollow' : 'Follow' }}
              </button>
            </div>
          </div>
        </div>
      </mat-card>

      <h2 class="section-title">Books by {{ author.name }}</h2>
      <div class="books-grid" *ngIf="books.length">
        <app-book-card *ngFor="let book of books" [book]="book"></app-book-card>
      </div>
      <p *ngIf="!books.length" class="no-books">No books found for this author.</p>
    </div>
  `,
  styles: [`
    .author-page { max-width: 1000px; margin: 32px auto; padding: 0 24px; }
    .author-header-card { margin-bottom: 32px; }
    .author-info { display: flex; gap: 24px; padding: 16px; }
    .author-photo {
      width: 150px; height: 150px; border-radius: 50%; overflow: hidden;
      background: #f0f0f0; display: flex; align-items: center; justify-content: center;
      flex-shrink: 0;
    }
    .author-photo img { width: 100%; height: 100%; object-fit: cover; }
    .author-photo mat-icon { font-size: 64px; width: 64px; height: 64px; color: #ccc; }
    .author-details h1 { margin: 0 0 8px; }
    .bio { color: #555; line-height: 1.6; margin-bottom: 16px; }
    .author-meta { display: flex; align-items: center; gap: 12px; }
    .section-title { margin-bottom: 16px; }
    .books-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
      gap: 20px;
    }
    .no-books { color: #999; text-align: center; padding: 32px; }
  `]
})
export class AuthorDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private http = inject(HttpClient);
  authService = inject(AuthService);
  private socialService = inject(SocialService);
  private snackBar = inject(MatSnackBar);

  author: Author | null = null;
  books: Book[] = [];
  loading = true;
  isFollowing = false;
  followerCount = 0;

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      const id = Number(params['id']);
      this.loadAuthor(id);
    });
  }

  loadAuthor(id: number): void {
    this.loading = true;
    this.http.get<Author>(`${environment.apiUrl}/authors/${id}`).subscribe({
      next: author => {
        this.author = author;
        this.loading = false;
        this.loadFollowStatus(id);
      },
      error: () => { this.loading = false; }
    });
  }

  loadFollowStatus(id: number): void {
    this.socialService.getAuthorFollowStatus(id).subscribe(status => {
      this.isFollowing = status.following;
      this.followerCount = status.followerCount;
    });
  }

  toggleFollow(): void {
    if (!this.author?.id) return;
    const id = this.author.id;
    if (this.isFollowing) {
      this.socialService.unfollowAuthor(id).subscribe(() => {
        this.isFollowing = false;
        this.followerCount--;
        this.snackBar.open('Unfollowed', 'Close', { duration: 2000 });
      });
    } else {
      this.socialService.followAuthor(id).subscribe(() => {
        this.isFollowing = true;
        this.followerCount++;
        this.snackBar.open('Following!', 'Close', { duration: 2000 });
      });
    }
  }
}
