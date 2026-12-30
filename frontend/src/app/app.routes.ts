import { Routes } from '@angular/router';
import { Book } from './book/book';
import { Confirmation } from './confirmation/confirmation';
import { Search } from './search/search';
import { Staff } from './staff/staff';

/** Which component is shown for each URL. */
export const routes: Routes = [
  { path: '', component: Search, title: 'Book a table' },
  { path: 'book', component: Book, title: 'Your details' },
  { path: 'reservations/:id', component: Confirmation, title: 'Your reservation' },
  { path: 'staff', component: Staff, title: 'Staff' },
  { path: '**', redirectTo: '' },
];
