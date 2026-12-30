import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { tap } from 'rxjs';

/**
 * The login of the staff. It only lives in memory: the password is never stored in the browser,
 * so reloading the page asks for it again.
 */
@Injectable({ providedIn: 'root' })
export class StaffSession {
  /** The value of the Authorization header, or null when nobody is logged in. */
  readonly authorization = signal<string | null>(null);
}

/** HTTP Basic: "user:password" in Base64. That is an encoding, not encryption, so it needs HTTPS. */
export function basicAuthorization(username: string, password: string): string {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  return 'Basic ' + btoa(String.fromCharCode(...bytes));
}

/** Runs before a route opens. Without a login, it sends the visitor to the login page. */
export const staffGuard: CanActivateFn = () =>
  inject(StaffSession).authorization() !== null || inject(Router).createUrlTree(['/login']);

/** Runs on every request. It adds the login to the staff ones, and only to those. */
export const staffInterceptor: HttpInterceptorFn = (request, next) => {
  const session = inject(StaffSession);
  const router = inject(Router);
  const authorization = session.authorization();

  if (!authorization || !request.url.startsWith('/api/admin/')) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { Authorization: authorization } })).pipe(
    tap({
      error: (error: HttpErrorResponse) => {
        if (error.status === 401) {
          // The password has changed since the login
          session.authorization.set(null);
          router.navigate(['/login']);
        }
      },
    }),
  );
};
