package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.InvalidRequestException;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.TimeBlockMapper;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.List;

@Service
public class TimeBlockService {

    private final TimeBlockRepository timeBlockRepository;
    private final TaskRepository taskRepository;
    private final CurrentUserProvider currentUserProvider;

    public TimeBlockService(
            TimeBlockRepository timeBlockRepository,
            TaskRepository taskRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.timeBlockRepository = timeBlockRepository;
        this.taskRepository = taskRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<TimeBlockResponseDto> getAllTimeBlocks() {
        User currentUser = currentUserProvider.getCurrentUser();

        return timeBlockRepository.findByUser(currentUser)
                .stream()
                .map(TimeBlockMapper::toResponseDto)
                .toList();
    }

    public TimeBlockResponseDto getTimeBlockById(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        TimeBlock timeBlock = timeBlockRepository
                .findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono bloku czasowego o id " + id
                        )
                );

        return TimeBlockMapper.toResponseDto(timeBlock);
    }

    public TimeBlockResponseDto createTimeBlock(TimeBlockRequestDto dto) {
        User currentUser = currentUserProvider.getCurrentUser();

        validateTimeRange(dto);

        TimeBlock timeBlock = TimeBlockMapper.toEntity(dto);
        timeBlock.setUser(currentUser);

        assignTaskIfPresent(timeBlock, dto.taskId(), currentUser);

        TimeBlock savedTimeBlock = timeBlockRepository.save(timeBlock);

        return TimeBlockMapper.toResponseDto(savedTimeBlock);
    }

    public TimeBlockResponseDto updateTimeBlock(
            Long id,
            TimeBlockRequestDto dto
    ) {
        User currentUser = currentUserProvider.getCurrentUser();

        validateTimeRange(dto);

        TimeBlock timeBlock = timeBlockRepository
                .findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono bloku czasowego o id " + id
                        )
                );

        timeBlock.setDate(dto.date());
        timeBlock.setStartTime(dto.startTime());
        timeBlock.setEndTime(dto.endTime());
        timeBlock.setCategory(dto.category());

        assignTaskIfPresent(timeBlock, dto.taskId(), currentUser);

        TimeBlock updatedTimeBlock = timeBlockRepository.save(timeBlock);

        return TimeBlockMapper.toResponseDto(updatedTimeBlock);
    }

    public void deleteTimeBlock(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        TimeBlock timeBlock = timeBlockRepository
                .findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono bloku czasowego o id " + id
                        )
                );

        timeBlockRepository.delete(timeBlock);
    }

    private void validateTimeRange(TimeBlockRequestDto dto) {
        if (!dto.endTime().isAfter(dto.startTime())) {
            throw new InvalidRequestException(
                    "Godzina zakończenia musi być późniejsza niż godzina rozpoczęcia"
            );
        }
    }

    private void assignTaskIfPresent(
            TimeBlock timeBlock,
            Long taskId,
            User currentUser
    ) {
        if (taskId == null) {
            timeBlock.setTask(null);
            return;
        }

        Task task = taskRepository.findByIdAndUser(taskId, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono zadania o id " + taskId
                        )
                );

        timeBlock.setTask(task);
    }
}