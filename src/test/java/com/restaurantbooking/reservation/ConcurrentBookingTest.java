package com.restaurantbooking.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.restaurantbooking.FixedClockConfiguration;
import com.restaurantbooking.TestcontainersConfiguration;
import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Not @Transactional: each request needs its own transaction, as in real life, so the test cleans up itself. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, FixedClockConfiguration.class})
class ConcurrentBookingTest {

    private static final int CUSTOMERS = 8;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DiningTableRepository tables;

    @Autowired
    private OpeningHoursRepository openingHours;

    @Autowired
    private ReservationRepository reservations;

    @BeforeEach
    void setUpRestaurantWithOneTable() {
        tables.save(new DiningTable(1, 4));
        openingHours.save(new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));
    }

    @AfterEach
    void cleanUp() {
        reservations.deleteAll();
        openingHours.deleteAll();
        tables.deleteAll();
    }

    @Test
    void onlyOneOfManySimultaneousCustomersGetsTheLastTable() throws Exception {
        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService customers = Executors.newFixedThreadPool(CUSTOMERS)) {
            Callable<Integer> booking = this::bookTheTable;
            for (Future<Integer> answer : customers.invokeAll(Collections.nCopies(CUSTOMERS, booking))) {
                statuses.add(answer.get());
            }
        }

        assertThat(statuses).containsOnly(201, 409).containsOnlyOnce(201);
        assertThat(reservations.count()).isEqualTo(1);
    }

    private int bookTheTable() throws Exception {
        return mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerName": "Ana", "customerEmail": "ana@example.com", "partySize": 2,
                 "date": "2027-01-15", "startTime": "12:00"}
                """)).andReturn().getResponse().getStatus();
    }
}
