package com.restaurantbooking.reservation;

import java.time.LocalDate;
import java.time.LocalTime;

/** What the API shows about a reservation. */
public record ReservationResponse(
        Long id,
        String customerName,
        String customerEmail,
        String customerPhone,
        int partySize,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        ReservationStatus status,
        int tableNumber) {

    static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getCustomerName(),
                reservation.getCustomerEmail(),
                reservation.getCustomerPhone(),
                reservation.getPartySize(),
                reservation.getDate(),
                reservation.getStartTime(),
                reservation.endsAt().toLocalTime(),
                reservation.getStatus(),
                reservation.getDiningTable().getNumber());
    }
}
