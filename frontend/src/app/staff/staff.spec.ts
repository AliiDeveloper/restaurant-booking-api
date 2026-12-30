import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DiningTable, Reservation } from '../booking-api';
import { Staff } from './staff';

const today = '2027-01-15';

const tables: DiningTable[] = [
  { id: 1, number: 4, capacity: 4, active: true },
  { id: 2, number: 5, capacity: 6, active: true },
];

const ana: Reservation = {
  code: 'code-1',
  customerName: 'Ana',
  customerEmail: 'ana@example.com',
  customerPhone: null,
  partySize: 3,
  date: today,
  startTime: '20:00:00',
  endTime: '21:30:00',
  status: 'CONFIRMED',
  tableNumber: 4,
};

describe('Staff', () => {
  let fixture: ComponentFixture<Staff>;
  let page: HTMLElement;
  let backend: HttpTestingController;

  beforeEach(async () => {
    vi.useFakeTimers({ toFake: ['Date', 'setInterval', 'clearInterval'] });
    vi.setSystemTime('2027-01-15T17:00:00+01:00');
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Staff);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    backend.verify();
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  const requestFor = (date: string) => backend.expectOne(`/api/admin/reservations?date=${date}`);

  /** The page asks for the tables and the reservations together. */
  async function answer(date: string, reservations: Reservation[]): Promise<void> {
    backend.expectOne('/api/admin/tables').flush(tables);
    requestFor(date).flush(reservations);
    await fixture.whenStable();
  }

  const cards = () => [...page.querySelectorAll('.tables li')].map((card) => card.textContent);

  function chooseDate(date: string): void {
    const input = page.querySelector('input')!;
    input.value = date;
    input.dispatchEvent(new Event('input'));
  }

  it('starts with the reservations of today', async () => {
    await answer(today, [
      ana,
      { ...ana, code: 'code-2', customerName: 'Luis', status: 'CANCELLED' },
    ]);

    const rows = page.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('20:00–21:30');
    expect(rows[0].textContent).toContain('Ana');
    expect(rows[1].textContent).toContain('Cancelled');
  });

  it('forgets the previous date when another one is chosen', async () => {
    const oldTables = backend.expectOne('/api/admin/tables');
    const oldReservations = requestFor(today);
    chooseDate('2027-01-16');

    expect(oldTables.cancelled).toBe(true);
    expect(oldReservations.cancelled).toBe(true);
    await answer('2027-01-16', []);
    expect(page.textContent).toContain('No reservations on this day');
  });

  it('says when the request fails', async () => {
    backend.expectOne('/api/admin/tables').flush(tables);
    requestFor(today).flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Please try again');
  });

  it('shows a table as occupied when its reservation starts, without reloading', async () => {
    vi.setSystemTime('2027-01-15T19:59:30+01:00');
    await answer(today, [ana]);
    expect(cards()[0]).toContain('Free');
    expect(cards()[0]).toContain('Next: 20:00, Ana');

    vi.advanceTimersByTime(60_000);
    await answer(today, [ana]);
    expect(cards()[0]).toContain('Occupied');
    expect(cards()[0]).toContain('until 21:30');
    expect(cards()[1]).toContain('Free');
    expect(page.querySelector('.cancel')).toBeNull(); // Already started
  });

  it('only shows the tables for today', async () => {
    await answer(today, []);
    expect(cards().length).toBe(2);

    chooseDate('2027-01-16');
    await answer('2027-01-16', []);
    expect(cards().length).toBe(0);
  });

  it('cancels a reservation and asks for the day again', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await answer(today, [ana]);

    page.querySelector<HTMLButtonElement>('.cancel')!.click();
    const request = backend.expectOne('/api/reservations/code-1/cancel');
    expect(request.request.method).toBe('PATCH');
    request.flush({ ...ana, status: 'CANCELLED' });

    await answer(today, [{ ...ana, status: 'CANCELLED' }]);
    expect(page.querySelector('tbody')?.textContent).toContain('Cancelled');
    expect(page.querySelector('.cancel')).toBeNull();
  });

  it('does not cancel when staff say no', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(false);
    await answer(today, [ana]);

    page.querySelector<HTMLButtonElement>('.cancel')!.click();
    backend.expectNone('/api/reservations/code-1/cancel');
  });

  it('shows why a reservation cannot be cancelled', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await answer(today, [ana]);

    page.querySelector<HTMLButtonElement>('.cancel')!.click();
    backend
      .expectOne('/api/reservations/code-1/cancel')
      .flush({ detail: 'Too late to cancel' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Too late to cancel');
  });
});
