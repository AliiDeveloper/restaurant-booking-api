package com.restaurantbooking;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** Uses plain SQL to check what the database itself rejects, without any application code. */
@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class SchemaConstraintsTest {

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void createTables() {
        jdbc.update("INSERT INTO dining_table (id, table_number, capacity) VALUES (101, 1, 4), (102, 2, 4)");
    }

    @Test
    void rejectsOverlappingConfirmedReservationsOnTheSameTable() {
        insertReservation(101, "19:00", "CONFIRMED");

        assertThatThrownBy(() -> insertReservation(101, "20:00", "CONFIRMED"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("reservation_no_overlap");
    }

    @Test
    void allowsBackToBackReservations() {
        insertReservation(101, "19:00", "CONFIRMED");

        assertThatCode(() -> insertReservation(101, "20:30", "CONFIRMED")).doesNotThrowAnyException();
    }

    @Test
    void allowsTheSameTimeOnAnotherTable() {
        insertReservation(101, "19:00", "CONFIRMED");

        assertThatCode(() -> insertReservation(102, "19:00", "CONFIRMED")).doesNotThrowAnyException();
    }

    @Test
    void cancelledReservationDoesNotBlockTheTable() {
        insertReservation(101, "19:00", "CANCELLED");

        assertThatCode(() -> insertReservation(101, "19:00", "CONFIRMED")).doesNotThrowAnyException();
    }

    @Test
    void allowsLunchAndDinnerOnTheSameDay() {
        insertOpeningHours("12:00", "14:30");

        assertThatCode(() -> insertOpeningHours("18:00", "22:00")).doesNotThrowAnyException();
    }

    @Test
    void rejectsTwoPeriodsWithTheSameStartOnTheSameDay() {
        insertOpeningHours("12:00", "14:30");

        assertThatThrownBy(() -> insertOpeningHours("12:00", "15:00"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsClosingBeforeOpening() {
        assertThatThrownBy(() -> insertOpeningHours("18:00", "01:00"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insertReservation(long tableId, String startTime, String status) {
        jdbc.update("""
                INSERT INTO reservation (customer_name, customer_email, party_size, reservation_date,
                                         start_time, duration_minutes, status, dining_table_id, created_at)
                VALUES ('Ana', 'ana@example.com', 2, DATE '2027-01-15', ?::time, 90, ?, ?, now())
                """, startTime, status, tableId);
    }

    private void insertOpeningHours(String opensAt, String closesAt) {
        jdbc.update("INSERT INTO opening_hours (day_of_week, opens_at, closes_at) VALUES ('MONDAY', ?::time, ?::time)",
                opensAt, closesAt);
    }
}
