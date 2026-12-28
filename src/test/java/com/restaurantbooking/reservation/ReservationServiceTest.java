package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.restaurantbooking.TestcontainersConfiguration;
import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/** Runs the service against a real database. The clock always says 28 December 2026, 13:00. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, ReservationService.class})
class ReservationServiceTest {

    private static final LocalDate FRIDAY = LocalDate.of(2027, 1, 15);
    private static final LocalTime EIGHT_PM = LocalTime.of(20, 0);

    @TestConfiguration
    static class FixedClock {

        @Bean
        Clock clock() {
            ZoneId zone = ZoneId.of("Europe/Luxembourg");
            return Clock.fixed(ZonedDateTime.of(2026, 12, 28, 13, 0, 0, 0, zone).toInstant(), zone);
        }
    }

    @Autowired
    private ReservationService service;

    @Autowired
    private ReservationRepository reservations;

    @Autowired
    private DiningTableRepository tables;

    @Autowired
    private OpeningHoursRepository openingHours;

    private DiningTable tableFor4;
    private DiningTable tableFor6;

    /** Open on Fridays for lunch and dinner, with two tables. */
    @BeforeEach
    void setUpRestaurant() {
        tableFor6 = tables.save(new DiningTable(1, 6));
        tableFor4 = tables.save(new DiningTable(2, 4));
        openingHours.save(new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));
        openingHours.save(new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(18, 0), LocalTime.of(22, 0)));
    }

    @Test
    void offersTheFreeStartsOfLunchAndDinner() {
        assertThat(service.findFreeStarts(FRIDAY, 3)).containsExactly(
                FRIDAY.atTime(12, 0), FRIDAY.atTime(12, 30), FRIDAY.atTime(13, 0),
                FRIDAY.atTime(18, 0), FRIDAY.atTime(18, 30), FRIDAY.atTime(19, 0),
                FRIDAY.atTime(19, 30), FRIDAY.atTime(20, 0), FRIDAY.atTime(20, 30));
    }

    @Test
    void offersNothingOnAClosedDay() {
        assertThat(service.findFreeStarts(FRIDAY.plusDays(1), 3)).isEmpty();
    }

    @Test
    void savesAConfirmedReservationOnTheSmallestTable() {
        Reservation created = service.create(request(3, FRIDAY, EIGHT_PM));

        assertThat(created.getDiningTable()).isEqualTo(tableFor4);
        assertThat(created.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservations.findByDateOrderByStartTime(FRIDAY)).containsExactly(created);
    }

    @Test
    void usesTheNextTableWhenTheSmallestIsTaken() {
        service.create(request(3, FRIDAY, EIGHT_PM));

        assertThat(service.create(request(3, FRIDAY, EIGHT_PM)).getDiningTable()).isEqualTo(tableFor6);
    }

    @Test
    void rejectsWhenEverySuitableTableIsTaken() {
        service.create(request(3, FRIDAY, EIGHT_PM));
        service.create(request(3, FRIDAY, EIGHT_PM));

        assertRejected(request(3, FRIDAY, EIGHT_PM), "All suitable tables are taken at that time");
    }

    @Test
    void rejectsAPartyLargerThanEveryTable() {
        assertRejected(request(7, FRIDAY, EIGHT_PM), "We have no table large enough for this party");
    }

    @Test
    void rejectsADateInThePast() {
        assertRejected(request(3, LocalDate.of(2026, 12, 25), EIGHT_PM),
                "Reservations must be in the future and at most 60 days ahead");
    }

    @Test
    void rejectsATimeBetweenLunchAndDinner() {
        assertRejected(request(3, FRIDAY, LocalTime.of(14, 0)), "The reservation does not fit in our opening hours");
    }

    private void assertRejected(CreateReservationRequest request, String message) {
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BookingRuleException.class)
                .hasMessage(message);
    }

    private static CreateReservationRequest request(int partySize, LocalDate date, LocalTime startTime) {
        return new CreateReservationRequest("Ana", "ana@example.com", null, partySize, date, startTime);
    }
}
