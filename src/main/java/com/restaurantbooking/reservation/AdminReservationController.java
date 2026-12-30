package com.restaurantbooking.reservation;

import com.restaurantbooking.SecurityConfiguration;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The day view for staff. */
@RestController
@SecurityRequirement(name = SecurityConfiguration.STAFF_LOGIN)
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {

    private final ReservationService service;

    public AdminReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReservationResponse> findByDate(@RequestParam LocalDate date) {
        return service.findByDate(date).stream().map(ReservationResponse::from).toList();
    }
}
