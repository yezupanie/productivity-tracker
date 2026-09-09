package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.mapper.TimeBlockMapper;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;

import java.util.List;

@Service
public class TimeBlockService {

    private final TimeBlockRepository timeBlockRepository;

    public TimeBlockService(TimeBlockRepository timeBlockRepository) {
        this.timeBlockRepository = timeBlockRepository;
    }

    public List<TimeBlockResponseDto> getAllTimeBlocks() {
        List<TimeBlock> timeBlocks = timeBlockRepository.findAll();

        return timeBlocks.stream()
                .map(TimeBlockMapper::toResponseDto)
                .toList();
    }
}