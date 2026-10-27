package pl.marcelina.productivity_tracker.dto.task;

import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.entity.enums.Priority;

import java.time.LocalDate;

public record TaskResponseDto(
        Long id,
        String title,
        String description,
        Long goalId,
        Category category,
        Priority priority,
        LocalDate deadline
) {
}