package com.restaurantbooking.openinghours;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/opening-hours")
public class AdminOpeningHoursController {

    private final OpeningHoursService service;

    public AdminOpeningHoursController(OpeningHoursService service) {
        this.service = service;
    }

    @GetMapping
    public WeeklyOpeningHours findWeek() {
        return service.findWeek();
    }

    @PutMapping
    public WeeklyOpeningHours replaceWeek(@Valid @RequestBody WeeklyOpeningHours week) {
        return service.replaceWeek(week);
    }
}
