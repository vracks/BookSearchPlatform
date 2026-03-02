import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-star-rating',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  template: `
    <div class="star-rating" [class.interactive]="interactive">
      <mat-icon *ngFor="let star of stars; let i = index"
                [class.filled]="i < (hoverRating || value)"
                [class.hover]="interactive && i < hoverRating"
                (click)="interactive && onRate(i + 1)"
                (mouseenter)="interactive && (hoverRating = i + 1)"
                (mouseleave)="interactive && (hoverRating = 0)">
        {{ i < (hoverRating || value) ? 'star' : 'star_border' }}
      </mat-icon>
      <span class="rating-value" *ngIf="showValue && value">{{ value | number:'1.1-1' }}</span>
    </div>
  `,
  styles: [`
    .star-rating { display: inline-flex; align-items: center; gap: 2px; }
    .star-rating.interactive mat-icon { cursor: pointer; }
    mat-icon { color: #d4d4d4; font-size: 24px; width: 24px; height: 24px; transition: color 0.15s; }
    mat-icon.filled { color: #f59e0b; }
    mat-icon.hover { color: #fbbf24; }
    .rating-value { margin-left: 8px; font-weight: 600; color: #333; }
  `]
})
export class StarRatingComponent {
  @Input() value = 0;
  @Input() interactive = false;
  @Input() showValue = false;
  @Output() ratingChange = new EventEmitter<number>();

  stars = [1, 2, 3, 4, 5];
  hoverRating = 0;

  onRate(rating: number): void {
    this.value = rating;
    this.ratingChange.emit(rating);
  }
}
