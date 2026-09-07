package pl.marcelina.productivity_tracker.controller;

import pl.marcelina.productivity_tracker.dto.goal.GoalResponseDto;
import pl.marcelina.productivity_tracker.service.GoalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import pl.marcelina.productivity_tracker.dto.goal.GoalRequestDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public List<GoalResponseDto> getAllGoals() {
        return goalService.getAllGoals();
    }

    @GetMapping("/{id}")
    public GoalResponseDto getGoalById(@PathVariable Long id) {
        return goalService.getGoalById(id);
    }

    @PostMapping
    public ResponseEntity<GoalResponseDto> createGoal(@Valid @RequestBody GoalRequestDto requestDto) {
        GoalResponseDto responseDto = goalService.createGoal(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/{id}")
    public GoalResponseDto updateGoal(@PathVariable Long id, @Valid @RequestBody GoalRequestDto requestDto) {
        return goalService.updateGoal(id, requestDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.noContent().build();
    }
}