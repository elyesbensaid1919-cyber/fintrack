import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

/**
 * App routes — lazy-loaded for performance.
 *
 * Lazy loading means the component's JavaScript bundle is NOT downloaded
 * until the user actually navigates to that route.
 * Result: faster initial page load, smaller initial bundle.
 *
 * loadComponent(() => import('...').then(m => m.Component))
 *   This is the Angular 17 standalone lazy-load syntax.
 *   No NgModule needed — just import the component directly.
 */
export const routes: Routes = [
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },
  {
    path: 'dashboard',
    loadComponent: () =>
      import('./features/dashboard/dashboard.component')
        .then(m => m.DashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'transactions',
    loadComponent: () =>
      import('./features/transactions/transactions.component')
        .then(m => m.TransactionsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'budgets',
    loadComponent: () =>
      import('./features/budgets/budgets.component')
        .then(m => m.BudgetsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'notifications',
    loadComponent: () =>
      import('./features/notifications/notifications.component')
        .then(m => m.NotificationsComponent),
    canActivate: [authGuard]
  },
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
