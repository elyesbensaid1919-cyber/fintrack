import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig }            from './app/app.config';
import { AppComponent }         from './app/app.component';

/**
 * Application entry point.
 * bootstrapApplication() replaces the old platformBrowserDynamic().bootstrapModule().
 * It takes the root component and the application config (providers).
 */
bootstrapApplication(AppComponent, appConfig)
  .catch(err => console.error('Bootstrap error:', err));
