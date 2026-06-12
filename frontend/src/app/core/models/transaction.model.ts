export type TransactionType = 'INCOME' | 'EXPENSE';

export interface Transaction {
  id:          string;
  userId:      string;
  amount:      number;
  type:        TransactionType;
  category:    string;
  description: string | null;
  date:        string;       // ISO date string "YYYY-MM-DD"
  createdAt:   string;
  updatedAt:   string;
}

export interface CreateTransactionRequest {
  amount:      number;
  type:        TransactionType;
  category:    string;
  description?: string;
  date:        string;
}

export interface UpdateTransactionRequest {
  amount?:      number;
  type?:        TransactionType;
  category?:    string;
  description?: string;
  date?:        string;
}
