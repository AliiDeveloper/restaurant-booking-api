import { DiningTable, Reservation } from '../booking-api';

/** What staff see on the card of one table. */
export interface TableState {
  table: DiningTable;
  /** The reservation taking place now, if any. */
  current?: Reservation;
  /** The next one to start today, if any. */
  next?: Reservation;
}

/**
 * Finds the current and the next reservation of each table.
 * Times look like "20:00:00", so comparing them as text also puts them in order.
 */
export function tableStates(
  tables: DiningTable[],
  reservationsOfToday: Reservation[],
  now: string,
): TableState[] {
  const confirmed = reservationsOfToday
    .filter((reservation) => reservation.status === 'CONFIRMED')
    .sort((a, b) => a.startTime.localeCompare(b.startTime));

  return tables.map((table) => {
    const ofThisTable = confirmed.filter((r) => r.tableNumber === table.number);
    return {
      table,
      // The end is not included: at 21:30 a reservation until 21:30 is over.
      current: ofThisTable.find((r) => r.startTime <= now && now < r.endTime),
      next: ofThisTable.find((r) => r.startTime > now),
    };
  });
}
