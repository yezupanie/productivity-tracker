package pl.marcelina.productivity_tracker.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekRangeCalculator {

    private WeekRangeCalculator() {
    }

    public static LocalDate startOfWeek(LocalDate anyDateInWeek) {
        return anyDateInWeek.with(DayOfWeek.MONDAY);
    }

    public static LocalDate endOfWeek(LocalDate anyDateInWeek) {
        return startOfWeek(anyDateInWeek).plusDays(6);
    }
}