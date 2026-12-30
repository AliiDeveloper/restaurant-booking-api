import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { appConfig } from '../app.config';
import { BookingApi } from '../booking-api';
import { StaffSession, basicAuthorization } from './staff-session';

const TABLES = '/api/admin/tables';

/** Uses the real routes and the real interceptor. */
describe('Login', () => {
  let harness: RouterTestingHarness;
  let backend: HttpTestingController;
  let session: StaffSession;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [...appConfig.providers, provideHttpClientTesting()],
    });
    backend = TestBed.inject(HttpTestingController);
    session = TestBed.inject(StaffSession);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => backend.verify());

  const page = () => harness.routeNativeElement!.parentElement!;
  const url = () => TestBed.inject(Router).url;

  async function logIn(username: string, password: string): Promise<void> {
    for (const [field, value] of Object.entries({ username, password })) {
      const input = page().querySelector<HTMLInputElement>(`input[name=${field}]`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    await harness.fixture.whenStable();
    page().querySelector('button')!.click();
  }

  const answerReservations = () =>
    backend.expectOne((request) => request.url === '/api/admin/reservations');

  it('asks for a login before the staff view, then opens it', async () => {
    await harness.navigateByUrl('/staff');
    expect(url()).toBe('/login');

    await logIn('staff', 'secret');
    const check = backend.expectOne(TABLES);
    expect(check.request.headers.get('Authorization')).toBe('Basic c3RhZmY6c2VjcmV0');
    check.flush([]);
    await harness.fixture.whenStable();
    expect(url()).toBe('/staff');

    // From here the interceptor adds the login
    const tables = backend.expectOne(TABLES);
    expect(tables.request.headers.get('Authorization')).toBe('Basic c3RhZmY6c2VjcmV0');
    tables.flush([]);
    answerReservations().flush([]);
  });

  it('says when the password is wrong', async () => {
    await harness.navigateByUrl('/login');
    await logIn('staff', 'wrong');
    backend.expectOne(TABLES).flush(null, { status: 401, statusText: 'Unauthorized' });
    await harness.fixture.whenStable();

    expect(page().querySelector('.error')?.textContent).toContain('Wrong username or password');
    expect(session.authorization()).toBeNull();
  });

  it('forgets the login on log out', async () => {
    session.authorization.set(basicAuthorization('staff', 'secret'));
    await harness.navigateByUrl('/staff');
    backend.expectOne(TABLES).flush([]);
    answerReservations().flush([]);

    page().querySelector<HTMLButtonElement>('.log-out')!.click();
    await harness.fixture.whenStable();
    expect(url()).toBe('/login');
    expect(session.authorization()).toBeNull();
  });

  it('asks for the login again when the backend stops accepting it', async () => {
    session.authorization.set(basicAuthorization('staff', 'old'));
    await harness.navigateByUrl('/staff');
    const reservations = answerReservations();
    backend.expectOne(TABLES).flush(null, { status: 401, statusText: 'Unauthorized' });
    await harness.fixture.whenStable();

    expect(reservations.cancelled).toBe(true);
    expect(url()).toBe('/login');
  });

  it('never sends the login with customer requests', () => {
    session.authorization.set(basicAuthorization('staff', 'secret'));
    TestBed.inject(BookingApi).findAvailability('2027-01-15', 2).subscribe();

    const request = backend.expectOne((r) => r.url === '/api/availability').request;
    expect(request.headers.has('Authorization')).toBe(false);
  });

  it('accepts passwords with any character', () => {
    expect(basicAuthorization('staff', 'ñ€')).toBe('Basic c3RhZmY6w7Higqw=');
  });
});
