import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

/** Dates travel as "2027-01-15" and times as "20:00:00". */
export interface Availability {
  date: string;
  partySize: number;
  startTimes: string[];
}

/** What the customer sends to book a table. */
export interface NewReservation {
  customerName: string;
  customerEmail: string;
  customerPhone: string | null;
  partySize: number;
  date: string;
  startTime: string;
}

export interface Reservation extends NewReservation {
  /** Random, so nobody can guess the address of a reservation. */
  code: string;
  endTime: string;
  status: 'CONFIRMED' | 'CANCELLED';
  tableNumber: number;
}

export interface DiningTable {
  id: number;
  number: number;
  capacity: number;
  active: boolean;
}

/** The only place that knows the URLs of the backend. */
@Injectable({ providedIn: 'root' })
export class BookingApi {
  private readonly http = inject(HttpClient);

  findAvailability(date: string, partySize: number): Observable<Availability> {
    return this.http.get<Availability>('/api/availability', { params: { date, partySize } });
  }

  createReservation(reservation: NewReservation): Observable<Reservation> {
    return this.http.post<Reservation>('/api/reservations', reservation);
  }

  findReservation(code: string): Observable<Reservation> {
    return this.http.get<Reservation>(`/api/reservations/${code}`);
  }

  cancelReservation(code: string): Observable<Reservation> {
    return this.http.patch<Reservation>(`/api/reservations/${code}/cancel`, null);
  }

  /** For staff: answers 401 if the credentials are wrong. */
  checkLogin(authorization: string): Observable<unknown> {
    return this.http.get('/api/admin/tables', { headers: { Authorization: authorization } });
  }

  /** For staff: every table, ordered by number. */
  findTables(): Observable<DiningTable[]> {
    return this.http.get<DiningTable[]>('/api/admin/tables');
  }

  /** For staff: all reservations of a day, cancelled ones included. */
  findReservationsOfDay(date: string): Observable<Reservation[]> {
    return this.http.get<Reservation[]>('/api/admin/reservations', { params: { date } });
  }
}
