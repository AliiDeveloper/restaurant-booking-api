import { Routes } from '@angular/router';
import { Book } from './book/book';
import { Confirmation } from './confirmation/confirmation';
import { Login } from './login/login';
import { staffGuard } from './login/staff-session';
import { Search } from './search/search';
import { Staff } from './staff/staff';

/** Which component is shown for each URL. */
export const routes: Routes = [
  { path: '', component: Search, title: 'Book a table' },
  { path: 'book', component: Book, title: 'Your details' },
  { path: 'reservations/:code', component: Confirmation, title: 'Your reservation' },
  { path: 'login', component: Login, title: 'Staff login' },
  { path: 'staff', component: Staff, title: 'Staff', canActivate: [staffGuard] },
  { path: '**', redirectTo: '' },
];
