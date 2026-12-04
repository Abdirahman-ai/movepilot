import { Routes } from '@angular/router';

import { BookingComponent } from
  './features/booking/booking.component';

import { LoginComponent } from
  './features/admin/login/login.component';

import { DashboardComponent } from
  './features/admin/dashboard/dashboard.component';

import { authGuard } from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';

export const routes: Routes = [
  {
    path: '',
    component: BookingComponent
  },
  {
    path: 'admin/login',
    component: LoginComponent,
    canActivate: [guestGuard]
  },
  {
    path: 'admin/dashboard',
    component: DashboardComponent,
    canActivate: [authGuard]
  },
  {
    path: 'admin',
    redirectTo: 'admin/login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: ''
  }
];