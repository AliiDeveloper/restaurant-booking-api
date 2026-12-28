import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Reservation } from '../booking-api';
import { todayInRestaurant } from '../today';
import { Staff } from './staff';

const ana: Reservation = {
  id: 1,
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

describe('Staff', () => {
  let fixture: ComponentFixture<Staff>;
  let page: HTMLElement;
  let backend: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Staff);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => backend.verify());

  const requestFor = (date: string) => backend.expectOne(`/api/admin/reservations?date=${date}`);

  function chooseDate(date: string): void {
    const input = page.querySelector('input')!;
    input.value = date;
    input.dispatchEvent(new Event('input'));
  }

  it('starts with the reservations of today', async () => {
    requestFor(todayInRestaurant()).flush([
      ana,
      { ...ana, id: 2, customerName: 'Luis', status: 'CANCELLED' },
    ]);
    await fixture.whenStable();

    const rows = page.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('20:00–21:30');
    expect(rows[0].textContent).toContain('Ana');
    expect(rows[1].textContent).toContain('Cancelled');
  });

  it('forgets the previous date when another one is chosen', async () => {
    const today = requestFor(todayInRestaurant());
    chooseDate('2027-01-16');

    expect(today.cancelled).toBe(true);
    requestFor('2027-01-16').flush([]);
    await fixture.whenStable();
    expect(page.textContent).toContain('No reservations on this day');
  });

  it('says when the request fails', async () => {
    requestFor(todayInRestaurant()).flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Please try again');
  });
});
