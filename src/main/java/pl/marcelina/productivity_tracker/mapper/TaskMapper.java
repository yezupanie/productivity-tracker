package pl.marcelina.productivity_tracker.mapper;

import pl.marcelina.productivity_tracker.dto.task.TaskRequestDto;
import pl.marcelina.productivity_tracker.dto.task.TaskResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;

public class TaskMapper {

    public static TaskResponseDto toResponseDto(Task task) {
        Long goalId = (task.getGoal() != null) ? task.getGoal().getId() : null;

        return new TaskResponseDto(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                goalId
        );
    }

    public static Task toEntity(TaskRequestDto dto) {
        Task task = new Task();
        task.setTitle(dto.title());
        task.setDescription(dto.description());
        return task;
    }
}