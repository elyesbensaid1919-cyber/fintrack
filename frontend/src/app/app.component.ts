import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AsyncPipe, NgIf }                            from '@angular/common';
import { MatToolbarModule }   from '@angular/material/toolbar';
import { MatSidenavModule }   from '@angular/material/sidenav';
import { MatListModule }      from '@angular/material/list';
import { MatIconModule }      from '@angular/material/icon';
import { MatButtonModule }    from '@angular/material/button';
import { MatBadgeModule }     from '@angular/material/badge';
import { KeycloakService }    from './core/services/keycloak.service';
import { NotificationService } from './core/services/notification.service';

/**
 * AppComponent — the root shell of the app.
 *
 * Structure:
 *   ┌──────────────── toolbar ────────────────────┐
 *   │ FinTrack          🔔(3)     John Doe  Logout │
 *   ├────────┬────────────────────────────────────┤
 *   │        │                                    │
 *   │  nav   │       <router-outlet>              │
 *   │ sidenav│    (Dashboard / Transactions / ...) │
 *   │        │                                    │
 *   └────────┴────────────────────────────────────┘
 *
 * Angular Material components used:
 *   mat-toolbar    → top bar
 *   mat-sidenav    → collapsible left navigation
 *   mat-nav-list   → navigation links inside the sidenav
 *   matBadge       → red badge on the notification bell icon
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet, RouterLink, RouterLinkActive,
    AsyncPipe, NgIf,
    MatToolbarModule, MatSidenavModule, MatListModule,
    MatIconModule, MatButtonModule, MatBadgeModule
  ],
  template: `
    <mat-sidenav-container class="sidenav-container">

      <!-- ── Left navigation sidenav ── -->
      <mat-sidenav mode="side" opened class="sidenav">
        <div class="sidenav-header">
          <mat-icon class="logo-icon">account_balance_wallet</mat-icon>
          <span class="logo-text">FinTrack</span>
        </div>

        <mat-nav-list>
          <a mat-list-item routerLink="/dashboard"     routerLinkActive="active-link">
            <mat-icon matListItemIcon>dashboard</mat-icon>
            <span matListItemTitle>Dashboard</span>
          </a>
          <a mat-list-item routerLink="/transactions"  routerLinkActive="active-link">
            <mat-icon matListItemIcon>swap_horiz</mat-icon>
            <span matListItemTitle>Transactions</span>
          </a>
          <a mat-list-item routerLink="/budgets"       routerLinkActive="active-link">
            <mat-icon matListItemIcon>pie_chart</mat-icon>
            <span matListItemTitle>Budgets</span>
          </a>
          <a mat-list-item routerLink="/notifications" routerLinkActive="active-link">
            <mat-icon matListItemIcon
              [matBadge]="unreadCount() || null"
              matBadgeColor="warn"
              matBadgeSize="small">
              notifications
            </mat-icon>
            <span matListItemTitle>Notifications</span>
          </a>
        </mat-nav-list>

        <!-- User info + logout at the bottom of the sidenav -->
        <div class="sidenav-footer">
          <div class="user-info">
            <mat-icon>person</mat-icon>
            <span>{{ fullName() }}</span>
          </div>
          <button mat-icon-button (click)="logout()" matTooltip="Logout">
            <mat-icon>logout</mat-icon>
          </button>
        </div>
      </mat-sidenav>

      <!-- ── Main content area ── -->
      <mat-sidenav-content class="main-content">
        <router-outlet />
      </mat-sidenav-content>

    </mat-sidenav-container>
  `,
  styles: [`
    .sidenav-container { height: 100vh; }

    .sidenav {
      width: 220px;
      background: #1e2a38;
      color: white;
      display: flex;
      flex-direction: column;
    }

    .sidenav-header {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 24px 16px 16px;
      border-bottom: 1px solid rgba(255,255,255,0.12);
    }
    .logo-icon { color: #4fc3f7; font-size: 28px; }
    .logo-text  { font-size: 20px; font-weight: 500; color: white; }

    mat-nav-list { flex: 1; margin-top: 8px; }

    /* Style nav links */
    ::ng-deep .sidenav a.mat-mdc-list-item {
      color: rgba(255,255,255,0.75);
      border-radius: 8px;
      margin: 2px 8px;
    }
    ::ng-deep .sidenav a.mat-mdc-list-item:hover,
    ::ng-deep .sidenav a.active-link {
      background: rgba(79,195,247,0.15);
      color: #4fc3f7;
    }
    ::ng-deep .sidenav a.active-link mat-icon { color: #4fc3f7; }

    .sidenav-footer {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px 16px;
      border-top: 1px solid rgba(255,255,255,0.12);
    }
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      color: rgba(255,255,255,0.75);
      font-size: 13px;
      overflow: hidden;
    }
    .user-info mat-icon { font-size: 18px; flex-shrink: 0; }
    .user-info span { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

    .main-content { background: #f5f7fa; overflow-y: auto; }
  `]
})
export class AppComponent implements OnInit {
  private keycloak     = inject(KeycloakService);
  private notifService = inject(NotificationService);

  // Angular signal — like a reactive variable.
  // When unreadCount changes, the template re-renders automatically.
  unreadCount = signal(0);
  fullName    = signal('');

  ngOnInit(): void {
    this.fullName.set(this.keycloak.getFullName() || this.keycloak.getUsername());

    // Poll for unread notifications every 30 seconds
    this.loadUnreadCount();
    setInterval(() => this.loadUnreadCount(), 30_000);
  }

  private loadUnreadCount(): void {
    this.notifService.getUnread().subscribe({
      next: notifications => this.unreadCount.set(notifications.length),
      error: () => {}   // silently ignore — badge just won't show
    });
  }

  logout(): void {
    this.keycloak.logout();
  }
}
