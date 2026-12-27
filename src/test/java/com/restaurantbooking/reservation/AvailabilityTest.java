package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;



class AvailabilityTest {

    // Opening period: 12:00 to 14:30
    private static final LocalDateTime OPENS_AT = LocalDateTime.of(2027, 1, 15, 12, 0);
    private static final LocalDateTime CLOSES_AT = LocalDateTime.of(2027, 1, 15, 14, 30);

    @Test
    void offersAStartEvery30MinutesWhileTheReservationFits() {
        assertThat(Availability.possibleStarts(OPENS_AT, CLOSES_AT))
                .containsExactly(OPENS_AT, OPENS_AT.plusMinutes(30), OPENS_AT.plusMinutes(60));
    }

    @Test
    void offersNothingWhenThePeriodIsTooShort(){
        assertThat(Availability.possibleStarts(OPENS_AT, CLOSES_AT.minusMinutes(90))).isEmpty();
    }



}
