package com.restaurantbooking;

import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Fills an empty database so that the API can be tried out. Only runs with the "demo" profile. */
@Component
@Profile("demo")
public class DemoData implements ApplicationRunner {

    private final DiningTableRepository tables;
    private final OpeningHoursRepository openingHours;

    public DemoData(DiningTableRepository tables, OpeningHoursRepository openingHours) {
        this.tables = tables;
        this.openingHours = openingHours;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (tables.count() > 0 || openingHours.count() > 0) {
            return;
        }
        tables.saveAll(List.of(new DiningTable(1, 2), new DiningTable(2, 2), new DiningTable(3, 4),
                new DiningTable(4, 4), new DiningTable(5, 6), new DiningTable(6, 8)));
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day != DayOfWeek.MONDAY) { // Closed on Mondays
                openingHours.save(new OpeningHours(day, LocalTime.of(12, 0), LocalTime.of(14, 30)));
                openingHours.save(new OpeningHours(day, LocalTime.of(18, 0), LocalTime.of(22, 0)));
            }
        }
    }
}
