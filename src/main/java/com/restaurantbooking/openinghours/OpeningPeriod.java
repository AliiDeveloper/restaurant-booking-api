package com.restaurantbooking.openinghours;

import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

/** One opening period, as the API reads and shows it. */
public record OpeningPeriod(
        @NotNull DayOfWeek dayOfWeek,
        @NotNull LocalTime opensAt,
        @NotNull LocalTime closesAt) {
}
