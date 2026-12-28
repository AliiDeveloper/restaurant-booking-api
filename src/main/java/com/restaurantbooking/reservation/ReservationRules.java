package com.restaurantbooking.reservation;

import java.time.LocalDateTime;

/** Booking rules that do not need the database. */
final class ReservationRules {

    private ReservationRules() {
    }

    /** The end is exclusive, so back-to-back reservations do not overlap. */
    static boolean overlaps(LocalDateTime startA, LocalDateTime endA,
            LocalDateTime startB, LocalDateTime endB) {
        return startB.isBefore(endA) && startA.isBefore(endB);
    }

    static boolean isValidPartySize(int partySize, int largestCapacity) {
        return largestCapacity >= partySize && partySize > 0;
    }

    static boolean isWithinBookingWindow(LocalDateTime start, LocalDateTime now) {
        return !start.isBefore(now) && !start.toLocalDate().isAfter(now.toLocalDate().plusDays(60));
    }

    static boolean fitsInOpenPeriod(LocalDateTime start, LocalDateTime end, LocalDateTime opensAt,
            LocalDateTime closesAt) {
        return !start.isBefore(opensAt) && !end.isAfter(closesAt);
    }

    /** Customers can cancel until two hours before the start. */
    static boolean canBeCancelled(LocalDateTime start, LocalDateTime now) {
        LocalDateTime deadline = start.minusHours(2);
        return !now.isAfter(deadline);
    }
}
