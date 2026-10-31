package pl.marcelina.productivity_tracker.dto.analytics;

import pl.marcelina.productivity_tracker.entity.enums.GoalType;

import java.time.LocalDate;

public record GoalProgressDto(
        Long goalId,
        String title,
        GoalType type,
        String targetMetric,
        LocalDate deadline,
        int taskCount,
        int activityCount,
        long totalMinutes
) {
}