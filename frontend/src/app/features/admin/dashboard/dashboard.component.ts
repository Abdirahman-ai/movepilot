
import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [RouterLink],
  template: `
    <main>
      <div class="panel">
        <h2>Administrator Dashboard</h2>

        <p>The booking management dashboard is coming soon.</p>

        <a routerLink="/admin/login" class="cta">
          Back to Login
        </a>
      </div>
    </main>
  `
})
export class DashboardComponent {}
