import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../../environments/environment';

/**
 * KeycloakService — wraps the keycloak-js library.
 *
 * What keycloak-js does:
 *   1. On init() — redirects to Keycloak login page if not authenticated
 *   2. After login — Keycloak redirects back with a JWT (access token)
 *   3. The token is stored in memory by keycloak-js
 *   4. getToken() returns the current token for HTTP calls
 *   5. Token expiry is handled automatically (silent refresh via iframe)
 *
 * Why a wrapper service instead of using keycloak-js directly?
 *   - Centralises all Keycloak logic in one place
 *   - Makes it easy to mock in tests
 *   - Hides the keycloak-js API surface from the rest of the app
 *
 * @Injectable({ providedIn: 'root' })
 *   Makes this a singleton — one instance shared across the whole app.
 *   The same Keycloak session is available everywhere.
 */
@Injectable({ providedIn: 'root' })
export class KeycloakService {

  // The raw keycloak-js instance
  private keycloak: Keycloak;

  constructor() {
    this.keycloak = new Keycloak({
      url:      environment.keycloak.url,
      realm:    environment.keycloak.realm,
      clientId: environment.keycloak.clientId
    });
  }

  /**
   * Called once in app.config.ts via APP_INITIALIZER.
   * The app does NOT render until this Promise resolves — ensuring the user
   * is authenticated before any component mounts.
   *
   * onLoad: 'login-required'
   *   → redirect to Keycloak login if not already logged in.
   *   Alternative: 'check-sso' → load the app even if not logged in
   *   (you'd then guard routes individually). We use login-required
   *   because FinTrack has no public pages.
   *
   * silentCheckSsoRedirectUri
   *   → an iframe that silently checks/refreshes the session in the background
   *   without a visible redirect. The HTML file must be served by our frontend.
   */
  async init(): Promise<boolean> {
    return this.keycloak.init({
      onLoad: 'login-required',
      silentCheckSsoRedirectUri: window.location.origin + '/assets/silent-check-sso.html',
      pkceMethod: 'S256'   // PKCE = Proof Key for Code Exchange, required for public clients
    });
  }

  /**
   * Returns the current access token string.
   * Used by the AuthInterceptor to attach "Authorization: Bearer <token>"
   * to every outgoing HTTP request.
   */
  getToken(): string {
    return this.keycloak.token ?? '';
  }

  /**
   * Returns a Promise that resolves with a valid (non-expired) token.
   * updateToken(30) means: if the token expires in less than 30 seconds,
   * refresh it first, then return the new token.
   */
  async getValidToken(): Promise<string> {
    await this.keycloak.updateToken(30);
    return this.keycloak.token ?? '';
  }

  /** Display name of the logged-in user */
  getUsername(): string {
    return this.keycloak.tokenParsed?.['preferred_username'] ?? '';
  }

  /** Full name from the JWT claims */
  getFullName(): string {
    const t = this.keycloak.tokenParsed;
    return `${t?.['given_name'] ?? ''} ${t?.['family_name'] ?? ''}`.trim();
  }

  /** Email from the JWT claims */
  getEmail(): string {
    return this.keycloak.tokenParsed?.['email'] ?? '';
  }

  /** Whether the user has a specific Keycloak realm role */
  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  /** Redirect to Keycloak logout page, then back to our app */
  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
