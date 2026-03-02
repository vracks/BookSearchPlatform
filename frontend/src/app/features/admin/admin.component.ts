import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatTabsModule } from '@angular/material/tabs';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';
import { environment } from '../../../environments/environment';

interface Analytics {
  totalUsers: number;
  totalBooks: number;
  totalReviews: number;
  totalCollections: number;
  activeUsersLast30Days: number;
}

interface AdminUser {
  id: number;
  username: string;
  email: string;
  displayName: string;
  role: string;
  createdAt: string;
}

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatTabsModule, MatTableModule,
    MatButtonModule, MatIconModule, MatChipsModule, MatSelectModule,
    MatPaginatorModule, MatSnackBarModule, LoadingSpinnerComponent
  ],
  template: `
    <div class="admin-container">
      <h1>Admin Dashboard</h1>

      <mat-tab-group>
        <mat-tab label="Overview">
          <div class="stats-grid" *ngIf="analytics">
            <mat-card class="stat-card">
              <mat-icon>people</mat-icon>
              <div class="stat-value">{{ analytics.totalUsers }}</div>
              <div class="stat-label">Total Users</div>
            </mat-card>
            <mat-card class="stat-card">
              <mat-icon>menu_book</mat-icon>
              <div class="stat-value">{{ analytics.totalBooks }}</div>
              <div class="stat-label">Total Books</div>
            </mat-card>
            <mat-card class="stat-card">
              <mat-icon>rate_review</mat-icon>
              <div class="stat-value">{{ analytics.totalReviews }}</div>
              <div class="stat-label">Total Reviews</div>
            </mat-card>
            <mat-card class="stat-card">
              <mat-icon>collections_bookmark</mat-icon>
              <div class="stat-value">{{ analytics.totalCollections }}</div>
              <div class="stat-label">Collections</div>
            </mat-card>
            <mat-card class="stat-card">
              <mat-icon>trending_up</mat-icon>
              <div class="stat-value">{{ analytics.activeUsersLast30Days }}</div>
              <div class="stat-label">Active (30d)</div>
            </mat-card>
          </div>
        </mat-tab>

        <mat-tab label="Users">
          <div class="table-container">
            <table mat-table [dataSource]="users" class="user-table">
              <ng-container matColumnDef="username">
                <th mat-header-cell *matHeaderCellDef>Username</th>
                <td mat-cell *matCellDef="let user">{{ user.username }}</td>
              </ng-container>
              <ng-container matColumnDef="email">
                <th mat-header-cell *matHeaderCellDef>Email</th>
                <td mat-cell *matCellDef="let user">{{ user.email }}</td>
              </ng-container>
              <ng-container matColumnDef="role">
                <th mat-header-cell *matHeaderCellDef>Role</th>
                <td mat-cell *matCellDef="let user">
                  <mat-select [value]="user.role" (selectionChange)="updateRole(user, $event.value)">
                    <mat-option value="USER">USER</mat-option>
                    <mat-option value="ADMIN">ADMIN</mat-option>
                  </mat-select>
                </td>
              </ng-container>
              <ng-container matColumnDef="createdAt">
                <th mat-header-cell *matHeaderCellDef>Created</th>
                <td mat-cell *matCellDef="let user">{{ user.createdAt | date:'shortDate' }}</td>
              </ng-container>
              <ng-container matColumnDef="actions">
                <th mat-header-cell *matHeaderCellDef>Actions</th>
                <td mat-cell *matCellDef="let user">
                  <button mat-button color="warn" (click)="banUser(user)">
                    Ban
                  </button>
                </td>
              </ng-container>

              <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
              <tr mat-row *matRowDef="let row; columns: displayedColumns;"></tr>
            </table>

            <mat-paginator [length]="totalUsers"
                           [pageSize]="20"
                           (page)="onPageChange($event)">
            </mat-paginator>
          </div>
        </mat-tab>
      </mat-tab-group>
    </div>
  `,
  styles: [`
    .admin-container { max-width: 1200px; margin: 32px auto; padding: 0 24px; }
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
      gap: 20px;
      padding: 24px 0;
    }
    .stat-card {
      text-align: center;
      padding: 24px;
    }
    .stat-card mat-icon { font-size: 36px; width: 36px; height: 36px; color: #3f51b5; }
    .stat-value { font-size: 32px; font-weight: 700; margin: 8px 0; }
    .stat-label { color: #666; font-size: 14px; }
    .table-container { margin-top: 16px; }
    .user-table { width: 100%; }
  `]
})
export class AdminComponent implements OnInit {
  private http = inject(HttpClient);
  private snackBar = inject(MatSnackBar);

  analytics: Analytics | null = null;
  users: AdminUser[] = [];
  totalUsers = 0;
  displayedColumns = ['username', 'email', 'role', 'createdAt', 'actions'];

  ngOnInit(): void {
    this.loadAnalytics();
    this.loadUsers(0);
  }

  loadAnalytics(): void {
    this.http.get<Analytics>(`${environment.apiUrl}/admin/analytics/overview`).subscribe(
      data => this.analytics = data
    );
  }

  loadUsers(page: number): void {
    this.http.get<any>(`${environment.apiUrl}/admin/users`, {
      params: { page: page.toString(), size: '20' }
    }).subscribe(data => {
      this.users = data.content;
      this.totalUsers = data.totalElements;
    });
  }

  updateRole(user: AdminUser, role: string): void {
    this.http.put(`${environment.apiUrl}/admin/users/${user.id}/role`, { role }).subscribe(() => {
      user.role = role;
      this.snackBar.open('Role updated', 'Close', { duration: 2000 });
    });
  }

  banUser(user: AdminUser): void {
    this.http.put(`${environment.apiUrl}/admin/users/${user.id}/ban`, { ban: true }).subscribe(() => {
      this.snackBar.open('User banned', 'Close', { duration: 2000 });
    });
  }

  onPageChange(event: PageEvent): void {
    this.loadUsers(event.pageIndex);
  }
}
