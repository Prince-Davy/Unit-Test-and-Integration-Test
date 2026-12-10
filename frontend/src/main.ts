import {bootstrapApplication} from '@angular/platform-browser';
import {AppComponent} from './app.component';
import {initializeAuth} from './auth';

initializeAuth().then(() => bootstrapApplication(AppComponent)).catch(() => {
  const root = document.querySelector('app-root');
  if (root) root.textContent = 'Could not start the application. Check the local Keycloak service and reload.';
});
