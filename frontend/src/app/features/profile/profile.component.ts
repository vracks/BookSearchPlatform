import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatTabsModule } from '@angular/material/tabs';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatChipsModule } from '@angular/material/chips';
import { MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatMenuModule } from '@angular/material/menu';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { AuthService } from '../../core/services/auth.service';
import { ReadingListService, ReadingList, ReadingListItem } from '../../core/services/reading-list.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule,
    MatCardModule, MatIconModule, MatTabsModule, MatButtonModule,
    MatListModule, MatChipsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatSnackBarModule, MatMenuModule,
    LoadingSpinnerComponent
  ],
  template: `
    <div class="profile-container">
      <mat-card class="user-card">
        <div class="user-header">
          <div class="avatar">
            <mat-icon>person</mat-icon>
          </div>
          <div class="user-info">
            <h2>{{ authService.user()?.displayName || authService.user()?.username }}</h2>
            <p>{{ authService.user()?.email }}</p>
            <p class="member-since">Member since {{ authService.user()?.createdAt | date:'mediumDate' }}</p>
          </div>
        </div>
      </mat-card>

      <div class="reading-lists-section">
        <div class="section-header">
          <h2>My Reading Lists</h2>
          <button mat-raised-button color="primary" (click)="showCreateList = !showCreateList">
            <mat-icon>add</mat-icon> New List
          </button>
        </div>

        <mat-card *ngIf="showCreateList" class="create-list-card">
          <mat-card-content>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>List Name</mat-label>
              <input matInput [(ngModel)]="newListName" />
            </mat-form-field>
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Description</mat-label>
              <textarea matInput [(ngModel)]="newListDescription"></textarea>
            </mat-form-field>
            <div class="create-actions">
              <button mat-raised-button color="primary" (click)="createList()" [disabled]="!newListName.trim()">
                Create
              </button>
              <button mat-button (click)="showCreateList = false">Cancel</button>
            </div>
          </mat-card-content>
        </mat-card>

        <app-loading-spinner *ngIf="loadingLists"></app-loading-spinner>

        <div *ngIf="!loadingLists && readingLists.length === 0" class="empty-state">
          <mat-icon>list</mat-icon>
          <p>No reading lists yet. Create one to start tracking your books!</p>
        </div>

        <mat-card *ngFor="let list of readingLists" class="list-card">
          <mat-card-header>
            <mat-card-title>{{ list.name }}</mat-card-title>
            <mat-card-subtitle *ngIf="list.description">{{ list.description }}</mat-card-subtitle>
            <div class="list-actions">
              <mat-chip>{{ list.items.length }} books</mat-chip>
              <button mat-icon-button [matMenuTriggerFor]="listMenu">
                <mat-icon>more_vert</mat-icon>
              </button>
              <mat-menu #listMenu="matMenu">
                <button mat-menu-item (click)="deleteList(list)">
                  <mat-icon>delete</mat-icon> Delete
                </button>
              </mat-menu>
            </div>
          </mat-card-header>
          <mat-card-content>
            <mat-tab-group>
              <mat-tab [label]="'Want to Read (' + getItemsByStatus(list, 'WANT_TO_READ').length + ')'">
                <mat-list>
                  <mat-list-item *ngFor="let item of getItemsByStatus(list, 'WANT_TO_READ')">
                    <img matListItemAvatar [src]="item.book.coverImageUrl || 'assets/no-cover.png'" />
                    <span matListItemTitle>
                      <a [routerLink]="['/books', item.book.id]">{{ item.book.title }}</a>
                    </span>
                    <mat-select matListItemMeta [value]="item.status"
                                (selectionChange)="updateStatus(item, $event.value)">
                      <mat-option value="WANT_TO_READ">Want to Read</mat-option>
                      <mat-option value="READING">Reading</mat-option>
                      <mat-option value="FINISHED">Finished</mat-option>
                    </mat-select>
                  </mat-list-item>
                </mat-list>
              </mat-tab>
              <mat-tab [label]="'Reading (' + getItemsByStatus(list, 'READING').length + ')'">
                <mat-list>
                  <mat-list-item *ngFor="let item of getItemsByStatus(list, 'READING')">
                    <img matListItemAvatar [src]="item.book.coverImageUrl || 'assets/no-cover.png'" />
                    <span matListItemTitle>
                      <a [routerLink]="['/books', item.book.id]">{{ item.book.title }}</a>
                    </span>
                    <mat-select matListItemMeta [value]="item.status"
                                (selectionChange)="updateStatus(item, $event.value)">
                      <mat-option value="WANT_TO_READ">Want to Read</mat-option>
                      <mat-option value="READING">Reading</mat-option>
                      <mat-option value="FINISHED">Finished</mat-option>
                    </mat-select>
                  </mat-list-item>
                </mat-list>
              </mat-tab>
              <mat-tab [label]="'Finished (' + getItemsByStatus(list, 'FINISHED').length + ')'">
                <mat-list>
                  <mat-list-item *ngFor="let item of getItemsByStatus(list, 'FINISHED')">
                    <img matListItemAvatar [src]="item.book.coverImageUrl || 'assets/no-cover.png'" />
                    <span matListItemTitle>
                      <a [routerLink]="['/books', item.book.id]">{{ item.book.title }}</a>
                    </span>
                    <mat-select matListItemMeta [value]="item.status"
                                (selectionChange)="updateStatus(item, $event.value)">
                      <mat-option value="WANT_TO_READ">Want to Read</mat-option>
                      <mat-option value="READING">Reading</mat-option>
                      <mat-option value="FINISHED">Finished</mat-option>
                    </mat-select>
                  </mat-list-item>
                </mat-list>
              </mat-tab>
            </mat-tab-group>
          </mat-card-content>
        </mat-card>
      </div>
    </div>
  `,
  styles: [`
    .profile-container { max-width: 900px; margin: 32px auto; padding: 0 24px; }
    .user-card { margin-bottom: 24px; }
    .user-header { display: flex; align-items: center; gap: 24px; padding: 16px; }
    .avatar {
      width: 80px; height: 80px; border-radius: 50%;
      background: #e0e0e0; display: flex; align-items: center; justify-content: center;
    }
    .avatar mat-icon { font-size: 48px; width: 48px; height: 48px; color: #999; }
    .user-info h2 { margin: 0; }
    .user-info p { margin: 4px 0; color: #666; }
    .member-since { font-size: 13px; }
    .section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    .create-list-card { margin-bottom: 16px; }
    .full-width { width: 100%; }
    .create-actions { display: flex; gap: 8px; }
    .list-card { margin-bottom: 16px; }
    mat-card-header { display: flex; align-items: center; }
    .list-actions { margin-left: auto; display: flex; align-items: center; gap: 8px; }
    .empty-state { text-align: center; padding: 48px; color: #999; }
    .empty-state mat-icon { font-size: 48px; width: 48px; height: 48px; }
  `]
})
export class ProfileComponent implements OnInit {
  authService = inject(AuthService);
  private readingListService = inject(ReadingListService);
  private snackBar = inject(MatSnackBar);

  readingLists: ReadingList[] = [];
  loadingLists = true;
  showCreateList = false;
  newListName = '';
  newListDescription = '';

  ngOnInit(): void {
    this.loadLists();
  }

  loadLists(): void {
    this.loadingLists = true;
    this.readingListService.getMyLists().subscribe({
      next: lists => { this.readingLists = lists; this.loadingLists = false; },
      error: () => { this.loadingLists = false; }
    });
  }

  createList(): void {
    this.readingListService.createList(this.newListName, this.newListDescription).subscribe({
      next: list => {
        this.readingLists.push(list);
        this.showCreateList = false;
        this.newListName = '';
        this.newListDescription = '';
        this.snackBar.open('List created!', 'Close', { duration: 3000 });
      }
    });
  }

  deleteList(list: ReadingList): void {
    this.readingListService.deleteList(list.id).subscribe({
      next: () => {
        this.readingLists = this.readingLists.filter(l => l.id !== list.id);
        this.snackBar.open('List deleted', 'Close', { duration: 3000 });
      }
    });
  }

  getItemsByStatus(list: ReadingList, status: string): ReadingListItem[] {
    return list.items.filter(item => item.status === status);
  }

  updateStatus(item: ReadingListItem, status: string): void {
    this.readingListService.updateItemStatus(item.id, status).subscribe({
      next: updated => {
        item.status = updated.status;
        this.snackBar.open('Status updated', 'Close', { duration: 2000 });
      }
    });
  }
}
