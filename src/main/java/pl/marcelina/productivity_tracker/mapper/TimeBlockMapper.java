package pl.marcelina.productivity_tracker.mapper;

import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.entity.TimeBlock;

public class TimeBlockMapper {

    public static TimeBlockResponseDto toResponseDto(TimeBlock timeBlock) {
        return new TimeBlockResponseDto(
                timeBlock.getId(),
                timeBlock.getDate(),
                timeBlock.getStartTime(),
                timeBlock.getEndTime(),
                timeBlock.getCategory(),
                timeBlock.getTask() != null ? timeBlock.getTask().getId() : null
        );
    }

    public static TimeBlock toEntity(TimeBlockRequestDto dto) {
        TimeBlock timeBlock = new TimeBlock();

        timeBlock.setDate(dto.date());
        timeBlock.setStartTime(dto.startTime());
        timeBlock.setEndTime(dto.endTime());
        timeBlock.setCategory(dto.category());

        return timeBlock;
    }
}