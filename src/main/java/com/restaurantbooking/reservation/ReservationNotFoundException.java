package com.restaurantbooking.reservation;

import java.util.UUID;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(UUID code) {
        super("Reservation " + code + " does not exist");
    }
}
