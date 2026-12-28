package com.restaurantbooking.reservation;

import com.restaurantbooking.openinghours.OpeningHours;
import com.restaurantbooking.openinghours.OpeningHoursRepository;
import com.restaurantbooking.table.DiningTable;
import com.restaurantbooking.table.DiningTableRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Loads the data that the booking rules need and applies them. */
@Service
public class ReservationService {

    private final DiningTableRepository tableRepository;
    private final OpeningHoursRepository openingHoursRepository;
    private final ReservationRepository reservationRepository;
    private final Clock clock;

    public ReservationService(DiningTableRepository tableRepository,
            OpeningHoursRepository openingHoursRepository,
            ReservationRepository reservationRepository, Clock clock) {
        this.tableRepository = tableRepository;
        this.openingHoursRepository = openingHoursRepository;
        this.reservationRepository = reservationRepository;
        this.clock = clock;
    }

    /** The start times of a day at which the party can book. */
    @Transactional(readOnly = true)
    public List<LocalDateTime> findFreeStarts(LocalDate date, int partySize) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<DiningTable> tables = tableRepository.findAll();
        List<Reservation> reservations = reservationRepository.findByDateOrderByStartTime(date);                         
        List<LocalDateTime> freeStarts = new ArrayList<>();
        for (OpeningHours period : openingHoursRepository.findByDayOfWeekOrderByOpensAt(date.getDayOfWeek())) {
            LocalDateTime opensAt = date.atTime(period.getOpensAt());
            LocalDateTime closesAt = date.atTime(period.getClosesAt());                             
            freeStarts.addAll(Availability.freeStarts(opensAt, closesAt, tables, reservations, partySize, now));                                  
        }
        return freeStarts;
    }
}