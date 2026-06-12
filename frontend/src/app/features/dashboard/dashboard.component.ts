import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CurrencyPipe, DatePipe, NgFor, NgIf }         from '@angular/common';
import { MatCardModule }      from '@angular/material/card';
import { MatIconModule }      from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterLink }         from '@angular/router';
import { forkJoin }           from 'rxjs';
import { TransactionService } from '../../core/services/transaction.service';
import { BudgetService }      from '../../core/services/budget.service';
import { NotificationService } from '../../core/services/notification.service';
import { Transaction }        from '../../core/models/transaction.model';
import { Budget }             from '../../core/models/budget.model';
import { Notification }       from '../../core/models/notification.model';

/**
 * DashboardComponent — the home page showing key metrics at a glance.
 *
 * Uses forkJoin() to load all data in PARALLEL — one HTTP call per service,
 * all fired simultaneously. Total load time = slowest single call, not sum.
 *
 * Angular signals (signal(), computed()):
 *   Modern Angular reactivity — like reactive variables.
 *   When a signal changes, any template or computed() that reads it
 *   automatically updates. No manual change detection needed.
 */
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    NgIf, NgFor, CurrencyPipe, DatePipe, RouterLink,
    MatCardModule, MatIconModule, MatProgressSpinnerModule
  ],
  template: `
    <div class="page-container">
      <h1 class="page-title">Dashboard</h1>

      @if (loading()) {
        <div class="spinner-center">
          <mat-spinner diameter="48" />
        </div>
      } @else {

        <!-- ── Summary cards ── -->
        <div class="cards-row">

          <mat-card class="summary-card income-card">
            <mat-card-content>
              <mat-icon>trending_up</mat-icon>
              <div>
                <div class="card-label">Total Income</div>
                <div class="card-value">{{ totalIncome() | currency }}</div>
              </div>
            </mat-card-content>
          </mat-card>

          <mat-card class="summary-card expense-card">
            <mat-card-content>
              <mat-icon>trending_down</mat-icon>
              <div>
                <div class="card-label">Total Expenses</div>
                <div class="card-value">{{ totalExpenses() | currency }}</div>
              </div>
            </mat-card-content>
          </mat-card>

          <mat-card class="summary-card balance-card">
            <mat-card-content>
              <mat-icon>account_balance</mat-icon>
              <div>
                <div class="card-label">Net Balance</div>
                <div class="card-value" [class.negative]="netBalance() < 0">
                  {{ netBalance() | currency }}
                </div>
              </div>
            </mat-card-content>
          </mat-card>

          <mat-card class="summary-card alert-card">
            <mat-card-content>
              <mat-icon>notifications_active</mat-icon>
              <div>
                <div class="card-label">Budget Alerts</div>
                <div class="card-value">{{ unreadAlerts().length }}</div>
              </div>
            </mat-card-content>
          </mat-card>

        </div>

        <!-- ── Recent transactions ── -->
        <div class="two-column">

          <mat-card>
            <mat-card-header>
              <mat-card-title>Recent Transactions</mat-card-title>
              <a mat-button routerLink="/transactions" color="primary">View all</a>
            </mat-card-header>
            <mat-card-content>
              @for (t of recentTransactions(); track t.id) {
                <div class="list-row">
                  <mat-icon [class]="t.type === 'INCOME' ? 'income-icon' : 'expense-icon'">
                    {{ t.type === 'INCOME' ? 'add_circle' : 'remove_circle' }}
                  </mat-icon>
                  <div class="list-row-info">
                    <span class="list-row-title">{{ t.category }}</span>
                    <span class="list-row-sub">{{ t.date | date:'mediumDate' }}</span>
                  </div>
                  <span [class]="t.type === 'INCOME' ? 'amount-income' : 'amount-expense'">
                    {{ t.type === 'INCOME' ? '+' : '-' }}{{ t.amount | currency }}
                  </span>
                </div>
              } @empty {
                <p class="empty-msg">No transactions yet. <a routerLink="/transactions">Add one</a></p>
              }
            </mat-card-content>
          </mat-card>

          <!-- ── Active budgets ── -->
          <mat-card>
            <mat-card-header>
              <mat-card-title>Budget Rules</mat-card-title>
              <a mat-button routerLink="/budgets" color="primary">Manage</a>
            </mat-card-header>
            <mat-card-content>
              @for (b of budgets(); track b.id) {
                <div class="list-row">
                  <mat-icon>pie_chart</mat-icon>
                  <div class="list-row-info">
                    <span class="list-row-title">{{ b.category }}</span>
                    <span class="list-row-sub">{{ b.period }}</span>
                  </div>
                  <span class="amount-limit">Limit: {{ b.limitAmount | currency }}</span>
                </div>
              } @empty {
                <p class="empty-msg">No budgets yet. <a routerLink="/budgets">Add one</a></p>
              }
            </mat-card-content>
          </mat-card>

        </div>
      }
    </div>
  `,
  styles: [`
    .page-container { padding: 24px; max-width: 1100px; margin: 0 auto; }
    .page-title { font-size: 24px; font-weight: 500; margin-bottom: 24px; color: #1e2a38; }
    .spinner-center { display: flex; justify-content: center; padding: 48px; }

    .cards-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; margin-bottom: 24px; }
    .summary-card mat-card-content { display: flex; align-items: center; gap: 16px; padding: 16px; }
    .summary-card mat-icon { font-size: 40px; width: 40px; height: 40px; }
    .card-label { font-size: 12px; color: #666; text-transform: uppercase; letter-spacing: 0.5px; }
    .card-value { font-size: 22px; font-weight: 600; margin-top: 4px; }
    .income-card  mat-icon { color: #4caf50; }
    .expense-card mat-icon { color: #f44336; }
    .balance-card mat-icon { color: #1976d2; }
    .alert-card   mat-icon { color: #ff9800; }
    .negative { color: #f44336; }

    .two-column { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    @media (max-width: 768px) { .two-column { grid-template-columns: 1fr; } }

    mat-card-header { display: flex; justify-content: space-between; align-items: center; }

    .list-row { display: flex; align-items: center; gap: 12px; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
    .list-row:last-child { border-bottom: none; }
    .list-row-info { flex: 1; }
    .list-row-title { display: block; font-weight: 500; }
    .list-row-sub   { display: block; font-size: 12px; color: #999; }

    .income-icon  { color: #4caf50; }
    .expense-icon { color: #f44336; }
    .amount-income  { color: #4caf50; font-weight: 600; }
    .amount-expense { color: #f44336; font-weight: 600; }
    .amount-limit   { color: #1976d2; font-weight: 500; font-size: 13px; }

    .empty-msg { color: #999; font-size: 14px; padding: 12px 0; }
    .empty-msg a { color: #1976d2; }
  `]
})
export class DashboardComponent implements OnInit {
  private txService    = inject(TransactionService);
  private budgetService = inject(BudgetService);
  private notifService  = inject(NotificationService);

  loading      = signal(true);
  transactions = signal<Transaction[]>([]);
  budgets      = signal<Budget[]>([]);
  notifications = signal<Notification[]>([]);

  // Computed signals — recalculate automatically when transactions() changes
  totalIncome    = computed(() =>
    this.transactions().filter(t => t.type === 'INCOME').reduce((s, t) => s + t.amount, 0));
  totalExpenses  = computed(() =>
    this.transactions().filter(t => t.type === 'EXPENSE').reduce((s, t) => s + t.amount, 0));
  netBalance     = computed(() => this.totalIncome() - this.totalExpenses());
  recentTransactions = computed(() => this.transactions().slice(0, 5));
  unreadAlerts   = computed(() => this.notifications().filter(n => !n.read));

  ngOnInit(): void {
    // Load all data in parallel with forkJoin
    forkJoin({
      transactions:  this.txService.getAll(),
      budgets:       this.budgetService.getAll(),
      notifications: this.notifService.getUnread()
    }).subscribe({
      next: ({ transactions, budgets, notifications }) => {
        this.transactions.set(transactions);
        this.budgets.set(budgets);
        this.notifications.set(notifications);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
