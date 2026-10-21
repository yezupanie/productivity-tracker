package pl.marcelina.productivity_tracker.dto.analytics;

import java.time.LocalDate;
import java.util.List;

public record WeeklySummaryDto(
        LocalDate weekStart,
        LocalDate weekEnd,
        List<CategoryDurationDto> timeByCategory
) {
}