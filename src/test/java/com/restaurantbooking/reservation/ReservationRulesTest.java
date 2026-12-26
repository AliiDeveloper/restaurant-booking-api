package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ReservationRulesTest {

    // Reservation A: 19:00 to 20:30
    private static final LocalDateTime START_A = LocalDateTime.of(2027, 1, 15, 19, 0);
    private static final LocalDateTime END_A = LocalDateTime.of(2027, 1, 15, 20, 30);

    @Test
    void overlapsWhenOneStartsDuringTheOther() {
        LocalDateTime startB = LocalDateTime.of(2027, 1, 15, 20, 0);
        LocalDateTime endB = LocalDateTime.of(2027, 1, 15, 21, 30);

        assertThat(ReservationRules.overlaps(START_A, END_A, startB, endB)).isTrue();
    }

    @Test
    void doesNotOverlapWhenOneStartsAfterTheOtherEnds() {
        LocalDateTime startB = LocalDateTime.of(2027, 1, 15, 21, 0);
        LocalDateTime endB = LocalDateTime.of(2027, 1, 15, 22, 30);

        assertThat(ReservationRules.overlaps(START_A, END_A, startB, endB)).isFalse();
    }

    @Test
    void doesNotOverlapWhenBackToBack() {
        LocalDateTime startB = LocalDateTime.of(2027, 1, 15, 20, 30);
        LocalDateTime endB = LocalDateTime.of(2027, 1, 15, 22, 0);

        assertThat(ReservationRules.overlaps(START_A, END_A, startB, endB)).isFalse();
    }

    @Test
    void acceptsPartyThatFillsTheLargestTable() {
        assertThat(ReservationRules.isValidPartySize(6, 6)).isTrue();
    }

    @Test
    void rejectsPartyLargerThanLargestTable() {
        assertThat(ReservationRules.isValidPartySize(7, 6)).isFalse();
    }

    @Test
    void rejectsPartyWithNoPeople() {
        assertThat(ReservationRules.isValidPartySize(0, 6)).isFalse();
    }

    @Test
    void acceptsPartyWithOnePerson() {
        assertThat(ReservationRules.isValidPartySize(1, 6)).isTrue();
    }
}
