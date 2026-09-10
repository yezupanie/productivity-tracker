package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.exception.InvalidRequestException;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeBlockServiceTest {

    @Mock
    private TimeBlockRepository timeBlockRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TimeBlockService timeBlockService;

    private TimeBlockRequestDto validRequest(Long taskId) {
        return new TimeBlockRequestDto(
                LocalDate.of(2026, 9, 10),
                LocalTime.of(9, 0),
                LocalTime.of(10, 30),
                Category.NAUKA,
                taskId
        );
    }

    @Test
    void createTimeBlock_shouldThrowException_whenEndTimeBeforeStartTime() {
        TimeBlockRequestDto requestDto = new TimeBlockRequestDto(
                LocalDate.of(2026, 9, 10),
                LocalTime.of(10, 0),
                LocalTime.of(9, 0),
                Category.NAUKA,
                null
        );

        assertThatThrownBy(() -> timeBlockService.createTimeBlock(requestDto))
                .isInstanceOf(InvalidRequestException.class);

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void createTimeBlock_shouldThrowException_whenEndTimeEqualsStartTime() {
        LocalTime sameTime = LocalTime.of(9, 0);
        TimeBlockRequestDto requestDto = new TimeBlockRequestDto(
                LocalDate.of(2026, 9, 10),
                sameTime,
                sameTime,
                Category.NAUKA,
                null
        );

        assertThatThrownBy(() -> timeBlockService.createTimeBlock(requestDto))
                .isInstanceOf(InvalidRequestException.class);
    }

    @Test
    void createTimeBlock_shouldSaveWithoutTask_whenTaskIdIsNull() {
        TimeBlockRequestDto requestDto = validRequest(null);

        when(timeBlockRepository.save(any(TimeBlock.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TimeBlockResponseDto result = timeBlockService.createTimeBlock(requestDto);

        assertThat(result.taskId()).isNull();
        verify(taskRepository, never()).findById(any());
    }

    @Test
    void createTimeBlock_shouldAssignTask_whenTaskIdProvided() {
        TimeBlockRequestDto requestDto = validRequest(1L);
        Task task = new Task();

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(timeBlockRepository.save(any(TimeBlock.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TimeBlockResponseDto result = timeBlockService.createTimeBlock(requestDto);

        assertThat(result.category()).isEqualTo(Category.NAUKA);
        verify(taskRepository).findById(1L);
    }

    @Test
    void createTimeBlock_shouldThrowException_whenTaskDoesNotExist() {
        TimeBlockRequestDto requestDto = validRequest(99L);

        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> timeBlockService.createTimeBlock(requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void getTimeBlockById_shouldReturnTimeBlock_whenExists() {
        TimeBlock timeBlock = new TimeBlock();
        timeBlock.setCategory(Category.SPORT);

        when(timeBlockRepository.findById(1L)).thenReturn(Optional.of(timeBlock));

        TimeBlockResponseDto result = timeBlockService.getTimeBlockById(1L);

        assertThat(result.category()).isEqualTo(Category.SPORT);
    }

    @Test
    void getTimeBlockById_shouldThrowException_whenDoesNotExist() {
        when(timeBlockRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> timeBlockService.getTimeBlockById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateTimeBlock_shouldThrowException_whenTimeRangeInvalid() {
        TimeBlockRequestDto requestDto = new TimeBlockRequestDto(
                LocalDate.of(2026, 9, 10),
                LocalTime.of(12, 0),
                LocalTime.of(11, 0),
                Category.NAUKA,
                null
        );

        assertThatThrownBy(() -> timeBlockService.updateTimeBlock(1L, requestDto))
                .isInstanceOf(InvalidRequestException.class);

        verify(timeBlockRepository, never()).findById(any());
    }

    @Test
    void updateTimeBlock_shouldThrowException_whenTimeBlockDoesNotExist() {
        TimeBlockRequestDto requestDto = validRequest(null);

        when(timeBlockRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> timeBlockService.updateTimeBlock(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void deleteTimeBlock_shouldDelete_whenExists() {
        when(timeBlockRepository.existsById(1L)).thenReturn(true);

        timeBlockService.deleteTimeBlock(1L);

        verify(timeBlockRepository).deleteById(1L);
    }

    @Test
    void deleteTimeBlock_shouldThrowException_whenDoesNotExist() {
        when(timeBlockRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> timeBlockService.deleteTimeBlock(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).deleteById(any());
    }
}