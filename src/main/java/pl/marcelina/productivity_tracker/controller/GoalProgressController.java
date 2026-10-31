package pl.marcelina.productivity_tracker.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.marcelina.productivity_tracker.dto.analytics.GoalProgressDto;
import pl.marcelina.productivity_tracker.service.analytics.GoalProgressService;

import java.util.List;

@RestController
@RequestMapping("/analytics/goal-progress")
public class GoalProgressController {

    private final GoalProgressService goalProgressService;

    public GoalProgressController(GoalProgressService goalProgressService) {
        this.goalProgressService = goalProgressService;
    }

    @GetMapping
    public List<GoalProgressDto> getGoalProgress() {
        return goalProgressService.getGoalProgress();
    }
}