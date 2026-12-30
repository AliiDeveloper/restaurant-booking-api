import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { appConfig } from '../app.config';

const URL = '/book?date=2027-01-15&partySize=3&startTime=20:00:00';

/** Uses the real routes, so these tests also cover the way to the confirmation page. */
describe('Book', () => {
  let harness: RouterTestingHarness;
  let backend: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    backend = TestBed.inject(HttpTestingController);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => backend.verify());

  const page = () => harness.routeNativeElement!.parentElement!;
  const button = () => page().querySelector('button')!;

  async function fillIn(name: string, email: string): Promise<void> {
    await harness.navigateByUrl(URL);
    await harness.fixture.whenStable();
    for (const [field, value] of Object.entries({ customerName: name, customerEmail: email })) {
      const input = page().querySelector<HTMLInputElement>(`input[name=${field}]`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    await harness.fixture.whenStable();
  }

  it('books the table and shows the confirmation', async () => {
    await fillIn('Ana', 'ana@example.com');
    button().click();

    const request = backend.expectOne({ method: 'POST', url: '/api/reservations' });
    const sent = {
      customerName: 'Ana',
      customerEmail: 'ana@example.com',
      customerPhone: null,
      partySize: 3,
      date: '2027-01-15',
      startTime: '20:00:00',
    };
    expect(request.request.body).toEqual(sent);

    const created = {
      ...sent,
      code: 'code-7',
      endTime: '21:30:00',
      status: 'CONFIRMED',
      tableNumber: 4,
    };
    request.flush(created);
    await harness.fixture.whenStable();
    expect(TestBed.inject(Router).url).toBe('/reservations/code-7');

    backend.expectOne('/api/reservations/code-7').flush(created);
    await harness.fixture.whenStable();
    expect(page().textContent).toContain('Your table is booked');
    expect(page().textContent).toContain('20:00 to 21:30');
  });

  it('shows which booking rule is broken', async () => {
    await fillIn('Ana', 'ana@example.com');
    button().click();
    backend
      .expectOne('/api/reservations')
      .flush(
        { detail: 'All suitable tables are taken at that time' },
        { status: 409, statusText: 'Conflict' },
      );
    await harness.fixture.whenStable();

    expect(page().querySelector('.error')?.textContent).toBe(
      'All suitable tables are taken at that time',
    );
    expect(button().disabled).toBe(false);
  });

  it('does not accept a wrong email', async () => {
    await fillIn('Ana', 'not-an-email');

    expect(button().disabled).toBe(true);
  });

  it('asks for a time when the URL has none', async () => {
    await harness.navigateByUrl('/book');

    expect(page().textContent).toContain('Choose a time first');
  });

  it('says when a reservation does not exist', async () => {
    await harness.navigateByUrl('/reservations/unknown');
    backend
      .expectOne('/api/reservations/unknown')
      .flush(null, { status: 404, statusText: 'Not Found' });
    await harness.fixture.whenStable();

    expect(page().textContent).toContain('Reservation not found');
  });
});
