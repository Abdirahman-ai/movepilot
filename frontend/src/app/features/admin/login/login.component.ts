
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main>
      <div class="panel">
        <h2>Administrator Login</h2>

        <p>Administrator authentication is coming soon.</p>

        <a routerLink="/" class="cta">
          Back to MovePilot
        </a>
      </div>
    </main>
  `
})
export class LoginComponent {}
