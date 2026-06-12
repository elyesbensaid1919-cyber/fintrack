import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, NgClass }                  from '@angular/common';
import { MatCardModule }     from '@angular/material/card';
import { MatButtonModule }   from '@angular/material/button';
import { MatIconModule }     from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { CurrencyPipe }      from '@angular/common';
import { NotificationService } from '../../core/services/notification.service';
import { Notification }        from '../../core/models/notification.model';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [
    NgClass, DatePipe, CurrencyPipe,
    MatCardModule, MatButtonModule, MatIconModule,
    MatProgressSpinnerModule, MatSnackBarModule
  ],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">Notifications</h1>
        @if (hasUnread()) {
          <button mat-stroked-button (click)="markAllRead()">
            <mat-icon>done_all</mat-icon> Mark all as read
          </button>
        }
      </div>

      @if (loading()) {
        <div class="spinner-center"><mat-spinner diameter="48"/></div>
      } @else {
        <div class="notifications-list">
          @for (n of notifications(); track n.id) {
            <mat-card [class.unread-card]="!n.read" class="notif-card">
              <mat-card-content>
                <div class="notif-row">
                  <div class="notif-icon" [class.unread-icon]="!n.read">
                    <mat-icon>notifications_active</mat-icon>
                  </div>
                  <div class="notif-body">
                    <p class="notif-message">{{ n.message }}</p>
                    <div class="notif-meta">
                      <span class="notif-date">{{ n.createdAt | date:'medium' }}</span>
                      @if (!n.read) {
                        <span class="unread-badge">New</span>
                      }
                    </div>
                    <div class="notif-amounts">
                      <span>Limit: <strong>{{ n.limitAmount | currency }}</strong></span>
                      <span>Spent: <strong class="spent">{{ n.spentAmount | currency }}</strong></span>
                    </div>
                  </div>
                  @if (!n.read) {
                    <button mat-icon-button (click)="markRead(n.id)" aria-label="Mark as read">
                      <mat-icon>check_circle_outline</mat-icon>
                    </button>
                  }
                </div>
              </mat-card-content>
            </mat-card>
          } @empty {
            <div class="empty-state">
              <mat-icon>notifications_none</mat-icon>
              <p>No notifications yet.</p>
              <p class="empty-sub">Budget alerts will appear here when you exceed a limit.</p>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .page-container { padding: 24px; max-width: 800px; margin: 0 auto; }
    .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
    .page-title { font-size: 24px; font-weight: 500; color: #1e2a38; margin: 0; }
    .spinner-center { display: flex; justify-content: center; padding: 48px; }

    .notifications-list { display: flex; flex-direction: column; gap: 12px; }

    .notif-card { transition: box-shadow 0.2s; }
    .unread-card { border-left: 4px solid #f44336; }

    .notif-row { display: flex; align-items: flex-start; gap: 16px; padding: 4px; }
    .notif-icon { padding: 8px; border-radius: 50%; background: #f5f5f5; }
    .notif-icon mat-icon { color: #999; }
    .unread-icon { background: #ffebee; }
    .unread-icon mat-icon { color: #f44336; }

    .notif-body { flex: 1; }
    .notif-message { font-weight: 500; margin: 0 0 6px; line-height: 1.4; }
    .notif-meta { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
    .notif-date { font-size: 12px; color: #999; }
    .unread-badge {
      background: #f44336; color: white; font-size: 10px;
      padding: 2px 6px; border-radius: 10px; font-weight: 600;
    }
    .notif-amounts { display: flex; gap: 16px; font-size: 13px; color: #555; }
    .spent { color: #f44336; }

    .empty-state { text-align: center; color: #bbb; padding: 64px; }
    .empty-state mat-icon { font-size: 64px; width: 64px; height: 64px; }
    .empty-state p { margin: 8px 0; }
    .empty-sub { font-size: 13px; }
  `]
})
export class NotificationsComponent implements OnInit {
  private notifService = inject(NotificationService);
  private snackbar     = inject(MatSnackBar);

  loading       = signal(true);
  notifications = signal<Notification[]>([]);
  hasUnread     = signal(false);

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.notifService.getAll().subscribe({
      next: list => {
        this.notifications.set(list);
        this.hasUnread.set(list.some(n => !n.read));
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }

  markRead(id: string): void {
    this.notifService.markAsRead(id).subscribe({
      next: updated => {
        this.notifications.update(list =>
          list.map(n => n.id === id ? { ...n, read: true } : n)
        );
        this.hasUnread.set(this.notifications().some(n => !n.read));
      },
      error: () => this.snackbar.open('Failed to mark as read', 'Dismiss', { duration: 3000 })
    });
  }

  markAllRead(): void {
    this.notifService.markAllAsRead().subscribe({
      next: () => {
        this.notifications.update(list => list.map(n => ({ ...n, read: true })));
        this.hasUnread.set(false);
        this.snackbar.open('All notifications marked as read', 'OK', { duration: 2000 });
      },
      error: () => this.snackbar.open('Failed to mark all as read', 'Dismiss', { duration: 3000 })
    });
  }
}
