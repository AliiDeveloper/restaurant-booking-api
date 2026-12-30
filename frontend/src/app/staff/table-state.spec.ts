import { DiningTable, Reservation } from '../booking-api';
import { tableStates } from './table-state';

const table: DiningTable = { id: 1, number: 4, capacity: 4, active: true };

const dinner: Reservation = {
  code: 'code-1',
  customerName: 'Ana',
  customerEmail: 'ana@example.com',
  customerPhone: null,
  partySize: 3,
  date: '2027-01-15',
  startTime: '20:00:00',
  endTime: '21:30:00',
  status: 'CONFIRMED',
  tableNumber: 4,
};

describe('tableStates', () => {
  const stateAt = (now: string, ...reservations: Reservation[]) =>
    tableStates([table], reservations, now)[0];

  it('is free before the start and shows what comes next', () => {
    const state = stateAt('19:59:59', dinner);
    expect(state.current).toBeUndefined();
    expect(state.next).toBe(dinner);
  });

  it('is occupied from the start', () => {
    const state = stateAt('20:00:00', dinner);
    expect(state.current).toBe(dinner);
    expect(state.next).toBeUndefined();
  });

  it('is free again at the end', () => {
    expect(stateAt('21:29:59', dinner).current).toBe(dinner);
    expect(stateAt('21:30:00', dinner).current).toBeUndefined();
  });

  it('picks the earliest of the next reservations', () => {
    const lunch = { ...dinner, code: 'code-2', startTime: '12:00:00', endTime: '13:30:00' };
    expect(stateAt('10:00:00', dinner, lunch).next).toBe(lunch);
  });

  it('ignores cancelled reservations and other tables', () => {
    const cancelled: Reservation = { ...dinner, status: 'CANCELLED' };
    const otherTable = { ...dinner, tableNumber: 5 };
    expect(stateAt('20:30:00', cancelled, otherTable).current).toBeUndefined();
  });
});
