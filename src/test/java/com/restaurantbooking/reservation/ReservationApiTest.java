package com.restaurantbooking.reservation;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.restaurantbooking.FixedClockConfiguration;
import com.restaurantbooking.TestcontainersConfiguration;
import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** Sends HTTP requests through the whole application, down to a real database. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import({TestcontainersConfiguration.class, FixedClockConfiguration.class})
class ReservationApiTest {

    private static final String UNKNOWN_CODE = "00000000-0000-0000-0000-000000000000";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DiningTableRepository tables;

    @Autowired
    private OpeningHoursRepository openingHours;

    /** One table for 4, open on Fridays for lunch. 15 January 2027 is a Friday. */
    @BeforeEach
    void setUpRestaurant() {
        tables.save(new DiningTable(1, 4));
        openingHours.save(new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));
    }

    @Test
    void returnsTheFreeStartTimes() throws Exception {
        mvc.perform(get("/api/availability").param("date", "2027-01-15").param("partySize", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startTimes", contains("12:00:00", "12:30:00", "13:00:00")));
    }

    @Test
    void rejectsAvailabilityForNobody() throws Exception {
        mvc.perform(get("/api/availability").param("date", "2027-01-15").param("partySize", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createsAReservationThatCanBeRead() throws Exception {
        String location = book("Ana", "ana@example.com", 3, "12:30")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/reservations/")))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.tableNumber").value(1))
                .andExpect(jsonPath("$.endTime").value("14:00:00"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Ana"));
    }

    @Test
    void explainsWhichFieldsAreWrong() throws Exception {
        book("", "not-an-email", 3, "12:30")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", contains(
                        "customerEmail must be a well-formed email address", "customerName must not be blank")));
    }

    @Test
    void explainsWhichRuleIsBroken() throws Exception {
        book("Ana", "ana@example.com", 5, "12:30")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("We have no table large enough for this party"));
    }

    @Test
    void returnsNotFoundForAnUnknownReservation() throws Exception {
        mvc.perform(get("/api/reservations/" + UNKNOWN_CODE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Reservation " + UNKNOWN_CODE + " does not exist"));
    }

    /** With ids, anybody could read the reservations of others by trying 1, 2, 3... */
    @Test
    void identifiesReservationsOnlyByTheirCode() throws Exception {
        book("Ana", "ana@example.com", 3, "12:30")
                .andExpect(jsonPath("$.code").isNotEmpty())
                .andExpect(jsonPath("$.id").doesNotExist());

        mvc.perform(get("/api/reservations/1")).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/reservations/1/cancel")).andExpect(status().isBadRequest());
    }

    @Test
    void cancellingFreesTheTable() throws Exception {
        String location = book("Ana", "ana@example.com", 3, "12:30").andReturn().getResponse().getHeader("Location");
        book("Luis", "luis@example.com", 3, "12:30").andExpect(status().isConflict());

        mvc.perform(patch(location + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        book("Luis", "luis@example.com", 3, "12:30").andExpect(status().isCreated());
    }

    /** It is 13:00, so a reservation at 14:00 is too close. */
    @Test
    void rejectsACancellationThatIsTooLate() throws Exception {
        openingHours.save(new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(12, 0), LocalTime.of(16, 0)));
        String location = book("Ana", "ana@example.com", 3, "2026-12-28", "14:00")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(patch(location + "/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("Reservations can only be cancelled until 2 hours before the start"));
        mvc.perform(get(location)).andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void cannotCancelAnUnknownReservation() throws Exception {
        mvc.perform(patch("/api/reservations/" + UNKNOWN_CODE + "/cancel")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void showsStaffTheReservationsOfADay() throws Exception {
        book("Ana", "ana@example.com", 3, "12:30").andExpect(status().isCreated());

        mvc.perform(get("/api/admin/reservations").param("date", "2027-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].customerName", contains("Ana")));
        mvc.perform(get("/api/admin/reservations").param("date", "2027-01-16"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void publishesTheApiDocumentation() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/reservations'].post").exists());
    }

    private ResultActions book(String name, String email, int partySize, String startTime) throws Exception {
        return book(name, email, partySize, "2027-01-15", startTime);
    }

    private ResultActions book(String name, String email, int partySize, String date, String startTime)
            throws Exception {
        return mvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerName": "%s", "customerEmail": "%s", "partySize": %d,
                 "date": "%s", "startTime": "%s"}
                """.formatted(name, email, partySize, date, startTime)));
    }
}
