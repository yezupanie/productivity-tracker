package pl.marcelina.productivity_tracker.dto.analytics;

import pl.marcelina.productivity_tracker.entity.enums.Category;

public record CategoryDurationDto(
        Category category,
        long totalMinutes
) {
}