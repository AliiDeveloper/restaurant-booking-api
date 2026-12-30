import { SlicePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subscription, forkJoin } from 'rxjs';
import { BookingApi, DiningTable, Reservation } from '../booking-api';
import { StaffSession } from '../login/staff-session';
import { TableShape } from '../table-shape/table-shape';
import { nowInRestaurant, todayInRestaurant } from '../today';
import { tableStates } from './table-state';

const ONE_MINUTE = 60_000;

/** The day view for staff: the tables right now and every reservation of one day. */
@Component({
  selector: 'app-staff',
  imports: [FormsModule, SlicePipe, TableShape],
  templateUrl: './staff.html',
  styleUrl: './staff.css',
})
export class Staff implements OnInit, OnDestroy {
  private readonly api = inject(BookingApi);
  private readonly session = inject(StaffSession);
  private readonly router = inject(Router);
  private request?: Subscription;
  private timer?: ReturnType<typeof setInterval>;

  protected date = todayInRestaurant();

  /** Null until the backend answers. */
  protected readonly reservations = signal<Reservation[] | null>(null);
  protected readonly failed = signal(false);

  /** The code of the reservation being cancelled, if any. */
  protected readonly cancelling = signal<string | null>(null);
  protected readonly cancelError = signal('');

  private readonly shownDate = signal('');
  private readonly tables = signal<DiningTable[]>([]);
  private readonly now = signal({ date: todayInRestaurant(), time: nowInRestaurant() });

  /** Null when another day is shown: "free now" only makes sense today. */
  protected readonly states = computed(() => {
    const list = this.reservations();
    const now = this.now();
    return list && this.shownDate() === now.date
      ? tableStates(this.tables(), list, now.time)
      : null;
  });

  ngOnInit(): void {
    this.load();
    // New bookings arrive and tables become free while the page stays open.
    this.timer = setInterval(() => this.refresh(), ONE_MINUTE);
  }

  ngOnDestroy(): void {
    clearInterval(this.timer);
    this.request?.unsubscribe();
  }

  protected logOut(): void {
    this.session.authorization.set(null);
    this.router.navigate(['/login']);
  }

  /** Shows another day, starting from an empty page. */
  protected load(): void {
    this.reservations.set(null);
    this.failed.set(false);
    this.cancelError.set('');
    this.refresh();
  }

  protected cancel(reservation: Reservation): void {
    if (!confirm(`Cancel the reservation of ${reservation.customerName}?`)) {
      return;
    }
    this.cancelling.set(reservation.code);
    this.cancelError.set('');

    this.api.cancelReservation(reservation.code).subscribe({
      next: () => {
        this.cancelling.set(null);
        this.refresh();
      },
      error: (error: HttpErrorResponse) => {
        this.cancelling.set(null);
        // 409: too late to cancel. The backend explains it.
        this.cancelError.set(
          error.status === 409
            ? error.error.detail
            : 'We could not cancel the reservation. Please try again.',
        );
      },
    });
  }

  /** Only a reservation that has not started can be cancelled. The backend checks the 2 hours. */
  protected hasStarted(reservation: Reservation): boolean {
    const { date, time } = this.now();
    return `${reservation.date} ${reservation.startTime}` <= `${date} ${time}`;
  }

  /** Asks for the data again and keeps the old one on screen until the new one arrives. */
  private refresh(): void {
    // Without this, a slow answer for the previous date could replace the current one.
    this.request?.unsubscribe();

    const date = this.date;
    if (!date) {
      return; // The date input was cleared
    }
    // forkJoin waits for both answers, so tables and reservations always match.
    this.request = forkJoin({
      tables: this.api.findTables(),
      reservations: this.api.findReservationsOfDay(date),
    }).subscribe({
      next: ({ tables, reservations }) => {
        this.now.set({ date: todayInRestaurant(), time: nowInRestaurant() });
        this.shownDate.set(date);
        this.tables.set(tables);
        this.reservations.set(reservations);
        this.failed.set(false);
      },
      error: () => {
        // Old data could show an occupied table as free.
        this.reservations.set(null);
        this.failed.set(true);
      },
    });
  }
}
