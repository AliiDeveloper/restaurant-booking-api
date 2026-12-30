import { DatePipe, SlicePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Availability, BookingApi } from '../booking-api';
import { TableShape } from '../table-shape/table-shape';
import { todayInRestaurant } from '../today';

const DINNER_STARTS = '17:00:00';
const MOST_CHAIRS_DRAWN = 12;

/** Asks for a date and a party size, and shows the free start times. */
@Component({
  selector: 'app-search',
  imports: [DatePipe, FormsModule, RouterLink, SlicePipe, TableShape],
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

  /** The free times split in two, without the empty part. */
  protected readonly meals = computed(() => {
    const times = this.availability()?.startTimes ?? [];
    return [
      { name: 'Lunch', times: times.filter((time) => time < DINNER_STARTS) },
      { name: 'Dinner', times: times.filter((time) => time >= DINNER_STARTS) },
    ].filter((meal) => meal.times.length > 0);
  });

  /** The input can be empty or hold any number while the customer types. */
  protected chairs(): number {
    return Math.min(Math.max(Math.trunc(this.partySize) || 1, 1), MOST_CHAIRS_DRAWN);
  }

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
