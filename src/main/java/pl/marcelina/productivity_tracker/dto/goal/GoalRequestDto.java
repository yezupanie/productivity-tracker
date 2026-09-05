package pl.marcelina.productivity_tracker.dto.goal;

import pl.marcelina.productivity_tracker.entity.enums.GoalType;

import java.time.LocalDate;

public record GoalRequestDto(
        String title,
        String description,
        GoalType type,
        String targetMetric,
        LocalDate deadline
) {
}