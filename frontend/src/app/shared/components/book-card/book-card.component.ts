import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { Book } from '../../../core/models/book.model';
import { BookAuthorsPipe } from './book-authors.pipe';

@Component({
  selector: 'app-book-card',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, MatChipsModule, BookAuthorsPipe],
  template: `
    <mat-card class="book-card" [routerLink]="['/books', book.id]">
      <div class="book-cover">
        <img *ngIf="book.coverImageUrl" [src]="book.coverImageUrl" [alt]="book.title" />
        <div *ngIf="!book.coverImageUrl" class="no-cover">
          <mat-icon>menu_book</mat-icon>
        </div>
      </div>
      <mat-card-content>
        <h3 class="book-title">{{ book.title }}</h3>
        <p class="book-authors" *ngIf="book.authors?.length">
          {{ book.authors | bookAuthors }}
        </p>
        <div class="book-rating" *ngIf="book.avgRating">
          <mat-icon class="star-icon">star</mat-icon>
          <span>{{ book.avgRating | number:'1.1-1' }}</span>
        </div>
        <mat-chip-set *ngIf="book.genres?.length">
          <mat-chip *ngFor="let genre of book.genres | slice:0:2" class="genre-chip">
            {{ genre }}
          </mat-chip>
        </mat-chip-set>
      </mat-card-content>
    </mat-card>
  `,
  styles: [`
    .book-card {
      cursor: pointer;
      transition: transform 0.2s, box-shadow 0.2s;
      height: 100%;
      display: flex;
      flex-direction: column;
    }
    .book-card:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 25px rgba(0,0,0,0.15);
    }
    .book-cover {
      height: 250px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f5f5;
      border-radius: 4px 4px 0 0;
      overflow: hidden;
    }
    .book-cover img {
      max-height: 100%;
      max-width: 100%;
      object-fit: contain;
    }
    .no-cover {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      height: 100%;
      color: #ccc;
    }
    .no-cover mat-icon { font-size: 64px; width: 64px; height: 64px; }
    .book-title {
      font-size: 14px;
      font-weight: 600;
      margin: 8px 0 4px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }
    .book-authors {
      font-size: 12px;
      color: #666;
      margin: 0 0 4px;
    }
    .book-rating {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: #f59e0b;
    }
    .star-icon { font-size: 16px; width: 16px; height: 16px; }
    .genre-chip { font-size: 11px; }
  `]
})
export class BookCardComponent {
  @Input({ required: true }) book!: Book;
}
