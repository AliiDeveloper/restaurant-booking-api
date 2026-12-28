package com.restaurantbooking.reservation;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** All reservations of a day, cancelled ones included. Loads their tables in the same query. */
    @EntityGraph(attributePaths = "diningTable")
    List<Reservation> findByDateOrderByStartTime(LocalDate date);
}
