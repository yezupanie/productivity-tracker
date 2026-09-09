package pl.marcelina.productivity_tracker.dto.timeblock;

import pl.marcelina.productivity_tracker.entity.enums.Category;

import java.time.LocalDate;
import java.time.LocalTime;

public record TimeBlockResponseDto(
        Long id,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Category category,
        Long taskId
) {
}