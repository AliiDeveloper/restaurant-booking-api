import { DatePipe, SlicePipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BookingApi, Reservation } from '../booking-api';
import { TableShape } from '../table-shape/table-shape';

/** Shows a reservation. It asks the backend for it, so the page can be reloaded. */
@Component({
  selector: 'app-confirmation',
  imports: [DatePipe, RouterLink, SlicePipe, TableShape],
  templateUrl: './confirmation.html',
  styleUrl: './confirmation.css',
})
export class Confirmation implements OnInit {
  private readonly api = inject(BookingApi);

  /** The router fills it from the URL: /reservations/3f2b8c1e-… */
  readonly code = input.required<string>();

  protected readonly reservation = signal<Reservation | null>(null);
  protected readonly failed = signal(false);

  ngOnInit(): void {
    this.api.findReservation(this.code()).subscribe({
      next: (reservation) => this.reservation.set(reservation),
      error: () => this.failed.set(true),
    });
  }
}
