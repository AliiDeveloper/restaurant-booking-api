package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurantbooking.table.DiningTable;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class AvailabilityTest {

    // Opening period: 12:00 to 14:30
    private static final LocalDateTime OPENS_AT = LocalDateTime.of(2027, 1, 15, 12, 0);
    private static final LocalDateTime CLOSES_AT = LocalDateTime.of(2027, 1, 15, 14, 30);
    private static final LocalDateTime THE_DAY_BEFORE = OPENS_AT.minusDays(1);

    private final DiningTable table = new DiningTable(1, 4);

    @Test
    void offersAStartEvery30MinutesWhileTheReservationFits() {
        assertThat(Availability.possibleStarts(OPENS_AT, CLOSES_AT))
                .containsExactly(OPENS_AT, OPENS_AT.plusMinutes(30), OPENS_AT.plusMinutes(60));
    }

    @Test
    void offersNothingWhenThePeriodIsTooShort() {
        assertThat(Availability.possibleStarts(OPENS_AT, CLOSES_AT.minusMinutes(90))).isEmpty();
    }

    @Test
    void doesNotOfferTimesThatHavePassed() {
        LocalDateTime now = OPENS_AT.plusMinutes(15); // 12:15

        assertThat(Availability.freeStarts(OPENS_AT, CLOSES_AT, List.of(table), List.of(), 2, now))
                .containsExactly(OPENS_AT.plusMinutes(30), OPENS_AT.plusMinutes(60));
    }

    @Test
    void offersNothingWhenEveryTableIsTaken() {
        // 12:30 to 14:00 overlaps every possible start
        LocalDateTime reservedAt = OPENS_AT.plusMinutes(30);
        Reservation reservation = new Reservation("Ana", "ana@example.com", null, 2,
                reservedAt.toLocalDate(), reservedAt.toLocalTime(), table);

        assertThat(Availability.freeStarts(OPENS_AT, CLOSES_AT, List.of(table), List.of(reservation), 2,
                THE_DAY_BEFORE)).isEmpty();
    }
}
