import { Routes } from '@angular/router';
import { App } from './app';
import { CallbackComponent } from './auth/callback.component';

export const routes: Routes = [
  { path: '', component: App },
  { path: 'auth/callback', component: CallbackComponent }
];
