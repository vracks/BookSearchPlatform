import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatBadgeModule } from '@angular/material/badge';
import { MatMenuModule } from '@angular/material/menu';
import { NotificationService, AppNotification } from '../../core/services/notification.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-notification-center',
  standalone: true,
  imports: [
    CommonModule, MatListModule, MatIconModule, MatButtonModule,
    MatBadgeModule, MatMenuModule
  ],
  template: `
    <ng-container *ngIf="authService.isAuthenticated()">
      <button mat-icon-button [matMenuTriggerFor]="notifMenu"
              [matBadge]="notificationService.unreadCount()"
              [matBadgeHidden]="notificationService.unreadCount() === 0"
              matBadgeColor="warn" matBadgeSize="small"
              (menuOpened)="loadNotifications()">
        <mat-icon>notifications</mat-icon>
      </button>
      <mat-menu #notifMenu="matMenu" class="notification-menu">
        <div class="notif-header" (click)="$event.stopPropagation()">
          <h4>Notifications</h4>
        </div>
        <mat-list (click)="$event.stopPropagation()">
          <mat-list-item *ngFor="let n of notifications"
                         [class.unread]="!n.isRead"
                         (click)="markRead(n)">
            <mat-icon matListItemIcon>
              {{ getIcon(n.type) }}
            </mat-icon>
            <span matListItemTitle>{{ n.title }}</span>
            <span matListItemLine>{{ n.message }}</span>
            <span matListItemMeta class="time">{{ n.createdAt | date:'short' }}</span>
          </mat-list-item>
        </mat-list>
        <div *ngIf="notifications.length === 0" class="empty-notif">
          No notifications
        </div>
      </mat-menu>
    </ng-container>
  `,
  styles: [`
    .notif-header { padding: 12px 16px; border-bottom: 1px solid #eee; }
    .notif-header h4 { margin: 0; }
    .unread { background: #e3f2fd; }
    .time { font-size: 11px; color: #999; }
    .empty-notif { padding: 24px; text-align: center; color: #999; }
  `]
})
export class NotificationCenterComponent implements OnInit {
  authService = inject(AuthService);
  notificationService = inject(NotificationService);

  notifications: AppNotification[] = [];

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      this.notificationService.getUnreadCount().subscribe();
    }
  }

  loadNotifications(): void {
    this.notificationService.getNotifications(0, 10).subscribe(page => {
      this.notifications = page.content;
    });
  }

  markRead(n: AppNotification): void {
    if (!n.isRead) {
      this.notificationService.markAsRead(n.id).subscribe(() => { n.isRead = true; });
    }
  }

  getIcon(type: string): string {
    switch (type) {
      case 'FOLLOW': return 'person_add';
      case 'REVIEW': return 'rate_review';
      case 'COLLECTION': return 'collections_bookmark';
      default: return 'notifications';
    }
  }
}
