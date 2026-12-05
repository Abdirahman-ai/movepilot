import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { routes } from './app.routes';

import { csrfInterceptor } from
  './core/interceptors/csrf.interceptor';

import { sessionInterceptor } from
  './core/interceptors/session.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),

    provideHttpClient(
      withInterceptors([
        sessionInterceptor,
        csrfInterceptor
      ])
    )
  ]
};