package com.restaurantbooking;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.reservation.Reservation;
import com.restaurantbooking.reservation.ReservationStatus;
import com.restaurantbooking.table.DiningTable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

/** Checks that each entity can be written to and read back from the migrated schema. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class EntityMappingTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void savesAndReadsDiningTable() {
        DiningTable found = saveAndReload(new DiningTable(7, 4), DiningTable.class);

        assertThat(found.getNumber()).isEqualTo(7);
        assertThat(found.getCapacity()).isEqualTo(4);
        assertThat(found.isActive()).isTrue();
    }

    @Test
    void savesAndReadsOpeningHours() {
        OpeningHours found = saveAndReload(
                new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(22, 30)),
                OpeningHours.class);

        assertThat(found.getDayOfWeek()).isEqualTo(DayOfWeek.FRIDAY);
        assertThat(found.getOpensAt()).isEqualTo(LocalTime.of(12, 0));
        assertThat(found.getClosesAt()).isEqualTo(LocalTime.of(22, 30));
    }

    @Test
    void savesAndReadsReservationWithDefaults() {
        DiningTable table = entityManager.persist(new DiningTable(1, 2));
        LocalDate date = LocalDate.of(2027, 1, 15);

        Reservation found = saveAndReload(
                new Reservation("Ana", "ana@example.com", null, 2, date, LocalTime.of(19, 0), table),
                Reservation.class);

        assertThat(found.getCustomerName()).isEqualTo("Ana");
        assertThat(found.getCustomerEmail()).isEqualTo("ana@example.com");
        assertThat(found.getCustomerPhone()).isNull();
        assertThat(found.getPartySize()).isEqualTo(2);
        assertThat(found.getDate()).isEqualTo(date);
        assertThat(found.getStartTime()).isEqualTo(LocalTime.of(19, 0));
        assertThat(found.getDurationMinutes()).isEqualTo(90);
        assertThat(found.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(found.getDiningTable().getNumber()).isEqualTo(1);
        assertThat(found.getCreatedAt()).isNotNull();
    }

    /** Clears the persistence context so that the entity is really read from the database. */
    private <T> T saveAndReload(T entity, Class<T> type) {
        Object id = entityManager.persistAndGetId(entity);
        entityManager.flush();
        entityManager.clear();
        return entityManager.find(type, id);
    }
}
