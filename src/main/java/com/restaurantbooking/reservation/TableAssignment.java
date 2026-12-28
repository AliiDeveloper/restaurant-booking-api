package com.restaurantbooking.reservation;

import com.restaurantbooking.table.DiningTable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class TableAssignment {

    private TableAssignment() {
    }

    static Optional<DiningTable> chooseTable(List<DiningTable> freeTables, int partySize) {
        DiningTable best = null;
        for (DiningTable table : freeTables) {
            boolean suitable = table.isActive() && table.getCapacity() >= partySize;
            if (suitable && (best == null || table.getCapacity() < best.getCapacity())) {
                best = table;
            }
        }
        return Optional.ofNullable(best);

    }

    /**
     * A table is free if no confirmed reservation on it overlaps the requested
     * time.
     */
    static boolean isFree(DiningTable table, List<Reservation> reservations,
            LocalDateTime start, LocalDateTime end) {
        for (Reservation reservation : reservations) {
            boolean sameTable = reservation.getDiningTable().getNumber() == table.getNumber();
            boolean confirmed = reservation.getStatus() == ReservationStatus.CONFIRMED;
            boolean overlaps = ReservationRules.overlaps(reservation.startsAt(), reservation.endsAt(), start, end);
            if (overlaps && confirmed && sameTable) {
                return false;
            }
        }
        return true;
    }


    static Optional<DiningTable> findTable(List<DiningTable> tables, List<Reservation> reservations,
        int partySize, LocalDateTime start) {
    LocalDateTime end = start.plusMinutes(Reservation.DEFAULT_DURATION_MINUTES);
    List<DiningTable> freeTables = new ArrayList<>();
    for (DiningTable table : tables) {
        if (isFree(table, reservations, start, end)) {          
            freeTables.add(table);
        }
    }
return chooseTable(freeTables, partySize);
}

}

