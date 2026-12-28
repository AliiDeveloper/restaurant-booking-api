package com.restaurantbooking.table;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** The new values of a table. An inactive table takes no new reservations. */
public record UpdateTableRequest(
        @NotNull @Positive Integer number,
        @NotNull @Positive Integer capacity,
        @NotNull Boolean active) {
}
