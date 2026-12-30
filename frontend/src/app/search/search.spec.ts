import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Search } from './search';

describe('Search', () => {
  let fixture: ComponentFixture<Search>;
  let page: HTMLElement;
  let backend: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Search);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => backend.verify());

  /** Fills in the form, sends it and returns the request that the backend would get. */
  function search(date: string, partySize: string) {
    type('date', date);
    type('partySize', partySize);
    page.querySelector('button')!.click();
    return backend.expectOne(`/api/availability?date=${date}&partySize=${partySize}`);
  }

  function type(name: string, value: string): void {
    const input = page.querySelector<HTMLInputElement>(`input[name=${name}]`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  it('shows the free times', async () => {
    search('2027-01-15', '3').flush({
      date: '2027-01-15',
      partySize: 3,
      startTimes: ['12:00:00', '20:30:00'],
    });
    await fixture.whenStable();

    const times = Array.from(page.querySelectorAll('li'), (item) => item.textContent?.trim());
    expect(times).toEqual(['12:00', '20:30']);
    expect(page.querySelector('li a')?.getAttribute('href')).toBe(
      '/book?date=2027-01-15&partySize=3&startTime=12:00:00',
    );
  });

  it('names only the meals that have free times', async () => {
    search('2027-01-15', '3').flush({
      date: '2027-01-15',
      partySize: 3,
      startTimes: ['18:00:00', '20:30:00'],
    });
    await fixture.whenStable();

    const meals = Array.from(page.querySelectorAll('h3'), (title) => title.textContent);
    expect(meals).toEqual(['Dinner']);
  });

  it('draws a chair for each person, whatever is typed', async () => {
    for (const [typed, chairs] of [
      ['5', 5],
      ['', 1],
      ['-3', 1],
      ['999', 12],
    ] as const) {
      type('partySize', typed);
      await fixture.whenStable();
      expect(page.querySelectorAll('.chair').length).toBe(chairs);
    }
  });

  it('says when there are no free tables', async () => {
    search('2027-01-11', '3').flush({ date: '2027-01-11', partySize: 3, startTimes: [] });
    await fixture.whenStable();

    expect(page.textContent).toContain('No free tables for 3 on this day');
  });

  it('says when the request fails', async () => {
    search('2027-01-15', '3').flush(null, { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect(page.querySelector('.error')?.textContent).toContain('Please try again');
  });

  it('does not search for nobody', async () => {
    type('partySize', '0');
    await fixture.whenStable();

    expect(page.querySelector('button')!.disabled).toBe(true);
  });
});
