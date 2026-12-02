
import { Routes } from '@angular/router';

import { BookingComponent } from
  './features/booking/booking.component';

import { LoginComponent } from
  './features/admin/login/login.component';

import { DashboardComponent } from
  './features/admin/dashboard/dashboard.component';

export const routes: Routes = [

  {
    path: '',
    component: BookingComponent,
    pathMatch: 'full'
  },

  {
    path: 'admin/login',
    component: LoginComponent
  },

  {
    path: 'admin/dashboard',
    component: DashboardComponent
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
