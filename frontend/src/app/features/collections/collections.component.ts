import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatChipsModule } from '@angular/material/chips';
import { MatMenuModule } from '@angular/material/menu';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { BookCardComponent } from '../../shared/components/book-card/book-card.component';
import { CollectionService, Collection } from '../../core/services/collection.service';

@Component({
  selector: 'app-collections',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule,
    MatCardModule, MatButtonModule, MatIconModule, MatFormFieldModule,
    MatInputModule, MatChipsModule, MatMenuModule, MatCheckboxModule,
    MatSnackBarModule, LoadingSpinnerComponent, BookCardComponent
  ],
  template: `
    <div class="collections-container">
      <div class="section-header">
        <h1>My Collections</h1>
        <button mat-raised-button color="primary" (click)="showCreate = !showCreate">
          <mat-icon>add</mat-icon> New Collection
        </button>
      </div>

      <mat-card *ngIf="showCreate" class="create-card">
        <mat-card-content>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Collection Name</mat-label>
            <input matInput [(ngModel)]="newName" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full-width">
            <mat-label>Description</mat-label>
            <textarea matInput [(ngModel)]="newDescription"></textarea>
          </mat-form-field>
          <mat-checkbox [(ngModel)]="newIsPublic">Public</mat-checkbox>
          <div class="actions">
            <button mat-raised-button color="primary" (click)="create()" [disabled]="!newName.trim()">
              Create
            </button>
            <button mat-button (click)="showCreate = false">Cancel</button>
          </div>
        </mat-card-content>
      </mat-card>

      <app-loading-spinner *ngIf="loading"></app-loading-spinner>

      <div *ngIf="!loading && collections.length === 0" class="empty">
        <mat-icon>collections_bookmark</mat-icon>
        <p>No collections yet. Create one to curate your favorite books!</p>
      </div>

      <mat-card *ngFor="let col of collections" class="collection-card">
        <mat-card-header>
          <mat-card-title>{{ col.name }}</mat-card-title>
          <mat-card-subtitle>
            {{ col.bookCount }} books
            <mat-chip>{{ col.isPublic ? 'Public' : 'Private' }}</mat-chip>
          </mat-card-subtitle>
          <button mat-icon-button [matMenuTriggerFor]="menu" class="menu-btn">
            <mat-icon>more_vert</mat-icon>
          </button>
          <mat-menu #menu="matMenu">
            <button mat-menu-item (click)="deleteCollection(col)">
              <mat-icon>delete</mat-icon> Delete
            </button>
          </mat-menu>
        </mat-card-header>
        <mat-card-content *ngIf="col.description">
          <p>{{ col.description }}</p>
        </mat-card-content>
        <div class="books-grid" *ngIf="col.books.length">
          <app-book-card *ngFor="let book of col.books | slice:0:5" [book]="book"></app-book-card>
        </div>
      </mat-card>
    </div>
  `,
  styles: [`
    .collections-container { max-width: 1000px; margin: 32px auto; padding: 0 24px; }
    .section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
    .create-card { margin-bottom: 24px; }
    .full-width { width: 100%; }
    .actions { display: flex; gap: 8px; margin-top: 16px; }
    .collection-card { margin-bottom: 20px; }
    .menu-btn { margin-left: auto; }
    .books-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
      gap: 16px;
      padding: 16px 0;
    }
    .empty { text-align: center; padding: 64px; color: #999; }
    .empty mat-icon { font-size: 48px; width: 48px; height: 48px; }
  `]
})
export class CollectionsComponent implements OnInit {
  private collectionService = inject(CollectionService);
  private snackBar = inject(MatSnackBar);

  collections: Collection[] = [];
  loading = true;
  showCreate = false;
  newName = '';
  newDescription = '';
  newIsPublic = true;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.collectionService.getMyCollections().subscribe({
      next: cols => { this.collections = cols; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  create(): void {
    this.collectionService.createCollection({
      name: this.newName, description: this.newDescription, isPublic: this.newIsPublic
    }).subscribe(col => {
      this.collections.push(col);
      this.showCreate = false;
      this.newName = '';
      this.newDescription = '';
      this.snackBar.open('Collection created!', 'Close', { duration: 3000 });
    });
  }

  deleteCollection(col: Collection): void {
    this.collectionService.deleteCollection(col.id).subscribe(() => {
      this.collections = this.collections.filter(c => c.id !== col.id);
      this.snackBar.open('Collection deleted', 'Close', { duration: 3000 });
    });
  }
}
