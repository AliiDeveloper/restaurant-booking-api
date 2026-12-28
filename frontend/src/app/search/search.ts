import { DatePipe, SlicePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Availability, BookingApi } from '../booking-api';
import { todayInRestaurant } from '../today';

/** Asks for a date and a party size, and shows the free start times. */
@Component({
  selector: 'app-search',
  imports: [DatePipe, FormsModule, RouterLink, SlicePipe],
  templateUrl: './search.html',
  styleUrl: './search.css',
})
export class Search {
  private readonly api = inject(BookingApi);

  protected readonly today = todayInRestaurant();

  protected date = this.today;
  protected partySize = 2;

  protected readonly availability = signal<Availability | null>(null);
  protected readonly loading = signal(false);
  protected readonly failed = signal(false);

  protected search(): void {
    this.availability.set(null);
    this.failed.set(false);
    this.loading.set(true);

    this.api.findAvailability(this.date, this.partySize).subscribe({
      next: (availability) => {
        this.availability.set(availability);
        this.loading.set(false);
      },
      error: () => {
        this.failed.set(true);
        this.loading.set(false);
      },
    });
  }
}
