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
import java.util.UUID;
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

    /**
     * Books the smallest free table for the party, or explains which rule is
     * broken.
     */
    @Transactional
    public Reservation create(CreateReservationRequest request) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime start = request.date().atTime(request.startTime());
        List<DiningTable> tables = tableRepository.findAll();
        List<Reservation> reservations = reservationRepository.findByDateOrderByStartTime(request.date());

        if (!ReservationRules.isValidPartySize(request.partySize(), largestCapacity(tables))) {
            throw new BookingRuleException("We have no table large enough for this party");
        }
        if (!ReservationRules.isWithinBookingWindow(start, now)) {
            throw new BookingRuleException("Reservations must be in the future and at most 60 days ahead");
        }
        if (!fitsInAnyPeriod(start)) {
            throw new BookingRuleException("The reservation does not fit in our opening hours");
        }
        if (!isPossibleStart(start)) {
            throw new BookingRuleException("Reservations start every 30 minutes from the opening time");
        }
        DiningTable table = TableAssignment.findTable(tables, reservations, request.partySize(), start)
                .orElseThrow(() -> new BookingRuleException("All suitable tables are taken at that time"));

        return reservationRepository.save(new Reservation(request.customerName(), request.customerEmail(),
                request.customerPhone(), request.partySize(), request.date(), request.startTime(), table));
    }

    @Transactional(readOnly = true)
    public Reservation findByCode(UUID code) {
        return reservationRepository.findByCode(code).orElseThrow(() -> new ReservationNotFoundException(code));
    }

    /** All reservations of a day, cancelled ones included. */
    @Transactional(readOnly = true)
    public List<Reservation> findByDate(LocalDate date) {
        return reservationRepository.findByDateOrderByStartTime(date);
    }

    /** Cancels a reservation, which frees its table. */
    @Transactional
    public Reservation cancel(UUID code) {
        Reservation reservation = findByCode(code);
        if (!ReservationRules.canBeCancelled(reservation.startsAt(), LocalDateTime.now(clock))) {
            throw new BookingRuleException("Reservations can only be cancelled until 2 hours before the start");
        }
        reservation.cancel();
        return reservation;
    }

    private boolean fitsInAnyPeriod(LocalDateTime start) {
        LocalDate date = start.toLocalDate();
        LocalDateTime end = start.plusMinutes(Reservation.DEFAULT_DURATION_MINUTES);
        for (OpeningHours period : openingHoursRepository.findByDayOfWeekOrderByOpensAt(date.getDayOfWeek())) {
            if (ReservationRules.fitsInOpenPeriod(start, end,
                    date.atTime(period.getOpensAt()), date.atTime(period.getClosesAt()))) {
                return true;
            }
        }
        return false;
    }

    /** The API only accepts the times that it offers. */
    private boolean isPossibleStart(LocalDateTime start) {
        LocalDate date = start.toLocalDate();
        for (OpeningHours period : openingHoursRepository.findByDayOfWeekOrderByOpensAt(date.getDayOfWeek())) {
            if (Availability.possibleStarts(date.atTime(period.getOpensAt()), date.atTime(period.getClosesAt()))
                    .contains(start)) {
                return true;
            }
        }
        return false;
    }

    private static int largestCapacity(List<DiningTable> tables) {
        int largest = 0;
        for (DiningTable table : tables) {
            if (table.isActive() && table.getCapacity() > largest) {
                largest = table.getCapacity();
            }
        }
        return largest;
    }
}
