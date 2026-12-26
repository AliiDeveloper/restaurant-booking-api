package com.restaurantbooking.reservation;

import com.restaurantbooking.table.DiningTable;
import java.util.List;
import java.util.Optional;

final class TableAssignment {

    private TableAssignment() {
    }

    static Optional<DiningTable> chooseTable(List<DiningTable> freeTables, int partySize) {
        DiningTable best = null;
        for (DiningTable table : freeTables) {
            boolean suitable = table.isActive() && table.getCapacity()>=partySize;
            if (suitable && (best == null || table.getCapacity() < best.getCapacity())) {
                best = table;
            }
        }
        return Optional.ofNullable(best);

    }
}
