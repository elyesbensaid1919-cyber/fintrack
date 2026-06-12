import { Injectable, inject }   from '@angular/core';
import { HttpClient }            from '@angular/common/http';
import { Observable }            from 'rxjs';
import { environment }           from '../../../environments/environment';
import {
  Transaction,
  CreateTransactionRequest,
  UpdateTransactionRequest
} from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private http = inject(HttpClient);
  private base = `${environment.apiUrl}/transactions`;

  getAll(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(this.base);
  }

  getOne(id: string): Observable<Transaction> {
    return this.http.get<Transaction>(`${this.base}/${id}`);
  }

  create(payload: CreateTransactionRequest): Observable<Transaction> {
    return this.http.post<Transaction>(this.base, payload);
  }

  update(id: string, payload: UpdateTransactionRequest): Observable<Transaction> {
    return this.http.put<Transaction>(`${this.base}/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
