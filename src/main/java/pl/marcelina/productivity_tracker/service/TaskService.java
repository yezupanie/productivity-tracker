package pl.marcelina.productivity_tracker.service;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.task.TaskRequestDto;
import pl.marcelina.productivity_tracker.dto.task.TaskResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.mapper.TaskMapper;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final GoalRepository goalRepository;
    private final CurrentUserProvider currentUserProvider;

    public TaskService(
            TaskRepository taskRepository,
            GoalRepository goalRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.taskRepository = taskRepository;
        this.goalRepository = goalRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<TaskResponseDto> getAllTasks() {
        User currentUser = currentUserProvider.getCurrentUser();

        return taskRepository.findByUser(currentUser)
                .stream()
                .map(TaskMapper::toResponseDto)
                .toList();
    }

    public TaskResponseDto getTaskById(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono zadania o id " + id
                        )
                );

        return TaskMapper.toResponseDto(task);
    }

    public TaskResponseDto createTask(TaskRequestDto requestDto) {
        User currentUser = currentUserProvider.getCurrentUser();

        Task task = TaskMapper.toEntity(requestDto);
        task.setUser(currentUser);

        assignGoalIfPresent(task, requestDto.goalId(), currentUser);

        Task savedTask = taskRepository.save(task);

        return TaskMapper.toResponseDto(savedTask);
    }

    public TaskResponseDto updateTask(Long id, TaskRequestDto requestDto) {
        User currentUser = currentUserProvider.getCurrentUser();

        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono zadania o id " + id
                        )
                );

        task.setTitle(requestDto.title());
        task.setDescription(requestDto.description());
        task.setCategory(requestDto.category());
        task.setPriority(requestDto.priority());
        task.setDeadline(requestDto.deadline());

        assignGoalIfPresent(task, requestDto.goalId(), currentUser);
        Task updatedTask = taskRepository.save(task);

        return TaskMapper.toResponseDto(updatedTask);
    }

    public void deleteTask(Long id) {
        User currentUser = currentUserProvider.getCurrentUser();

        Task task = taskRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono zadania o id " + id
                        )
                );

        taskRepository.delete(task);
    }

    private void assignGoalIfPresent(
            Task task,
            Long goalId,
            User currentUser
    ) {
        if (goalId == null) {
            task.setGoal(null);
            return;
        }

        Goal goal = goalRepository.findByIdAndUser(goalId, currentUser)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Nie znaleziono celu o id " + goalId
                        )
                );

        task.setGoal(goal);
    }
}