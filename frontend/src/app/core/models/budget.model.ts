export type BudgetPeriod = 'WEEKLY' | 'MONTHLY' | 'YEARLY';

export interface Budget {
  id:          string;
  userId:      string;
  category:    string;
  limitAmount: number;
  period:      BudgetPeriod;
  createdAt:   string;
  updatedAt:   string;
}

export interface CreateBudgetRequest {
  category:    string;
  limitAmount: number;
  period:      BudgetPeriod;
}

export interface UpdateBudgetRequest {
  limitAmount: number;
}
