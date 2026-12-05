import { TestBed } from '@angular/core/testing';

import {
  HttpErrorResponse,
  HttpParams,
  provideHttpClient
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import { AuthService } from './auth.service';

import {
  AuthenticatedUser,
  CsrfResponse,
  LoginRequest
} from '../models/auth.model';

describe('AuthService', () => {

  let service: AuthService;
  let httpTesting: HttpTestingController;

  const mockUser: AuthenticatedUser = {
    email: 'admin@movepilot.com',
    roles: ['ROLE_ADMIN']
  };

  const mockCredentials: LoginRequest = {
    email: 'admin@movepilot.com',
    password: 'fictional-test-password'
  };

  const mockCsrf: CsrfResponse = {
    token: 'mock-csrf-token',
    headerName: 'X-CSRF-TOKEN',
    parameterName: '_csrf'
  };

  // Configure a fresh testing environment before each test
  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(AuthService);

    httpTesting = TestBed.inject(
      HttpTestingController
    );
  });

  // Verify that no unexpected HTTP requests remain
  afterEach(() => {
    httpTesting.verify();
  });

  // Helper to establish an authenticated local state
  function authenticateUser(): void {

    service.getCurrentUser().subscribe();

    const request = httpTesting.expectOne(
      '/api/auth/me'
    );

    expect(request.request.method).toBe('GET');

    request.flush(mockUser);
  }

  // ==========================================
  // Initialization
  // ==========================================

  it('should create the authentication service', () => {

    expect(service).toBeTruthy();
  });

  it('should initially be unauthenticated', () => {

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();
  });

  // ==========================================
  // CSRF Token
  // ==========================================

  it('should retrieve the CSRF token', () => {

    let result: CsrfResponse | undefined;

    service.getCsrfToken().subscribe(response => {
      result = response;
    });

    const request = httpTesting.expectOne(
      '/api/auth/csrf'
    );

    expect(request.request.method).toBe('GET');

    request.flush(mockCsrf);

    expect(result).toEqual(mockCsrf);
  });

  // ==========================================
  // Login
  // ==========================================

  it('should login successfully and retrieve the authenticated user', () => {

    let result: AuthenticatedUser | undefined;

    service.login(mockCredentials)
      .subscribe(user => {
        result = user;
      });

    const loginRequest = httpTesting.expectOne(
      '/api/auth/login'
    );

    expect(loginRequest.request.method)
      .toBe('POST');

    expect(
      loginRequest.request.headers.get('Content-Type')
    ).toBe('application/x-www-form-urlencoded');

    const body = loginRequest.request.body as HttpParams;

    expect(body.get('email'))
      .toBe(mockCredentials.email);

    expect(body.get('password'))
      .toBe(mockCredentials.password);

    loginRequest.flush({
      message: 'Login successful'
    });

    const userRequest = httpTesting.expectOne(
      '/api/auth/me'
    );

    expect(userRequest.request.method).toBe('GET');

    userRequest.flush(mockUser);

    expect(result).toEqual(mockUser);

    expect(service.currentUser())
      .toEqual(mockUser);

    expect(service.isAuthenticated())
      .toBeTrue();
  });

  it('should trim whitespace from the login email', () => {

    service.login({
      email: '  admin@movepilot.com  ',
      password: mockCredentials.password
    }).subscribe();

    const loginRequest = httpTesting.expectOne(
      '/api/auth/login'
    );

    const body = loginRequest.request.body as HttpParams;

    expect(body.get('email'))
      .toBe('admin@movepilot.com');

    expect(body.get('password'))
      .toBe(mockCredentials.password);

    loginRequest.flush({
      message: 'Login successful'
    });

    httpTesting.expectOne('/api/auth/me')
      .flush(mockUser);
  });

  it('should reject invalid login credentials', () => {

    let receivedError: HttpErrorResponse | undefined;

    service.login(mockCredentials).subscribe({

      next: () => {
        fail('Expected login to fail');
      },

      error: error => {
        receivedError = error;
      }
    });

    const request = httpTesting.expectOne(
      '/api/auth/login'
    );

    request.flush(
      { message: 'Invalid credentials' },
      {
        status: 401,
        statusText: 'Unauthorized'
      }
    );

    expect(receivedError?.status).toBe(401);

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();

    httpTesting.expectNone('/api/auth/me');
  });

  it('should clear authentication state when session verification fails after login', () => {

    authenticateUser();

    let receivedError: HttpErrorResponse | undefined;

    service.login(mockCredentials).subscribe({

      next: () => {
        fail('Expected session verification to fail');
      },

      error: error => {
        receivedError = error;
      }
    });

    httpTesting.expectOne('/api/auth/login')
      .flush({
        message: 'Login successful'
      });

    httpTesting.expectOne('/api/auth/me')
      .flush(
        { message: 'Unauthorized' },
        {
          status: 401,
          statusText: 'Unauthorized'
        }
      );

    expect(receivedError?.status).toBe(401);

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();
  });

  // ==========================================
  // Session Verification
  // ==========================================

  it('should restore an existing authenticated session', () => {

    expect(service.isAuthenticated()).toBeFalse();

    authenticateUser();

    expect(service.currentUser())
      .toEqual(mockUser);

    expect(service.isAuthenticated())
      .toBeTrue();
  });

  it('should clear authentication state on a 401 response', () => {

    authenticateUser();

    let receivedError: HttpErrorResponse | undefined;

    service.getCurrentUser().subscribe({

      next: () => {
        fail('Expected unauthorized response');
      },

      error: error => {
        receivedError = error;
      }
    });

    httpTesting.expectOne('/api/auth/me')
      .flush(
        { message: 'Unauthorized' },
        {
          status: 401,
          statusText: 'Unauthorized'
        }
      );

    expect(receivedError?.status).toBe(401);

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();
  });

  it('should clear authentication state on a 403 response', () => {

    authenticateUser();

    let receivedError: HttpErrorResponse | undefined;

    service.getCurrentUser().subscribe({

      next: () => {
        fail('Expected forbidden response');
      },

      error: error => {
        receivedError = error;
      }
    });

    httpTesting.expectOne('/api/auth/me')
      .flush(
        { message: 'Forbidden' },
        {
          status: 403,
          statusText: 'Forbidden'
        }
      );

    expect(receivedError?.status).toBe(403);

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();
  });

  it('should preserve the last known authentication state on a server error', () => {

    authenticateUser();

    let receivedError: HttpErrorResponse | undefined;

    service.getCurrentUser().subscribe({

      next: () => {
        fail('Expected server error');
      },

      error: error => {
        receivedError = error;
      }
    });

    httpTesting.expectOne('/api/auth/me')
      .flush(
        { message: 'Internal server error' },
        {
          status: 500,
          statusText: 'Internal Server Error'
        }
      );

    expect(receivedError?.status).toBe(500);

    expect(service.currentUser())
      .toEqual(mockUser);

    expect(service.isAuthenticated())
      .toBeTrue();
  });

  // ==========================================
  // Logout
  // ==========================================

  it('should logout successfully and clear authentication state', () => {

    authenticateUser();

    let completed = false;

    service.logout().subscribe({
      complete: () => {
        completed = true;
      }
    });

    const request = httpTesting.expectOne(
      '/api/auth/logout'
    );

    expect(request.request.method).toBe('POST');

    expect(request.request.body).toEqual({});

    request.flush(null, {
      status: 204,
      statusText: 'No Content'
    });

    expect(completed).toBeTrue();

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();
  });

  it('should preserve authentication state when logout fails', () => {

    authenticateUser();

    let receivedError: HttpErrorResponse | undefined;

    service.logout().subscribe({

      next: () => {
        fail('Expected logout to fail');
      },

      error: error => {
        receivedError = error;
      }
    });

    httpTesting.expectOne('/api/auth/logout')
      .flush(
        { message: 'Internal server error' },
        {
          status: 500,
          statusText: 'Internal Server Error'
        }
      );

    expect(receivedError?.status).toBe(500);

    expect(service.currentUser())
      .toEqual(mockUser);

    expect(service.isAuthenticated())
      .toBeTrue();
  });

  // ==========================================
  // Local Authentication State
  // ==========================================

  it('should clear local authentication state without making an HTTP request', () => {

    authenticateUser();

    expect(service.isAuthenticated()).toBeTrue();

    service.clearSession();

    expect(service.currentUser()).toBeNull();

    expect(service.isAuthenticated()).toBeFalse();

    httpTesting.expectNone('/api/auth/logout');

    httpTesting.expectNone('/api/auth/me');
  });
});