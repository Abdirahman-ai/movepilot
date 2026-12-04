
import {
  Injectable,
  computed,
  inject,
  signal
} from '@angular/core';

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

  private readonly userState =
    signal<AuthenticatedUser | null>(null);

  readonly currentUser = this.userState.asReadonly();

  readonly isAuthenticated = computed(
    () => this.currentUser() !== null
  );

  // Retrieve CSRF token when explicitly needed
  getCsrfToken(): Observable<CsrfResponse> {

    return this.http.get<CsrfResponse>(
      `${this.baseUrl}/csrf`
    );
  }

  // Authenticate administrator
  login(
    credentials: LoginRequest
  ): Observable<AuthenticatedUser> {

    const body = new HttpParams()
      .set('email', credentials.email.trim())
      .set('password', credentials.password);

    const headers = new HttpHeaders()
      .set(
        'Content-Type',
        'application/x-www-form-urlencoded'
      );

    // CSRF token is attached by the interceptor
    return this.http.post<LoginResponse>(
      `${this.baseUrl}/login`,
      body,
      { headers }
    ).pipe(

      switchMap(() => this.getCurrentUser()),

      catchError(error => {

        this.userState.set(null);

        return throwError(() => error);
      })
    );
  }

  // Verify the authenticated session
  getCurrentUser(): Observable<AuthenticatedUser> {

    return this.http.get<AuthenticatedUser>(
      `${this.baseUrl}/me`
    ).pipe(

      tap(user => {
        this.userState.set(user);
      }),

      catchError((error: HttpErrorResponse) => {

        if (
          error.status === 401 ||
          error.status === 403
        ) {
          this.userState.set(null);
        }

        return throwError(() => error);
      })
    );
  }

  // Terminate the authenticated session
  logout(): Observable<void> {

    // CSRF token is attached by the interceptor
    return this.http.post<void>(
      `${this.baseUrl}/logout`,
      null
    ).pipe(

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
