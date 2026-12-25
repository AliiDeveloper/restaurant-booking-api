package com.restaurantbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RestaurantBookingApplicationTests {

    /** Fails if a migration breaks or an entity does not match the schema. */
    @Test
    void contextLoads() {
    }
}
