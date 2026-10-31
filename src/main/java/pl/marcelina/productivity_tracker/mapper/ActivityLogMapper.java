package pl.marcelina.productivity_tracker.mapper;

import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;

public class ActivityLogMapper {

    public static ActivityLogResponseDto toResponseDto(ActivityLog activityLog) {
        return new ActivityLogResponseDto(
                activityLog.getId(),
                activityLog.getDate(),
                activityLog.getDurationMinutes(),
                activityLog.getCategory(),
                activityLog.getTask() != null ? activityLog.getTask().getId() : null
        );
    }

    public static ActivityLog toEntity(ActivityLogRequestDto dto) {
        ActivityLog activityLog = new ActivityLog();

        activityLog.setDate(dto.date());
        activityLog.setDurationMinutes(dto.durationMinutes());
        activityLog.setCategory(dto.category());

        return activityLog;
    }
}