/** Today in the restaurant, in the format that date inputs use: 2027-01-15. */
export function todayInRestaurant(): string {
  // The en-CA locale writes dates in that format.
  return new Date().toLocaleDateString('en-CA', { timeZone: 'Europe/Luxembourg' });
}

/** The time in the restaurant, in the format that the backend uses: 20:05:00. */
export function nowInRestaurant(): string {
  return new Date().toLocaleTimeString('en-GB', { timeZone: 'Europe/Luxembourg' });
}
