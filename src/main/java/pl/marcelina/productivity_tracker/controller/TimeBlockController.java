package pl.marcelina.productivity_tracker.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.marcelina.productivity_tracker.dto.timeblock.TimeBlockRequestDto;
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

    @GetMapping("/{id}")
    public TimeBlockResponseDto getTimeBlockById(@PathVariable Long id) {
        return timeBlockService.getTimeBlockById(id);
    }

    @PostMapping
    public ResponseEntity<TimeBlockResponseDto> createTimeBlock(@Valid @RequestBody TimeBlockRequestDto requestDto) {
        TimeBlockResponseDto responseDto = timeBlockService.createTimeBlock(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/{id}")
    public TimeBlockResponseDto updateTimeBlock(@PathVariable Long id, @Valid @RequestBody TimeBlockRequestDto requestDto) {
        return timeBlockService.updateTimeBlock(id, requestDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeBlock(@PathVariable Long id) {
        timeBlockService.deleteTimeBlock(id);
        return ResponseEntity.noContent().build();
    }
}