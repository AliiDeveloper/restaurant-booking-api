package com.restaurantbooking.reservation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

/** What a customer sends to book a table. The maximum lengths match the database columns. */
public record CreateReservationRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Email @Size(max = 254) String customerEmail,
        @Size(max = 30) String customerPhone,
        @NotNull @Positive Integer partySize,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime) {
}
