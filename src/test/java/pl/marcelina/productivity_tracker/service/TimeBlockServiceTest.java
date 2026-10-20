package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.exception.InvalidRequestException;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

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

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private TimeBlockService timeBlockService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");

        when(currentUserProvider.getCurrentUser()).thenReturn(testUser);
    }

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

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void createTimeBlock_shouldSaveWithoutTask_whenTaskIdIsNull() {
        TimeBlockRequestDto requestDto = validRequest(null);

        when(timeBlockRepository.save(any(TimeBlock.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TimeBlockResponseDto result =
                timeBlockService.createTimeBlock(requestDto);

        assertThat(result.taskId()).isNull();

        verify(taskRepository, never()).findByIdAndUser(any(), any());
        verify(timeBlockRepository).save(argThat(block ->
                block.getUser() == testUser
        ));
    }

    @Test
    void createTimeBlock_shouldAssignTask_whenTaskIdProvided() {
        TimeBlockRequestDto requestDto = validRequest(1L);
        Task task = new Task();

        when(taskRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(task));

        when(timeBlockRepository.save(any(TimeBlock.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TimeBlockResponseDto result =
                timeBlockService.createTimeBlock(requestDto);

        assertThat(result.category()).isEqualTo(Category.NAUKA);

        verify(taskRepository).findByIdAndUser(1L, testUser);
        verify(timeBlockRepository).save(argThat(block ->
                block.getUser() == testUser && block.getTask() == task
        ));
    }

    @Test
    void createTimeBlock_shouldThrowException_whenTaskDoesNotExist() {
        TimeBlockRequestDto requestDto = validRequest(99L);

        when(taskRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> timeBlockService.createTimeBlock(requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void getTimeBlockById_shouldReturnTimeBlock_whenExists() {
        TimeBlock timeBlock = new TimeBlock();
        timeBlock.setCategory(Category.SPORT);

        when(timeBlockRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(timeBlock));

        TimeBlockResponseDto result =
                timeBlockService.getTimeBlockById(1L);

        assertThat(result.category()).isEqualTo(Category.SPORT);
    }

    @Test
    void getTimeBlockById_shouldThrowException_whenDoesNotExist() {
        when(timeBlockRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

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

        assertThatThrownBy(() ->
                timeBlockService.updateTimeBlock(1L, requestDto))
                .isInstanceOf(InvalidRequestException.class);

        verify(timeBlockRepository, never()).findByIdAndUser(any(), any());
    }

    @Test
    void updateTimeBlock_shouldThrowException_whenTimeBlockDoesNotExist() {
        TimeBlockRequestDto requestDto = validRequest(null);

        when(timeBlockRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                timeBlockService.updateTimeBlock(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).save(any());
    }

    @Test
    void deleteTimeBlock_shouldDelete_whenExists() {
        TimeBlock timeBlock = new TimeBlock();

        when(timeBlockRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(timeBlock));

        timeBlockService.deleteTimeBlock(1L);

        verify(timeBlockRepository).delete(timeBlock);
    }

    @Test
    void deleteTimeBlock_shouldThrowException_whenDoesNotExist() {
        when(timeBlockRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> timeBlockService.deleteTimeBlock(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(timeBlockRepository, never()).delete(any(TimeBlock.class));
    }
}