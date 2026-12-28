package com.restaurantbooking.reservation;

import com.restaurantbooking.table.DiningTable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Finds the times at which a party can book. */
final class Availability {

    private static final int SLOT_MINUTES = 30;

    private Availability() {
    }

    static List<LocalDateTime> possibleStarts(LocalDateTime opensAt, LocalDateTime closesAt) {
        List<LocalDateTime> starts = new ArrayList<>();
        LocalDateTime start = opensAt;
        while (ReservationRules.fitsInOpenPeriod(start, start.plusMinutes(Reservation.DEFAULT_DURATION_MINUTES),
                opensAt, closesAt)) {
            starts.add(start);
            start = start.plusMinutes(SLOT_MINUTES);
        }
        return starts;
    }

    /** The start times of one opening period at which the party can book. */
    static List<LocalDateTime> freeStarts(LocalDateTime opensAt, LocalDateTime closesAt,
            List<DiningTable> tables, List<Reservation> reservations, int partySize, LocalDateTime now) {
        List<LocalDateTime> freeStarts = new ArrayList<>();
        for (LocalDateTime start : possibleStarts(opensAt, closesAt)) {
            boolean allowed = ReservationRules.isWithinBookingWindow(start, now);
            boolean hasTable = TableAssignment.findTable(tables, reservations, partySize, start).isPresent();
            if (allowed && hasTable) {
                freeStarts.add(start);
            }
        }
        return freeStarts;
    }
}

