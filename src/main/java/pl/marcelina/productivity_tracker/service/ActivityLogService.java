package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.ActivityLogMapper;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public ActivityLogService(ActivityLogRepository activityLogRepository,
                              CurrentUserProvider currentUserProvider) {
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<ActivityLogResponseDto> getAllActivityLogs() {
        User currentUser = currentUserProvider.getCurrentUser();
        List<ActivityLog> activityLogs = activityLogRepository.findByUser(currentUser);

        return activityLogs.stream()
                .map(ActivityLogMapper::toResponseDto)
                .toList();
    }

    public ActivityLogResponseDto getActivityLogById(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();
        ActivityLog activityLog = activityLogRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono aktywności o id " + id
                        ));

        return ActivityLogMapper.toResponseDto(activityLog);
    }

    public ActivityLogResponseDto createActivityLog(ActivityLogRequestDto dto) {
        User currentUser = currentUserProvider.getCurrentUser();

        ActivityLog activityLog = ActivityLogMapper.toEntity(dto);
        activityLog.setUser(currentUser);

        ActivityLog savedActivityLog = activityLogRepository.save(activityLog);

        return ActivityLogMapper.toResponseDto(savedActivityLog);
    }

    public ActivityLogResponseDto updateActivityLog(Long id, ActivityLogRequestDto dto) {
        User currentUser = currentUserProvider.getCurrentUser();
        ActivityLog activityLog = activityLogRepository.findByIdAndUser(id, currentUser)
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
        User currentUser = currentUserProvider.getCurrentUser();
        ActivityLog activityLog = activityLogRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono aktywności o id " + id
                        ));

        activityLogRepository.delete(activityLog);
    }
}