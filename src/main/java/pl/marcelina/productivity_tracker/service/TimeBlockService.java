package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.exception.InvalidRequestException;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.TimeBlockMapper;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;

import java.util.List;

@Service
public class TimeBlockService {

    private final TimeBlockRepository timeBlockRepository;
    private final TaskRepository taskRepository;

    public TimeBlockService(
            TimeBlockRepository timeBlockRepository,
            TaskRepository taskRepository
    ) {
        this.timeBlockRepository = timeBlockRepository;
        this.taskRepository = taskRepository;
    }

    public List<TimeBlockResponseDto> getAllTimeBlocks() {
        List<TimeBlock> timeBlocks = timeBlockRepository.findAll();

        return timeBlocks.stream()
                .map(TimeBlockMapper::toResponseDto)
                .toList();
    }

    public TimeBlockResponseDto getTimeBlockById(Long id) {
        TimeBlock timeBlock = timeBlockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Nie znaleziono bloku czasowego o id " + id)
                );

        return TimeBlockMapper.toResponseDto(timeBlock);
    }

    public TimeBlockResponseDto createTimeBlock(TimeBlockRequestDto dto) {
        validateTimeRange(dto);

        TimeBlock timeBlock = TimeBlockMapper.toEntity(dto);
        assignTaskIfPresent(timeBlock, dto.taskId());

        TimeBlock savedTimeBlock = timeBlockRepository.save(timeBlock);

        return TimeBlockMapper.toResponseDto(savedTimeBlock);
    }

    public TimeBlockResponseDto updateTimeBlock(Long id, TimeBlockRequestDto dto) {
        validateTimeRange(dto);

        TimeBlock timeBlock = timeBlockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Nie znaleziono bloku czasowego o id " + id)
                );

        timeBlock.setDate(dto.date());
        timeBlock.setStartTime(dto.startTime());
        timeBlock.setEndTime(dto.endTime());
        timeBlock.setCategory(dto.category());
        assignTaskIfPresent(timeBlock, dto.taskId());

        TimeBlock updatedTimeBlock = timeBlockRepository.save(timeBlock);

        return TimeBlockMapper.toResponseDto(updatedTimeBlock);
    }

    public void deleteTimeBlock(Long id) {
        if (!timeBlockRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono bloku czasowego o id " + id);
        }

        timeBlockRepository.deleteById(id);
    }

    private void validateTimeRange(TimeBlockRequestDto dto) {
        if (!dto.endTime().isAfter(dto.startTime())) {
            throw new InvalidRequestException(
                    "Godzina zakończenia musi być późniejsza niż godzina rozpoczęcia"
            );
        }
    }

    private void assignTaskIfPresent(TimeBlock timeBlock, Long taskId) {
        if (taskId == null) {
            timeBlock.setTask(null);
            return;
        }

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Nie znaleziono zadania o id " + taskId)
                );

        timeBlock.setTask(task);
    }
}