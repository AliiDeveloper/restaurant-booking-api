package com.restaurantbooking.reservation;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(Long id) {
        super("Reservation " + id + " does not exist");
    }
}
