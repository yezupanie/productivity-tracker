package pl.marcelina.productivity_tracker.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockResponseDto;
import pl.marcelina.productivity_tracker.service.TimeBlockService;

import java.util.List;

@RestController
@RequestMapping("/time-blocks")
public class TimeBlockController {

    private final TimeBlockService timeBlockService;

    public TimeBlockController(TimeBlockService timeBlockService) {
        this.timeBlockService = timeBlockService;
    }

    @GetMapping
    public List<TimeBlockResponseDto> getAllTimeBlocks() {
        return timeBlockService.getAllTimeBlocks();
    }
}