import { DatePipe, SlicePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Availability, BookingApi } from '../booking-api';

/** Asks for a date and a party size, and shows the free start times. */
@Component({
  selector: 'app-search',
  imports: [DatePipe, FormsModule, RouterLink, SlicePipe],
  templateUrl: './search.html',
  styleUrl: './search.css',
})
export class Search {
  private readonly api = inject(BookingApi);

  /** Today in the restaurant. The en-CA format is the one that date inputs use: 2027-01-15. */
  protected readonly today = new Date().toLocaleDateString('en-CA', {
    timeZone: 'Europe/Luxembourg',
  });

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
