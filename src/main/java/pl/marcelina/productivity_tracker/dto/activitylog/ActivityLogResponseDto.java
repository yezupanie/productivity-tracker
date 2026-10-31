package pl.marcelina.productivity_tracker.dto.activitylog;

import pl.marcelina.productivity_tracker.entity.enums.Category;

import java.time.LocalDate;

public record ActivityLogResponseDto(
        Long id,
        LocalDate date,
        Integer durationMinutes,
        Category category,
        Long taskId
) {
}