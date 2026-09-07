package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.goal.GoalResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.mapper.GoalMapper;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.dto.goal.GoalRequestDto;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;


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

    public GoalResponseDto getGoalById(Long id) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono celu o id " + id));
        return GoalMapper.toResponseDto(goal);
    }

    public GoalResponseDto createGoal(GoalRequestDto requestDto) {
        Goal goal = GoalMapper.toEntity(requestDto);
        Goal savedGoal = goalRepository.save(goal);
        return GoalMapper.toResponseDto(savedGoal);
    }

    public GoalResponseDto updateGoal(Long id, GoalRequestDto requestDto) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono celu o id " + id));

        goal.setTitle(requestDto.title());
        goal.setDescription(requestDto.description());
        goal.setType(requestDto.type());
        goal.setTargetMetric(requestDto.targetMetric());
        goal.setDeadline(requestDto.deadline());

        Goal updatedGoal = goalRepository.save(goal);
        return GoalMapper.toResponseDto(updatedGoal);
    }

    public void deleteGoal(Long id) {
        if (!goalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono celu o id " + id);
        }
        goalRepository.deleteById(id);
    }
}