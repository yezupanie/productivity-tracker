package pl.marcelina.productivity_tracker.dto.analytics;

import pl.marcelina.productivity_tracker.entity.enums.Category;

public record CategoryComparisonDto(
        Category category,
        long plannedMinutes,
        long actualMinutes,
        long differenceMinutes
) {
}