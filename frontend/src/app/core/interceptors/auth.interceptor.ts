import { HttpInterceptorFn } from '@angular/common/http';
import { inject }            from '@angular/core';
import { from, switchMap }   from 'rxjs';
import { KeycloakService }   from '../services/keycloak.service';

/**
 * authInterceptor — attaches "Authorization: Bearer <token>" to every
 * outgoing HTTP request automatically.
 *
 * Why an interceptor instead of adding the header in each service?
 *   DRY principle — every HTTP call in the whole app gets the header
 *   for free. No service needs to know about auth at all.
 *
 * Why getValidToken() instead of getToken()?
 *   getValidToken() silently refreshes the token if it expires in < 30s.
 *   getToken() might return an expired token. Using getValidToken() means
 *   long-running browser sessions stay authenticated automatically.
 *
 * Why from(promise).pipe(switchMap(...))?
 *   getValidToken() returns a Promise (async), but HttpInterceptorFn
 *   must return an Observable. from() converts Promise → Observable.
 *   switchMap() lets us make the HTTP call with the resolved token value.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const keycloak = inject(KeycloakService);

  return from(keycloak.getValidToken()).pipe(
    switchMap(token => {
      // Clone the request and add the Authorization header.
      // HTTP requests are immutable — we must clone to modify.
      const authReq = token
        ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
        : req;

      return next(authReq);
    })
  );
};
