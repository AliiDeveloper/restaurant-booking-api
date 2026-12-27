package com.restaurantbooking.reservation;

import java.time.LocalDateTime;
import java.util.*;



final class Availability {

    private static final int SLOT_MINUTES=30;

    private Availability(){

    }

    static List<LocalDateTime> possibleStarts(LocalDateTime opensAt, LocalDateTime closesAt){
        List<LocalDateTime> starts= new ArrayList<>();
        LocalDateTime start = opensAt;
        while (ReservationRules.fitsInOpenPeriod(start,  start.plusMinutes(Reservation.DEFAULT_DURATION_MINUTES),opensAt, closesAt)) {
            starts.add(start);
            start=start.plusMinutes(SLOT_MINUTES);
        }
        return starts;
    }
    
}
