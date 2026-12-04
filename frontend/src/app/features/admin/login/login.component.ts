
import { Component, inject, signal } from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  Router,
  RouterLink
} from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {

  private readonly formBuilder = inject(FormBuilder);

  private readonly authService = inject(AuthService);

  private readonly router = inject(Router);

  readonly loading = signal(false);

  readonly errorMessage = signal('');

  readonly showPassword = signal(false);

  readonly loginForm = this.formBuilder.nonNullable.group({

    email: [
      '',
      [
        Validators.required,
        Validators.email,
        Validators.maxLength(255)
      ]
    ],

    password: [
      '',
      Validators.required
    ]

  });

  togglePasswordVisibility(): void {

    this.showPassword.update(visible => !visible);
  }

  submit(): void {

    if (this.loading()) {
      return;
    }

    if (this.loginForm.invalid) {

      this.loginForm.markAllAsTouched();

      return;
    }

    this.loading.set(true);

    this.errorMessage.set('');

    const credentials = this.loginForm.getRawValue();

    this.authService.login(credentials)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({

        next: () => {

          this.loginForm.controls.password.reset();

          void this.router.navigate(['/admin/dashboard']);
        },

        error: (error: HttpErrorResponse) => {

          this.loginForm.controls.password.reset();

          switch (error.status) {

            case 401:
              this.errorMessage.set(
                'Invalid email or password. Please try again.'
              );
              break;

            case 403:
              this.errorMessage.set(
                'Your request could not be authorized. Please try again.'
              );
              break;

            case 0:
              this.errorMessage.set(
                'Unable to connect to the server. Check your connection and try again.'
              );
              break;

            case 429:
              this.errorMessage.set(
                'Too many login attempts. Please try again later.'
              );
              break;

            default:
              this.errorMessage.set(
                'Something went wrong. Please try again.'
              );
          }
        }
      });
  }
}
