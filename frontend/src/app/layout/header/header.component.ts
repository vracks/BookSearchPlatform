import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatMenuModule } from '@angular/material/menu';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { AuthService } from '../../core/services/auth.service';
import { BookService } from '../../core/services/book.service';
import { NotificationCenterComponent } from '../../features/notifications/notification-center.component';
import { Subject, debounceTime, distinctUntilChanged, switchMap, of } from 'rxjs';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule,
    MatToolbarModule, MatIconModule, MatButtonModule, MatInputModule,
    MatFormFieldModule, MatMenuModule, MatAutocompleteModule, NotificationCenterComponent
  ],
  template: `
    <mat-toolbar color="primary" class="header-toolbar">
      <a routerLink="/" class="logo">
        <mat-icon>menu_book</mat-icon>
        <span class="logo-text">BookSearch</span>
      </a>

      <div class="search-container">
        <mat-form-field appearance="outline" class="search-field">
          <mat-icon matPrefix>search</mat-icon>
          <input matInput
                 placeholder="Search books, authors, ISBN..."
                 [(ngModel)]="searchQuery"
                 (keyup.enter)="onSearch()"
                 (input)="onSearchInput($event)"
                 [matAutocomplete]="auto" />
          <mat-autocomplete #auto="matAutocomplete" (optionSelected)="onSuggestionSelected($event)">
            <mat-option *ngFor="let suggestion of suggestions" [value]="suggestion">
              {{ suggestion }}
            </mat-option>
          </mat-autocomplete>
        </mat-form-field>
      </div>

      <div class="header-actions">
        <ng-container *ngIf="!authService.isAuthenticated()">
          <button mat-button routerLink="/auth/login">Login</button>
          <button mat-raised-button routerLink="/auth/register">Sign Up</button>
        </ng-container>
        <ng-container *ngIf="authService.isAuthenticated()">
          <app-notification-center></app-notification-center>
          <button mat-icon-button routerLink="/profile">
            <mat-icon>person</mat-icon>
          </button>
          <button mat-icon-button [matMenuTriggerFor]="userMenu">
            <mat-icon>more_vert</mat-icon>
          </button>
          <mat-menu #userMenu="matMenu">
            <button mat-menu-item routerLink="/profile">
              <mat-icon>person</mat-icon> Profile
            </button>
            <button mat-menu-item routerLink="/collections">
              <mat-icon>collections_bookmark</mat-icon> Collections
            </button>
            <button mat-menu-item *ngIf="authService.isAdmin()" routerLink="/admin">
              <mat-icon>admin_panel_settings</mat-icon> Admin
            </button>
            <button mat-menu-item (click)="logout()">
              <mat-icon>logout</mat-icon> Logout
            </button>
          </mat-menu>
        </ng-container>
      </div>
    </mat-toolbar>
  `,
  styles: [`
    .header-toolbar {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 0 24px;
      position: sticky;
      top: 0;
      z-index: 1000;
    }
    .logo {
      display: flex;
      align-items: center;
      gap: 8px;
      text-decoration: none;
      color: inherit;
      flex-shrink: 0;
    }
    .logo-text { font-size: 20px; font-weight: 700; }
    .search-container { flex: 1; max-width: 600px; margin: 0 auto; }
    .search-field { width: 100%; }
    ::ng-deep .search-field .mat-mdc-form-field-subscript-wrapper { display: none; }
    ::ng-deep .search-field .mdc-text-field { background: rgba(255,255,255,0.15) !important; }
    ::ng-deep .search-field input { color: white; }
    ::ng-deep .search-field mat-icon { color: rgba(255,255,255,0.7); }
    .header-actions {
      display: flex;
      align-items: center;
      gap: 8px;
      flex-shrink: 0;
    }
  `]
})
export class HeaderComponent {
  authService = inject(AuthService);
  private bookService = inject(BookService);
  private router = inject(Router);

  searchQuery = '';
  suggestions: string[] = [];
  private searchSubject = new Subject<string>();

  constructor() {
    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap(term => term.length >= 2 ? this.bookService.autocomplete(term) : of({ suggestions: [] }))
    ).subscribe(response => {
      this.suggestions = response.suggestions;
    });
  }

  onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.searchSubject.next(value);
  }

  onSearch(): void {
    if (this.searchQuery.trim()) {
      this.router.navigate(['/search'], { queryParams: { q: this.searchQuery } });
    }
  }

  onSuggestionSelected(event: any): void {
    this.searchQuery = event.option.value;
    this.onSearch();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
