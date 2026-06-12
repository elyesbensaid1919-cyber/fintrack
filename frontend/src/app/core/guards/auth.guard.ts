import { inject }       from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { KeycloakService } from '../services/keycloak.service';

/**
 * authGuard — protects routes that require authentication.
 *
 * Because we use login-required in KeycloakService.init(), the user
 * is always authenticated by the time routes are evaluated. This guard
 * exists as a safety net and to support role-based route protection.
 *
 * Usage in routes:
 *   { path: 'admin', component: AdminComponent, canActivate: [authGuard] }
 *
 * For role-based:
 *   canActivate: [() => roleGuard('ROLE_ADMIN')]
 *
 * Why a function instead of a class?
 *   Angular 17+ recommends functional guards over class-based guards.
 *   They're simpler — no need to implement an interface or create a service.
 */
export const authGuard: CanActivateFn = () => {
  const keycloak = inject(KeycloakService);
  const token = keycloak.getToken();

  if (!token) {
    // Token missing — Keycloak.init() should have handled this,
    // but as a fallback, trigger login
    keycloak.logout();
    return false;
  }
  return true;
};

/** Role-based guard factory */
export const roleGuard = (role: string): CanActivateFn => () => {
  return inject(KeycloakService).hasRole(role);
};
