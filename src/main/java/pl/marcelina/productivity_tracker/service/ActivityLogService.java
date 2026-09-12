package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.ActivityLogMapper;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;

import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public List<ActivityLogResponseDto> getAllActivityLogs() {
        List<ActivityLog> activityLogs = activityLogRepository.findAll();

        return activityLogs.stream()
                .map(ActivityLogMapper::toResponseDto)
                .toList();
    }

    public ActivityLogResponseDto getActivityLogById(Long id) {
        ActivityLog activityLog = activityLogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono aktywności o id " + id
                        ));

        return ActivityLogMapper.toResponseDto(activityLog);
    }

    public ActivityLogResponseDto createActivityLog(ActivityLogRequestDto dto) {
        ActivityLog activityLog = ActivityLogMapper.toEntity(dto);

        ActivityLog savedActivityLog = activityLogRepository.save(activityLog);

        return ActivityLogMapper.toResponseDto(savedActivityLog);
    }

    public ActivityLogResponseDto updateActivityLog(Long id, ActivityLogRequestDto dto) {
        ActivityLog activityLog = activityLogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono aktywności o id " + id
                        ));

        activityLog.setDate(dto.date());
        activityLog.setDurationMinutes(dto.durationMinutes());
        activityLog.setCategory(dto.category());

        ActivityLog updatedActivityLog = activityLogRepository.save(activityLog);

        return ActivityLogMapper.toResponseDto(updatedActivityLog);
    }

    public void deleteActivityLog(Long id) {
        if (!activityLogRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Nie znaleziono aktywności o id " + id
            );
        }

        activityLogRepository.deleteById(id);
    }
}