package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurantbooking.table.DiningTable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TableAssignmentTest {

    // Table number, capacity
    private final DiningTable tableFor2 = new DiningTable(1, 2);
    private final DiningTable tableFor6 = new DiningTable(4, 6);
    private final DiningTable tableFor8 = new DiningTable(5, 8);
    private static final LocalDateTime START = LocalDateTime.of(2027, 1, 15, 20, 0);
    private static final LocalDateTime END = START.plusMinutes(90);

    @Test
    void choosesTheSmallestTableThatFits() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);

        assertThat(TableAssignment.chooseTable(freeTables, 3)).contains(tableFor6);
    }

    @Test
    void choosesTableWithTheExactCapacity() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);

        assertThat(TableAssignment.chooseTable(freeTables, 6)).contains(tableFor6);
    }

    @Test
    void returnsEmptyWhenNoTableFits() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);
        assertThat(TableAssignment.chooseTable(freeTables, 9)).isEmpty();

    }

    @Test
    void ignoresInactiveTables() {
        List<DiningTable> freeTables = List.of(tableFor2, tableFor8, tableFor6);
        tableFor6.deactivate();
        assertThat(TableAssignment.chooseTable(freeTables, 6)).contains(tableFor8);

    }

    @Test
    void tableIsNotFreeWhenConfirmedOverlaps() {
        List<Reservation> reservations = List.of(reservationAt19(tableFor2));
        assertThat(TableAssignment.isFree(tableFor2, reservations, START, END)).isFalse();
    }

    private Reservation reservationAt19(DiningTable table) {
        return new Reservation("Ana", "ana@example.com", null, 2, LocalDate.of(2027, 1, 15), LocalTime.of(19, 0),
                table);
    }

    @Test
    void tableIsFreeWhenTheReservationIsOnAnotherTable() {
        List<Reservation> reservations = List.of(reservationAt19(tableFor2));
        assertThat(TableAssignment.isFree(tableFor6, reservations, START, END)).isTrue();
    }

    @Test
    void tableIsFreeWithoutReservations() {
        List<Reservation> reservations = List.of();
        assertThat(TableAssignment.isFree(tableFor6, reservations, START, END)).isTrue();
    }

    @Test
    void tableIsFreeWhenTheReservationIsCancelled() {

        Reservation reservation = reservationAt19(tableFor2);
        reservation.cancel();

        List<Reservation> reservations = List.of(reservation);

        assertThat(TableAssignment.isFree(tableFor2, reservations, START, END)).isTrue();
    }

    @Test
    void findsTheNextTableWhenTheBestOneIsTaken() {
        List<DiningTable> tables = List.of(tableFor2, tableFor6, tableFor8);
        List<Reservation> reservations = List.of(reservationAt19(tableFor6));

        assertThat(TableAssignment.findTable(tables, reservations, 3, START)).contains(tableFor8);
    }

}