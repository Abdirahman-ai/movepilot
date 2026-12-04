
import { Injectable, computed, inject, signal } from '@angular/core';

import {
  HttpClient,
  HttpErrorResponse,
  HttpHeaders,
  HttpParams
} from '@angular/common/http';

import {
  Observable,
  catchError,
  switchMap,
  tap,
  throwError
} from 'rxjs';

import {
  AuthenticatedUser,
  CsrfResponse,
  LoginRequest,
  LoginResponse
} from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);

  private readonly baseUrl = '/api/auth';

  // Internal authentication state
  private readonly userState =
    signal<AuthenticatedUser | null>(null);

  // Read-only state exposed to components
  readonly currentUser = this.userState.asReadonly();

  readonly isAuthenticated = computed(
    () => this.currentUser() !== null
  );

  // Retrieve a fresh CSRF token
  getCsrfToken(): Observable<CsrfResponse> {

    return this.http.get<CsrfResponse>(
      `${this.baseUrl}/csrf`
    );
  }

  // Authenticate administrator
  login(
    credentials: LoginRequest
  ): Observable<AuthenticatedUser> {

    return this.getCsrfToken().pipe(

      switchMap(csrf => {

        const body = new HttpParams()
          .set('email', credentials.email.trim())
          .set('password', credentials.password);

        const headers = new HttpHeaders()
          .set(
            'Content-Type',
            'application/x-www-form-urlencoded'
          )
          .set(csrf.headerName, csrf.token);

        return this.http.post<LoginResponse>(
          `${this.baseUrl}/login`,
          body,
          { headers }
        );
      }),

      // Verify the authenticated session
      switchMap(() => this.getCurrentUser()),

      catchError(error => {

        this.userState.set(null);

        return throwError(() => error);
      })
    );
  }

  // Verify the current administrator session
  getCurrentUser(): Observable<AuthenticatedUser> {

    return this.http.get<AuthenticatedUser>(
      `${this.baseUrl}/me`
    ).pipe(

      tap(user => {
        this.userState.set(user);
      }),

      catchError((error: HttpErrorResponse) => {

        if (error.status === 401 ||
            error.status === 403) {

          this.userState.set(null);
        }

        return throwError(() => error);
      })
    );
  }

  // Terminate the administrator session
  logout(): Observable<void> {

    return this.getCsrfToken().pipe(

      switchMap(csrf => {

        const headers = new HttpHeaders()
          .set(csrf.headerName, csrf.token);

        return this.http.post<void>(
          `${this.baseUrl}/logout`,
          null,
          { headers }
        );
      }),

      tap(() => {
        this.userState.set(null);
      }),

      catchError((error: HttpErrorResponse) => {

        if (error.status === 401) {
          this.userState.set(null);
        }

        return throwError(() => error);
      })
    );
  }
}
