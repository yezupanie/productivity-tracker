package pl.marcelina.productivity_tracker.dto.analytics;

import java.time.LocalDate;
import java.util.List;

public record PlanVsActualDto(
        LocalDate startDate,
        LocalDate endDate,
        List<CategoryComparisonDto> categories
) {
}