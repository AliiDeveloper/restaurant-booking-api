package com.restaurantbooking;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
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

/** Staff manage the tables and the opening hours. */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser // Already logged in. SecurityTest checks the login itself.
@Transactional
@Import({TestcontainersConfiguration.class, FixedClockConfiguration.class})
class AdminApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DiningTableRepository tables;

    @Autowired
    private OpeningHoursRepository openingHours;

    @Test
    void listsTheTablesByNumber() throws Exception {
        tables.save(new DiningTable(2, 4));
        tables.save(new DiningTable(1, 6));

        mvc.perform(get("/api/admin/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].number", contains(1, 2)));
    }

    @Test
    void addsAnActiveTable() throws Exception {
        addTable(7, 4)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.number").value(7))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void rejectsATableWithoutSeats() throws Exception {
        addTable(7, 0)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", contains("capacity must be greater than 0")));
    }

    @Test
    void rejectsANewTableWithARepeatedNumber() throws Exception {
        tables.save(new DiningTable(1, 4));

        addTable(1, 2)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Another table already has that number"));
    }

    @Test
    void changesATable() throws Exception {
        Long id = tables.save(new DiningTable(1, 4)).getId();

        updateTable(id, 1, 5, false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capacity").value(5))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void rejectsAChangeToARepeatedNumber() throws Exception {
        tables.save(new DiningTable(1, 4));
        Long id = tables.save(new DiningTable(2, 4)).getId();

        updateTable(id, 1, 4, true).andExpect(status().isConflict());
    }

    @Test
    void returnsNotFoundForAnUnknownTable() throws Exception {
        updateTable(999999L, 1, 4, true)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Table 999999 does not exist"));
    }

    @Test
    void replacesTheOpeningHoursOfTheWeek() throws Exception {
        openingHours.save(new OpeningHours(DayOfWeek.FRIDAY, LocalTime.of(12, 0), LocalTime.of(14, 30)));

        replaceWeek("""
                {"dayOfWeek": "FRIDAY", "opensAt": "18:00", "closesAt": "22:00"},
                {"dayOfWeek": "FRIDAY", "opensAt": "12:00", "closesAt": "15:00"},
                {"dayOfWeek": "TUESDAY", "opensAt": "12:00", "closesAt": "15:00"}
                """).andExpect(status().isOk());

        mvc.perform(get("/api/admin/opening-hours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.periods[*].dayOfWeek", contains("TUESDAY", "FRIDAY", "FRIDAY")))
                .andExpect(jsonPath("$.periods[*].closesAt", contains("15:00:00", "15:00:00", "22:00:00")));
    }

    @Test
    void rejectsAPeriodThatClosesBeforeItOpens() throws Exception {
        replaceWeek("""
                {"dayOfWeek": "FRIDAY", "opensAt": "15:00", "closesAt": "12:00"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("A period must close after it opens: FRIDAY"));
    }

    @Test
    void rejectsOverlappingPeriods() throws Exception {
        replaceWeek("""
                {"dayOfWeek": "FRIDAY", "opensAt": "12:00", "closesAt": "15:00"},
                {"dayOfWeek": "FRIDAY", "opensAt": "14:00", "closesAt": "18:00"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Two periods overlap: FRIDAY"));
    }

    @Test
    void rejectsAPeriodWithoutAnOpeningTime() throws Exception {
        replaceWeek("""
                {"dayOfWeek": "FRIDAY", "closesAt": "15:00"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", contains("periods[0].opensAt must not be null")));
    }

    private ResultActions addTable(int number, int capacity) throws Exception {
        return mvc.perform(post("/api/admin/tables").contentType(MediaType.APPLICATION_JSON).content("""
                {"number": %d, "capacity": %d}
                """.formatted(number, capacity)));
    }

    private ResultActions updateTable(Long id, int number, int capacity, boolean active) throws Exception {
        return mvc.perform(put("/api/admin/tables/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                {"number": %d, "capacity": %d, "active": %b}
                """.formatted(number, capacity, active)));
    }

    private ResultActions replaceWeek(String periods) throws Exception {
        return mvc.perform(put("/api/admin/opening-hours").contentType(MediaType.APPLICATION_JSON)
                .content("{\"periods\": [" + periods + "]}"));
    }
}
