package com.restaurantbooking.openinghours;

import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpeningHoursRepository extends JpaRepository<OpeningHours, Long> {

    /** The opening periods of a day, earliest first. Empty if the restaurant is closed. */
    List<OpeningHours> findByDayOfWeekOrderByOpensAt(DayOfWeek dayOfWeek);
}
