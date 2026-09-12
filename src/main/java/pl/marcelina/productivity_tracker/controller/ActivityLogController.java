package pl.marcelina.productivity_tracker.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogRequestDto;
import pl.marcelina.productivity_tracker.dto.activitylog.ActivityLogResponseDto;
import pl.marcelina.productivity_tracker.service.ActivityLogService;

import java.util.List;

@RestController
@RequestMapping("/activity-logs")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public List<ActivityLogResponseDto> getAllActivityLogs() {
        return activityLogService.getAllActivityLogs();
    }

    @GetMapping("/{id}")
    public ActivityLogResponseDto getActivityLogById(@PathVariable Long id) {
        return activityLogService.getActivityLogById(id);
    }

    @PostMapping
    public ResponseEntity<ActivityLogResponseDto> createActivityLog(
            @Valid @RequestBody ActivityLogRequestDto requestDto) {

        ActivityLogResponseDto responseDto =
                activityLogService.createActivityLog(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @PutMapping("/{id}")
    public ActivityLogResponseDto updateActivityLog(
            @PathVariable Long id,
            @Valid @RequestBody ActivityLogRequestDto requestDto) {

        return activityLogService.updateActivityLog(id, requestDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivityLog(@PathVariable Long id) {
        activityLogService.deleteActivityLog(id);

        return ResponseEntity.noContent().build();
    }
}