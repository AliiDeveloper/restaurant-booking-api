package com.restaurantbooking.openinghours;

import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Manages the opening hours. Existing reservations do not change when the hours do. */
@Service
public class OpeningHoursService {

    private static final Comparator<OpeningPeriod> BY_DAY_AND_TIME =
            Comparator.comparing(OpeningPeriod::dayOfWeek).thenComparing(OpeningPeriod::opensAt);

    private final OpeningHoursRepository repository;

    public OpeningHoursService(OpeningHoursRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public WeeklyOpeningHours findWeek() {
        return new WeeklyOpeningHours(repository.findAll().stream()
                .map(hours -> new OpeningPeriod(hours.getDayOfWeek(), hours.getOpensAt(), hours.getClosesAt()))
                .sorted(BY_DAY_AND_TIME)
                .toList());
    }

    /** Deletes the old week and saves the new one. If anything fails, the old week stays. */
    @Transactional
    public WeeklyOpeningHours replaceWeek(WeeklyOpeningHours week) {
        List<OpeningPeriod> periods = week.periods().stream().sorted(BY_DAY_AND_TIME).toList();
        checkPeriods(periods);
        repository.deleteAllInBatch();
        for (OpeningPeriod period : periods) {
            repository.save(new OpeningHours(period.dayOfWeek(), period.opensAt(), period.closesAt()));
        }
        return new WeeklyOpeningHours(periods);
    }

    /** The periods must be sorted, so that each one only has to be compared with the previous one. */
    private static void checkPeriods(List<OpeningPeriod> periods) {
        OpeningPeriod previous = null;
        for (OpeningPeriod period : periods) {
            if (!period.closesAt().isAfter(period.opensAt())) {
                throw new InvalidOpeningHoursException("A period must close after it opens: " + period.dayOfWeek());
            }
            if (previous != null && previous.dayOfWeek() == period.dayOfWeek()
                    && period.opensAt().isBefore(previous.closesAt())) {
                throw new InvalidOpeningHoursException("Two periods overlap: " + period.dayOfWeek());
            }
            previous = period;
        }
    }
}
