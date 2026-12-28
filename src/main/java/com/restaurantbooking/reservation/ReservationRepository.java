package com.restaurantbooking.reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** All reservations of a day, cancelled ones included. Loads their tables in the same query. */
    @EntityGraph(attributePaths = "diningTable")
    List<Reservation> findByDateOrderByStartTime(LocalDate date);

    /** Also loads the table, because the response shows its number. */
    @Override
    @EntityGraph(attributePaths = "diningTable")
    Optional<Reservation> findById(Long id);
}
