package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.goal.GoalResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.mapper.GoalMapper;
import pl.marcelina.productivity_tracker.repository.GoalRepository;

import java.util.List;

@Service
public class GoalService {

    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    public List<GoalResponseDto> getAllGoals() {
        List<Goal> goals = goalRepository.findAll();
        return goals.stream()
                .map(GoalMapper::toResponseDto)
                .toList();
    }
}