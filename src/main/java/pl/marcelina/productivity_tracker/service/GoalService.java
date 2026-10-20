package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.goal.GoalRequestDto;
import pl.marcelina.productivity_tracker.dto.goal.GoalResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.GoalMapper;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.List;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final CurrentUserProvider currentUserProvider;

    public GoalService(
            GoalRepository goalRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.goalRepository = goalRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<GoalResponseDto> getAllGoals() {
        User currentUser = currentUserProvider.getCurrentUser();

        return goalRepository.findByUser(currentUser)
                .stream()
                .map(GoalMapper::toResponseDto)
                .toList();
    }

    public GoalResponseDto getGoalById(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        Goal goal = goalRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono celu o id " + id
                        )
                );

        return GoalMapper.toResponseDto(goal);
    }

    public GoalResponseDto createGoal(GoalRequestDto requestDto) {
        User currentUser = currentUserProvider.getCurrentUser();

        Goal goal = GoalMapper.toEntity(requestDto);
        goal.setUser(currentUser);

        Goal savedGoal = goalRepository.save(goal);

        return GoalMapper.toResponseDto(savedGoal);
    }

    public GoalResponseDto updateGoal(Long id, GoalRequestDto requestDto) {
        User currentUser = currentUserProvider.getCurrentUser();

        Goal goal = goalRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono celu o id " + id
                        )
                );

        goal.setTitle(requestDto.title());
        goal.setDescription(requestDto.description());
        goal.setType(requestDto.type());
        goal.setTargetMetric(requestDto.targetMetric());
        goal.setDeadline(requestDto.deadline());

        Goal updatedGoal = goalRepository.save(goal);

        return GoalMapper.toResponseDto(updatedGoal);
    }

    public void deleteGoal(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        Goal goal = goalRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono celu o id " + id
                        )
                );

        goalRepository.delete(goal);
    }
}