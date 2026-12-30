import { DatePipe, SlicePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { BookingApi } from '../booking-api';

/** Asks for the customer's details and books the time chosen on the search page. */
@Component({
  selector: 'app-book',
  imports: [DatePipe, FormsModule, RouterLink, SlicePipe],
  templateUrl: './book.html',
  styleUrl: './book.css',
})
export class Book {
  private readonly api = inject(BookingApi);
  private readonly router = inject(Router);

  // The router fills these from the URL: /book?date=2027-01-15&partySize=3&startTime=20:00:00
  readonly date = input<string>();
  readonly partySize = input<string>();
  readonly startTime = input<string>();

  protected customerName = '';
  protected customerEmail = '';
  protected customerPhone = '';

  protected readonly sending = signal(false);
  protected readonly errorMessage = signal('');

  protected book(date: string, partySize: string, startTime: string): void {
    this.sending.set(true);
    this.errorMessage.set('');

    this.api
      .createReservation({
        customerName: this.customerName,
        customerEmail: this.customerEmail,
        customerPhone: this.customerPhone || null,
        partySize: Number(partySize),
        date,
        startTime,
      })
      .subscribe({
        next: (reservation) => this.router.navigate(['/reservations', reservation.code]),
        error: (error: HttpErrorResponse) => {
          this.errorMessage.set(messageFor(error));
          this.sending.set(false);
        },
      });
  }
}

function messageFor(error: HttpErrorResponse): string {
  switch (error.status) {
    case 409: // A booking rule is broken. The backend explains which one.
      return error.error.detail;
    case 400:
      return 'Please check your details.';
    default:
      return 'We could not book your table. Please try again.';
  }
}
