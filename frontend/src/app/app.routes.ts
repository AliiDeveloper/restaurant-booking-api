import { Routes } from '@angular/router';
import { Book } from './book/book';
import { Confirmation } from './confirmation/confirmation';
import { Search } from './search/search';
import { Staff } from './staff/staff';

/** Which component is shown for each URL. */
export const routes: Routes = [
  { path: '', component: Search },
  { path: 'book', component: Book },
  { path: 'reservations/:id', component: Confirmation },
  { path: 'staff', component: Staff },
  { path: '**', redirectTo: '' },
];
