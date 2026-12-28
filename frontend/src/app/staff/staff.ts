import { SlicePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { BookingApi, Reservation } from '../booking-api';
import { todayInRestaurant } from '../today';

/** The day view for staff: every reservation of one day. */
@Component({
  selector: 'app-staff',
  imports: [FormsModule, SlicePipe],
  templateUrl: './staff.html',
  styleUrl: './staff.css',
})
export class Staff implements OnInit {
  private readonly api = inject(BookingApi);
  private request?: Subscription;

  protected date = todayInRestaurant();

  /** Null until the backend answers. */
  protected readonly reservations = signal<Reservation[] | null>(null);
  protected readonly failed = signal(false);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    // Without this, a slow answer for the previous date could replace the current one.
    this.request?.unsubscribe();
    this.reservations.set(null);
    this.failed.set(false);

    if (!this.date) {
      return; // The date input was cleared
    }
    this.request = this.api.findReservationsOfDay(this.date).subscribe({
      next: (reservations) => this.reservations.set(reservations),
      error: () => this.failed.set(true),
    });
  }
}
