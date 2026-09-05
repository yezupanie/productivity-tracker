package pl.marcelina.productivity_tracker.mapper;

import pl.marcelina.productivity_tracker.dto.goal.GoalRequestDto;
import pl.marcelina.productivity_tracker.dto.goal.GoalResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;

public class GoalMapper {

    public static GoalResponseDto toResponseDto(Goal goal) {
        return new GoalResponseDto(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription(),
                goal.getType(),
                goal.getTargetMetric(),
                goal.getDeadline()
        );
    }

    public static Goal toEntity(GoalRequestDto dto) {
        Goal goal = new Goal();
        goal.setTitle(dto.title());
        goal.setDescription(dto.description());
        goal.setType(dto.type());
        goal.setTargetMetric(dto.targetMetric());
        goal.setDeadline(dto.deadline());
        return goal;
    }
}