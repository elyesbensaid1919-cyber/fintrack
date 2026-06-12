import { ApplicationConfig, APP_INITIALIZER } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { provideHttpClient, withInterceptors }      from '@angular/common/http';
import { provideAnimations }                        from '@angular/platform-browser/animations';
import { routes }          from './app.routes';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { KeycloakService } from './core/services/keycloak.service';

/**
 * app.config.ts — the Angular 17+ replacement for AppModule.
 *
 * In Angular 17+ (standalone components), you don't have an NgModule.
 * Instead, this file provides all global dependencies and runs
 * app-wide initialisation before the first component renders.
 *
 * APP_INITIALIZER:
 *   A special Angular token. Functions registered here run before
 *   the app renders. We use it to run Keycloak.init(), which redirects
 *   to the login page if the user isn't authenticated yet.
 *   The app "waits" for the initialiser to complete — no component
 *   renders until the user is logged in.
 *
 * provideHttpClient(withInterceptors([authInterceptor])):
 *   Registers the HTTP client globally and attaches our interceptor.
 *   Every HTTP call in every service now automatically gets the JWT header.
 */
export const appConfig: ApplicationConfig = {
  providers: [

    provideRouter(routes, withComponentInputBinding()),

    provideAnimations(),

    // HTTP client with our JWT interceptor attached
    provideHttpClient(withInterceptors([authInterceptor])),

    // Run Keycloak.init() before the app renders
    {
      provide: APP_INITIALIZER,
      useFactory: (keycloak: KeycloakService) => () => keycloak.init(),
      deps: [KeycloakService],
      multi: true   // multi: true = multiple APP_INITIALIZER providers can coexist
    }
  ]
};
