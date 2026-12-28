package com.restaurantbooking.openinghours;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** The opening periods of the whole week. A day without periods is closed. */
public record WeeklyOpeningHours(@NotNull List<@NotNull @Valid OpeningPeriod> periods) {
}
