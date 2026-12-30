package com.restaurantbooking.reservation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints for customers. The decisions are made in the service, not here. */
@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping("/availability")
    public AvailabilityResponse availability(@RequestParam LocalDate date, @RequestParam @Positive int partySize) {
        List<LocalTime> startTimes = service.findFreeStarts(date, partySize).stream()
                .map(LocalDateTime::toLocalTime)
                .toList();
        return new AvailabilityResponse(date, partySize, startTimes);
    }

    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody CreateReservationRequest request) {
        Reservation reservation = service.create(request);
        return ResponseEntity.created(URI.create("/api/reservations/" + reservation.getCode()))
                .body(ReservationResponse.from(reservation));
    }

    @GetMapping("/reservations/{code}")
    public ReservationResponse findByCode(@PathVariable UUID code) {
        return ReservationResponse.from(service.findByCode(code));
    }

    @PatchMapping("/reservations/{code}/cancel")
    public ReservationResponse cancel(@PathVariable UUID code) {
        return ReservationResponse.from(service.cancel(code));
    }
}
