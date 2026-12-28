package com.restaurantbooking.reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** The times at which a party can book on a given day. */
public record AvailabilityResponse(LocalDate date, int partySize, List<LocalTime> startTimes) {
}
