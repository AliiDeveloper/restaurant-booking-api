package com.restaurantbooking;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Replaces the clock: in the tests it is always 28 December 2026, 13:00. */
@TestConfiguration(proxyBeanMethods = false)
public class FixedClockConfiguration {

    @Bean
    @Primary
    Clock fixedClock() {
        ZoneId zone = ZoneId.of("Europe/Luxembourg");
        return Clock.fixed(ZonedDateTime.of(2026, 12, 28, 13, 0, 0, 0, zone).toInstant(), zone);
    }
}
