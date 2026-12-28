package com.restaurantbooking;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** The restaurant's clock. Services ask it for the time, so tests can replace it with a fixed one. */
@Configuration
public class ClockConfiguration {

    @Bean
    Clock clock(@Value("${restaurant.time-zone}") ZoneId timeZone) {
        return Clock.system(timeZone);
    }
}
