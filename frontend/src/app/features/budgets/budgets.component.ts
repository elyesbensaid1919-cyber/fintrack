import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, NgFor, NgIf }         from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatCardModule }     from '@angular/material/card';
import { MatButtonModule }   from '@angular/material/button';
import { MatIconModule }     from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule }    from '@angular/material/input';
import { MatSelectModule }   from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { BudgetService }     from '../../core/services/budget.service';
import { Budget, CreateBudgetRequest } from '../../core/models/budget.model';

@Component({
  selector: 'app-budgets',
  standalone: true,
  imports: [
    NgIf, NgFor, CurrencyPipe, ReactiveFormsModule,
    MatCardModule, MatButtonModule, MatIconModule,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatProgressSpinnerModule, MatSnackBarModule
  ],
  template: `
    <div class="page-container">
      <h1 class="page-title">Budget Rules</h1>

      <!-- ── Create form ── -->
      <mat-card class="form-card">
        <mat-card-header><mat-card-title>New Budget Rule</mat-card-title></mat-card-header>
        <mat-card-content>
          <form [formGroup]="form" (ngSubmit)="submit()" class="budget-form">

            <mat-form-field appearance="outline">
              <mat-label>Category</mat-label>
              <mat-select formControlName="category">
                @for (c of categories; track c) {
                  <mat-option [value]="c">{{ c }}</mat-option>
                }
              </mat-select>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Limit Amount</mat-label>
              <input matInput type="number" min="0.01" step="0.01" formControlName="limitAmount">
              <span matPrefix>$&nbsp;</span>
            </mat-form-field>

            <mat-form-field appearance="outline">
              <mat-label>Period</mat-label>
              <mat-select formControlName="period">
                <mat-option value="WEEKLY">Weekly</mat-option>
                <mat-option value="MONTHLY">Monthly</mat-option>
                <mat-option value="YEARLY">Yearly</mat-option>
              </mat-select>
            </mat-form-field>

            <button mat-raised-button color="primary" type="submit"
                    [disabled]="form.invalid || saving()">
              @if (saving()) { <mat-spinner diameter="20"/> }
              @else { Add Rule }
            </button>

          </form>
        </mat-card-content>
      </mat-card>

      <!-- ── Budget list ── -->
      @if (loading()) {
        <div class="spinner-center"><mat-spinner diameter="48"/></div>
      } @else {
        <div class="budget-grid">
          @for (b of budgets(); track b.id) {
            <mat-card class="budget-card">
              <mat-card-content>
                <div class="budget-header">
                  <div class="budget-icon">
                    <mat-icon>pie_chart</mat-icon>
                  </div>
                  <div>
                    <div class="budget-category">{{ b.category }}</div>
                    <div class="budget-period">{{ b.period }}</div>
                  </div>
                  <button mat-icon-button color="warn" class="delete-btn"
                          (click)="delete(b.id)" aria-label="Delete">
                    <mat-icon>delete</mat-icon>
                  </button>
                </div>
                <div class="budget-limit">
                  Limit: <strong>{{ b.limitAmount | currency }}</strong>
                </div>
              </mat-card-content>
            </mat-card>
          } @empty {
            <div class="empty-state">
              <mat-icon>pie_chart_outline</mat-icon>
              <p>No budget rules yet. Add your first one above.</p>
            </div>
          }
        </div>
      }
    </div>
  `,
  styles: [`
    .page-container { padding: 24px; max-width: 900px; margin: 0 auto; }
    .page-title { font-size: 24px; font-weight: 500; margin-bottom: 24px; color: #1e2a38; }
    .form-card { margin-bottom: 24px; }
    .budget-form {
      display: grid;
      grid-template-columns: 1fr 1fr 1fr auto;
      gap: 12px;
      align-items: start;
      padding-top: 8px;
    }
    @media (max-width: 600px) { .budget-form { grid-template-columns: 1fr; } }
    .spinner-center { display: flex; justify-content: center; padding: 48px; }
    .budget-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
      gap: 16px;
    }
    .budget-card mat-card-content { padding: 16px; }
    .budget-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
    .budget-icon { background: #e3f2fd; border-radius: 50%; padding: 8px; }
    .budget-icon mat-icon { color: #1976d2; display: block; }
    .budget-category { font-size: 16px; font-weight: 600; }
    .budget-period   { font-size: 12px; color: #999; text-transform: uppercase; }
    .delete-btn { margin-left: auto; }
    .budget-limit { font-size: 14px; color: #555; padding: 8px 0 0; border-top: 1px solid #f0f0f0; }
    .empty-state { grid-column: 1/-1; text-align: center; color: #bbb; padding: 48px; }
    .empty-state mat-icon { font-size: 48px; width: 48px; height: 48px; }
  `]
})
export class BudgetsComponent implements OnInit {
  private budgetService = inject(BudgetService);
  private snackbar      = inject(MatSnackBar);
  private fb            = inject(FormBuilder);

  categories = ['Food','Rent','Transport','Entertainment','Health','Shopping','Utilities','Coffee','Other'];

  loading = signal(true);
  saving  = signal(false);
  budgets = signal<Budget[]>([]);

  form = this.fb.group({
    category:    ['Food', Validators.required],
    limitAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    period:      ['MONTHLY', Validators.required]
  });

  ngOnInit(): void {
    this.budgetService.getAll().subscribe({
      next: list => { this.budgets.set(list); this.loading.set(false); },
      error: ()   => this.loading.set(false)
    });
  }

  submit(): void {
    if (this.form.invalid) return;
    this.saving.set(true);
    const raw = this.form.value;
    const payload: CreateBudgetRequest = {
      category:    raw.category!,
      limitAmount: Number(raw.limitAmount),
      period:      raw.period as 'WEEKLY' | 'MONTHLY' | 'YEARLY'
    };
    this.budgetService.create(payload).subscribe({
      next: b => {
        this.budgets.update(list => [...list, b]);
        this.form.patchValue({ limitAmount: null });
        this.saving.set(false);
        this.snackbar.open('Budget rule added!', 'OK', { duration: 3000 });
      },
      error: err => {
        this.saving.set(false);
        const msg = err.status === 409 ? 'A rule for this category + period already exists.' : 'Failed to add rule.';
        this.snackbar.open(msg, 'Dismiss', { duration: 4000 });
      }
    });
  }

  delete(id: string): void {
    if (!confirm('Delete this budget rule?')) return;
    this.budgetService.delete(id).subscribe({
      next: () => {
        this.budgets.update(list => list.filter(b => b.id !== id));
        this.snackbar.open('Rule deleted', 'OK', { duration: 2000 });
      },
      error: () => this.snackbar.open('Failed to delete', 'Dismiss', { duration: 3000 })
    });
  }
}
