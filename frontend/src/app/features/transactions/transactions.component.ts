import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe, NgFor, NgIf, NgClass } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatTableModule }    from '@angular/material/table';
import { MatButtonModule }   from '@angular/material/button';
import { MatIconModule }     from '@angular/material/icon';
import { MatCardModule }     from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule }    from '@angular/material/input';
import { MatSelectModule }   from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatChipsModule }    from '@angular/material/chips';
import { TransactionService }  from '../../core/services/transaction.service';
import { Transaction, CreateTransactionRequest } from '../../core/models/transaction.model';

const CATEGORIES = ['Food', 'Salary', 'Rent', 'Transport', 'Entertainment',
                    'Health', 'Shopping', 'Utilities', 'Coffee', 'Other'];

@Component({
  selector: 'app-transactions',
  standalone: true,
  imports: [
    NgIf, NgFor, NgClass, CurrencyPipe, DatePipe,
    ReactiveFormsModule,
    MatTableModule, MatButtonModule, MatIconModule, MatCardModule,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatDatepickerModule, MatNativeDateModule,
    MatProgressSpinnerModule, MatSnackBarModule, MatChipsModule
  ],
  template: `
    <div class="page-container">
      <h1 class="page-title">Transactions</h1>

      <!-- ── Add transaction form ── -->
      <mat-card class="form-card">
        <mat-card-header><mat-card-title>New Transaction</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="submit()" class="tx-form">

            <mat-form-field appearance="outline">
              <mat-label>Type</mat-label>
              <mat-select formControlName="type">
                <mat-option value="INCOME">Income</mat-option>
                <mat-option value="EXPENSE">Expense</mat-option>
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Amount</mat-label>
              <input matInput type="number" min="0.01" step="0.01" formControlName="amount">
              <span matPrefix>$&nbsp;</span>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Category</mat-label>
              <mat-select formControlName="category">
                @for (c of categories; track c) {
                  <mat-option [value]="c">{{ c }}</mat-option>
                }
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Date</mat-label>
              <input matInput [matDatepicker]="picker" formControlName="date">
              <mat-datepicker-toggle matIconSuffix [for]="picker"/>
              <mat-datepicker #picker/>
            </mat-form-field>

            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Description (optional)</mat-label>
              <input matInput formControlName="description">
            </mat-form-field>

            <button mat-raised-button color="primary" type="submit"
                    [disabled]="form.invalid || saving()">
              @if (saving()) { <mat-spinner diameter="20"/> }
              @else { Add Transaction }
            </button>

          </form>
        </mat-card-content>
      </mat-card>

      <!-- ── Transactions table ── -->
      @if (loading()) {
        <div class="spinner-center"><mat-spinner diameter="48"/></div>
      } @else {
        <mat-card>
          <mat-card-content>
            <table mat-table [dataSource]="transactions()" class="full-width">

              <ng-container matColumnDef="type">
                <th mat-header-cell *matHeaderCellDef>Type</th>
                <td mat-cell *matCellDef="let t">
                  <mat-chip [class]="t.type === 'INCOME' ? 'chip-income' : 'chip-expense'">
                    {{ t.type }}
                  </mat-chip>
                </td>
              </ng-container>

              <ng-container matColumnDef="amount">
                <th mat-header-cell *matHeaderCellDef>Amount</th>
                <td mat-cell *matCellDef="let t"
                    [class]="t.type === 'INCOME' ? 'amount-income' : 'amount-expense'">
                  {{ t.type === 'INCOME' ? '+' : '-' }}{{ t.amount | currency }}
                </td>
              </ng-container>

              <ng-container matColumnDef="category">
                <th mat-header-cell *matHeaderCellDef>Category</th>
                <td mat-cell *matCellDef="let t">{{ t.category }}</td>
              </ng-container>

              <ng-container matColumnDef="description">
                <th mat-header-cell *matHeaderCellDef>Description</th>
                <td mat-cell *matCellDef="let t">{{ t.description || '—' }}</td>
              </ng-container>

              <ng-container matColumnDef="date">
                <th mat-header-cell *matHeaderCellDef>Date</th>
                <td mat-cell *matCellDef="let t">{{ t.date | date:'mediumDate' }}</td>
              </ng-container>

              <ng-container matColumnDef="actions">
                <th mat-header-cell *matHeaderCellDef></th>
                <td mat-cell *matCellDef="let t">
                  <button mat-icon-button color="warn" (click)="delete(t.id)"
                          aria-label="Delete transaction">
                    <mat-icon>delete</mat-icon>
                  </button>
                </td>
              </ng-container>

              <tr mat-header-row *matHeaderRowDef="columns"></tr>
              <tr mat-row *matRowDef="let row; columns: columns;"></tr>
            </table>

            @if (transactions().length === 0) {
              <p class="empty-msg">No transactions yet. Add your first one above.</p>
            }
          </mat-card-content>
        </mat-card>
      }
    </div>
  `,
  styles: [`
    .page-container { padding: 24px; max-width: 1000px; margin: 0 auto; }
    .page-title { font-size: 24px; font-weight: 500; margin-bottom: 24px; color: #1e2a38; }
    .form-card { margin-bottom: 24px; }
    .tx-form {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr 1fr;
      gap: 12px;
      align-items: start;
      padding-top: 8px;
    }
    @media (max-width: 768px) { .tx-form { grid-template-columns: 1fr 1fr; } }
    .full-width { grid-column: 1 / -1; }
    .spinner-center { display: flex; justify-content: center; padding: 48px; }
    .full-width.table { width: 100%; }
    table { width: 100%; }
    .amount-income  { color: #4caf50; font-weight: 600; }
    .amount-expense { color: #f44336; font-weight: 600; }
    .empty-msg { text-align: center; color: #999; padding: 24px; }
    ::ng-deep .chip-income  .mdc-evolution-chip__text-label { color: #4caf50; }
    ::ng-deep .chip-expense .mdc-evolution-chip__text-label { color: #f44336; }
  `]
})
export class TransactionsComponent implements OnInit {
  private txService = inject(TransactionService);
  private snackbar  = inject(MatSnackBar);
  private fb        = inject(FormBuilder);

  categories = CATEGORIES;
  columns    = ['type', 'amount', 'category', 'description', 'date', 'actions'];

  loading  = signal(true);
  saving   = signal(false);
  transactions = signal<Transaction[]>([]);

  form: FormGroup = this.fb.group({
    type:        ['EXPENSE', Validators.required],
    amount:      [null, [Validators.required, Validators.min(0.01)]],
    category:    ['Food', Validators.required],
    date:        [new Date(), Validators.required],
    description: ['']
  });

  ngOnInit(): void {
    this.loadTransactions();
  }

  private loadTransactions(): void {
    this.loading.set(true);
    this.txService.getAll().subscribe({
      next: list => { this.transactions.set(list); this.loading.set(false); },
      error: ()   => this.loading.set(false)
    });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);

    const raw = this.form.value;
    const payload: CreateTransactionRequest = {
      type:        raw.type,
      amount:      Number(raw.amount),
      category:    raw.category,
      date:        this.formatDate(raw.date),
      description: raw.description || undefined
    };

    this.txService.create(payload).subscribe({
      next: tx => {
        this.transactions.update(list => [tx, ...list]);
        this.form.patchValue({ amount: null, description: '' });
        this.saving.set(false);
        this.snackbar.open('Transaction added!', 'OK', { duration: 3000 });
      },
      error: () => {
        this.saving.set(false);
        this.snackbar.open('Failed to add transaction', 'Dismiss', { duration: 3000 });
      }
    });
  }

  delete(id: string): void {
    if (!confirm('Delete this transaction?')) return;
    this.txService.delete(id).subscribe({
      next: () => {
        this.transactions.update(list => list.filter(t => t.id !== id));
        this.snackbar.open('Transaction deleted', 'OK', { duration: 2000 });
      },
      error: () => this.snackbar.open('Failed to delete', 'Dismiss', { duration: 3000 })
    });
  }

  private formatDate(d: Date): string {
    // Format as YYYY-MM-DD for the backend
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
  }
}
