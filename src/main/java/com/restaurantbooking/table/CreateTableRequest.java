package com.restaurantbooking.table;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** A new table. It starts active. */
public record CreateTableRequest(@NotNull @Positive Integer number, @NotNull @Positive Integer capacity) {
}
