
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

interface Receipt {
  id: string;
  status: string;
}

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './booking.component.html'
})
export class BookingComponent {

  form = {
    pickup: '',
    destination: '',
    movingDate: '',
    truckSize: '',
    name: '',
    email: '',
    phone: '',
    notes: ''
  };

  sizes = [
    '10 ft',
    '15 ft',
    '20 ft',
    '26 ft',
    'Not sure'
  ];

  today = new Date().toLocaleDateString('en-CA');

  busy = false;
  error = '';
  receipt: Receipt | null = null;

  constructor(private http: HttpClient) {}

  submit(): void {

    if (this.busy) {
      return;
    }

    this.busy = true;
    this.error = '';

    this.http.post<Receipt>(
      '/api/bookings',
      this.form
    ).subscribe({

      next: response => {
        this.receipt = response;
        this.busy = false;
      },

      error: error => {
        this.error = error.status === 400
          ? 'Please check your details and moving date.'
          : 'Unable to submit your request. Please try again.';

        this.busy = false;
      }
    });
  }
}
