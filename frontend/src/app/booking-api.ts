import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

/** Dates travel as "2027-01-15" and times as "20:00:00". */
export interface Availability {
  date: string;
  partySize: number;
  startTimes: string[];
}

/** The only place that knows the URLs of the backend. */
@Injectable({ providedIn: 'root' })
export class BookingApi {
  private readonly http = inject(HttpClient);

  findAvailability(date: string, partySize: number): Observable<Availability> {
    return this.http.get<Availability>('/api/availability', { params: { date, partySize } });
  }
}
