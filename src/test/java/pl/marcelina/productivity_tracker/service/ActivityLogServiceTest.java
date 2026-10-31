package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityLogServiceTest {

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ActivityLogService activityLogService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");

        when(currentUserProvider.getCurrentUser()).thenReturn(testUser);
    }

    private ActivityLogRequestDto validRequest() {
        return new ActivityLogRequestDto(
                LocalDate.of(2026, 9, 10),
                90,
                Category.NAUKA,
                null
        );
    }

    @Test
    void getAllActivityLogs_shouldReturnLogsForCurrentUser() {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setDate(LocalDate.of(2026, 9, 10));
        activityLog.setDurationMinutes(90);
        activityLog.setCategory(Category.NAUKA);

        when(activityLogRepository.findByUser(testUser))
                .thenReturn(List.of(activityLog));

        List<ActivityLogResponseDto> result =
                activityLogService.getAllActivityLogs();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).durationMinutes()).isEqualTo(90);
        verify(activityLogRepository).findByUser(testUser);
    }

    @Test
    void createActivityLog_shouldReturnSavedActivityLog() {
        ActivityLogRequestDto requestDto = validRequest();

        when(activityLogRepository.save(any(ActivityLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ActivityLogResponseDto result =
                activityLogService.createActivityLog(requestDto);

        assertThat(result.date()).isEqualTo(requestDto.date());
        assertThat(result.durationMinutes())
                .isEqualTo(requestDto.durationMinutes());
        assertThat(result.category()).isEqualTo(requestDto.category());

        verify(activityLogRepository).save(argThat(activityLog ->
                activityLog.getUser() == testUser
        ));
    }

    @Test
    void getActivityLogById_shouldReturnActivityLog_whenExists() {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setDate(LocalDate.of(2026, 9, 10));
        activityLog.setDurationMinutes(120);
        activityLog.setCategory(Category.SPORT);

        when(activityLogRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(activityLog));

        ActivityLogResponseDto result =
                activityLogService.getActivityLogById(1L);

        assertThat(result.date()).isEqualTo(LocalDate.of(2026, 9, 10));
        assertThat(result.durationMinutes()).isEqualTo(120);
        assertThat(result.category()).isEqualTo(Category.SPORT);
    }

    @Test
    void getActivityLogById_shouldThrowException_whenActivityLogDoesNotExist() {
        when(activityLogRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                activityLogService.getActivityLogById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateActivityLog_shouldUpdateAndReturnActivityLog_whenExists() {
        ActivityLog existingActivityLog = new ActivityLog();
        existingActivityLog.setDate(LocalDate.of(2026, 9, 10));
        existingActivityLog.setDurationMinutes(60);
        existingActivityLog.setCategory(Category.NAUKA);

        ActivityLogRequestDto requestDto = new ActivityLogRequestDto(
                LocalDate.of(2026, 9, 11),
                120,
                Category.SPORT,
                null
        );

        when(activityLogRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(existingActivityLog));

        when(activityLogRepository.save(existingActivityLog))
                .thenReturn(existingActivityLog);

        ActivityLogResponseDto result =
                activityLogService.updateActivityLog(1L, requestDto);

        assertThat(result.date()).isEqualTo(LocalDate.of(2026, 9, 11));
        assertThat(result.durationMinutes()).isEqualTo(120);
        assertThat(result.category()).isEqualTo(Category.SPORT);

        verify(activityLogRepository).findByIdAndUser(1L, testUser);
        verify(activityLogRepository).save(existingActivityLog);
    }

    @Test
    void updateActivityLog_shouldThrowException_whenActivityLogDoesNotExist() {
        ActivityLogRequestDto requestDto = validRequest();

        when(activityLogRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                activityLogService.updateActivityLog(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(activityLogRepository, never()).save(any());
    }

    @Test
    void deleteActivityLog_shouldDelete_whenExists() {
        ActivityLog activityLog = new ActivityLog();

        when(activityLogRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(activityLog));

        activityLogService.deleteActivityLog(1L);

        verify(activityLogRepository).delete(activityLog);
    }

    @Test
    void deleteActivityLog_shouldThrowException_whenActivityLogDoesNotExist() {
        when(activityLogRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                activityLogService.deleteActivityLog(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(activityLogRepository, never())
                .delete(any(ActivityLog.class));
    }
}