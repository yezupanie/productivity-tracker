package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivityLogServiceTest {

    @Mock
    private ActivityLogRepository activityLogRepository;

    @InjectMocks
    private ActivityLogService activityLogService;

    private ActivityLogRequestDto validRequest() {
        return new ActivityLogRequestDto(
                LocalDate.of(2026, 9, 10),
                90,
                Category.NAUKA
        );
    }

    @Test
    void createActivityLog_shouldReturnSavedActivityLog() {
        ActivityLogRequestDto requestDto = validRequest();

        ActivityLog savedActivityLog = new ActivityLog();
        savedActivityLog.setDate(requestDto.date());
        savedActivityLog.setDurationMinutes(requestDto.durationMinutes());
        savedActivityLog.setCategory(requestDto.category());

        when(activityLogRepository.save(any(ActivityLog.class)))
                .thenReturn(savedActivityLog);

        ActivityLogResponseDto result =
                activityLogService.createActivityLog(requestDto);

        assertThat(result.date()).isEqualTo(LocalDate.of(2026, 9, 10));
        assertThat(result.durationMinutes()).isEqualTo(90);
        assertThat(result.category()).isEqualTo(Category.NAUKA);

        verify(activityLogRepository).save(any(ActivityLog.class));
    }

    @Test
    void getActivityLogById_shouldReturnActivityLog_whenExists() {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setDate(LocalDate.of(2026, 9, 10));
        activityLog.setDurationMinutes(120);
        activityLog.setCategory(Category.SPORT);

        when(activityLogRepository.findById(1L))
                .thenReturn(Optional.of(activityLog));

        ActivityLogResponseDto result =
                activityLogService.getActivityLogById(1L);

        assertThat(result.date())
                .isEqualTo(LocalDate.of(2026, 9, 10));
        assertThat(result.durationMinutes())
                .isEqualTo(120);
        assertThat(result.category())
                .isEqualTo(Category.SPORT);

        verify(activityLogRepository).findById(1L);
    }

    @Test
    void getActivityLogById_shouldThrowException_whenActivityLogDoesNotExist() {
        when(activityLogRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                activityLogService.getActivityLogById(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(activityLogRepository).findById(99L);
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
                Category.SPORT
        );

        when(activityLogRepository.findById(1L))
                .thenReturn(Optional.of(existingActivityLog));

        when(activityLogRepository.save(existingActivityLog))
                .thenReturn(existingActivityLog);

        ActivityLogResponseDto result =
                activityLogService.updateActivityLog(1L, requestDto);

        assertThat(result.date())
                .isEqualTo(LocalDate.of(2026, 9, 11));
        assertThat(result.durationMinutes())
                .isEqualTo(120);
        assertThat(result.category())
                .isEqualTo(Category.SPORT);

        verify(activityLogRepository).findById(1L);
        verify(activityLogRepository).save(existingActivityLog);
    }

    @Test
    void updateActivityLog_shouldThrowException_whenActivityLogDoesNotExist() {
        ActivityLogRequestDto requestDto = validRequest();

        when(activityLogRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                activityLogService.updateActivityLog(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(activityLogRepository).findById(99L);
        verify(activityLogRepository, never()).save(any());
    }

    @Test
    void deleteActivityLog_shouldDelete_whenExists() {
        when(activityLogRepository.existsById(1L))
                .thenReturn(true);

        activityLogService.deleteActivityLog(1L);

        verify(activityLogRepository).existsById(1L);
        verify(activityLogRepository).deleteById(1L);
    }

    @Test
    void deleteActivityLog_shouldThrowException_whenActivityLogDoesNotExist() {
        when(activityLogRepository.existsById(99L))
                .thenReturn(false);

        assertThatThrownBy(() ->
                activityLogService.deleteActivityLog(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(activityLogRepository).existsById(99L);
        verify(activityLogRepository, never()).deleteById(any());
    }
}