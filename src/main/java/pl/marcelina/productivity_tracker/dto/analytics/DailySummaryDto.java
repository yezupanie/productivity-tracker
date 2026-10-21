package pl.marcelina.productivity_tracker.dto.analytics;

import java.time.LocalDate;
import java.util.List;

public record DailySummaryDto(
        LocalDate date,
        List<CategoryDurationDto> timeByCategory
) {
}