package com.restaurantbooking;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.reservation.Reservation;
import com.restaurantbooking.reservation.ReservationRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

/** Checks the queries that Spring Data builds from the method names. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class RepositoryQueriesTest {

    private static final LocalDate FRIDAY = LocalDate.of(2027, 1, 15);

    @Autowired
    private DiningTableRepository tables;

    @Autowired
    private OpeningHoursRepository openingHours;

    @Autowired
    private ReservationRepository reservations;

    @Test
    void findsOnlyTheReservationsOfTheDayInOrder() {
        DiningTable table = tables.save(new DiningTable(1, 4));
        Reservation dinner = reservations.save(reservation(FRIDAY, LocalTime.of(20, 0), table));
        Reservation lunch = reservations.save(reservation(FRIDAY, LocalTime.of(12, 0), table));
        reservations.save(reservation(FRIDAY.plusDays(1), LocalTime.of(12, 0), table));

        assertThat(reservations.findByDateOrderByStartTime(FRIDAY)).containsExactly(lunch, dinner);
    }

    @Test
    void findsOnlyThePeriodsOfTheDayInOrder() {
        OpeningHours dinner = openingHours.save(
                new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(18, 0), LocalTime.of(22, 0)));
        OpeningHours lunch = openingHours.save(
                new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));
        openingHours.save(new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));

        assertThat(openingHours.findByDayOfWeekOrderByOpensAt(DayOfWeek.FRIDAY)).containsExactly(lunch, dinner);
    }

    private static Reservation reservation(LocalDate date, LocalTime startTime, DiningTable table) {
        return new Reservation("Ana", "ana@example.com", null, 2, date, startTime, table);
    }
}
