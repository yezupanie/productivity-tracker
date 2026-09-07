package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.task.TaskResponseDto;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.mapper.TaskMapper;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.dto.task.TaskRequestDto;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.entity.Goal;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final GoalRepository goalRepository;

    public TaskService(TaskRepository taskRepository, GoalRepository goalRepository) {
        this.taskRepository = taskRepository;
        this.goalRepository = goalRepository;
    }

    public List<TaskResponseDto> getAllTasks() {
        List<Task> tasks = taskRepository.findAll();
        return tasks.stream()
                .map(TaskMapper::toResponseDto)
                .toList();
    }

    public TaskResponseDto createTask(TaskRequestDto requestDto) {
        Task task = TaskMapper.toEntity(requestDto);
        assignGoalIfPresent(task, requestDto.goalId());

        Task savedTask = taskRepository.save(task);
        return TaskMapper.toResponseDto(savedTask);
    }

    public TaskResponseDto getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono zadania o id " + id));
        return TaskMapper.toResponseDto(task);
    }

    public TaskResponseDto updateTask(Long id, TaskRequestDto requestDto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono zadania o id " + id));

        task.setTitle(requestDto.title());
        task.setDescription(requestDto.description());
        assignGoalIfPresent(task, requestDto.goalId());

        Task updatedTask = taskRepository.save(task);
        return TaskMapper.toResponseDto(updatedTask);
    }


    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono zadania o id " + id);
        }
        taskRepository.deleteById(id);
    }

    private void assignGoalIfPresent(Task task, Long goalId) {
        if (goalId == null) {
            task.setGoal(null);
            return;
        }

        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono celu o id " + goalId));
        task.setGoal(goal);
    }
}
