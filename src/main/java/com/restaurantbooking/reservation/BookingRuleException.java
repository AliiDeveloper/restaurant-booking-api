package com.restaurantbooking.reservation;

/** A well-formed request that breaks a booking rule. The message is shown to the customer. */
public class BookingRuleException extends RuntimeException {

    public BookingRuleException(String message) {
        super(message);
    }
}
