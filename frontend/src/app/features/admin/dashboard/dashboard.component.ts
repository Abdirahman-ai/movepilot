import {
  Component,
  inject,
  signal
} from '@angular/core';

import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthService } from
  '../../../core/services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly currentUser = this.authService.currentUser;

  readonly loggingOut = signal(false);
  readonly errorMessage = signal('');

  logout(): void {
    if (this.loggingOut()) {
      return;
    }

    this.loggingOut.set(true);
    this.errorMessage.set('');

    this.authService.logout()
      .pipe(
        finalize(() => this.loggingOut.set(false))
      )
      .subscribe({
        next: () => {
          void this.router.navigate(
            ['/admin/login'],
            { replaceUrl: true }
          );
        },

        error: (error) => {
          if (error.status === 401) {
            return;
          }

          this.errorMessage.set(
            'Unable to sign out. Please try again.'
          );
        }
      });
  }
}