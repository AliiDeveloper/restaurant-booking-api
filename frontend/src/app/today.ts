/** Today in the restaurant, in the format that date inputs use: 2027-01-15. */
export function todayInRestaurant(): string {
  // The en-CA locale writes dates in that format.
  return new Date().toLocaleDateString('en-CA', { timeZone: 'Europe/Luxembourg' });
}
