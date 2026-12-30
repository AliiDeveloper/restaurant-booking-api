import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { BookingApi } from '../booking-api';
import { StaffSession, basicAuthorization } from './staff-session';

/** Asks for the staff account and opens the staff view. */
@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  private readonly api = inject(BookingApi);
  private readonly session = inject(StaffSession);
  private readonly router = inject(Router);

  protected username = '';
  protected password = '';

  protected readonly sending = signal(false);
  protected readonly errorMessage = signal('');

  protected login(): void {
    this.sending.set(true);
    this.errorMessage.set('');

    const authorization = basicAuthorization(this.username, this.password);
    this.api.checkLogin(authorization).subscribe({
      next: () => {
        this.session.authorization.set(authorization);
        this.router.navigate(['/staff']);
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(
          error.status === 401
            ? 'Wrong username or password.'
            : 'We could not log you in. Please try again.',
        );
        this.sending.set(false);
      },
    });
  }
}
