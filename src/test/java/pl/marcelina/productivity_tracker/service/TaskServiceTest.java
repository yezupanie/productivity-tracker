package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.task.TaskRequestDto;
import pl.marcelina.productivity_tracker.dto.task.TaskResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private GoalRepository goalRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void getTaskById_shouldReturnTask_whenTaskExists() {
        Task task = new Task();
        task.setTitle("Nauka Javy");
        task.setDescription("Powtorka Spring Boot");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponseDto result = taskService.getTaskById(1L);

        assertThat(result.title()).isEqualTo("Nauka Javy");
        assertThat(result.description()).isEqualTo("Powtorka Spring Boot");
    }

    @Test
    void getTaskById_shouldThrowException_whenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createTask_shouldReturnSavedTask_whenNoGoalProvided() {
        TaskRequestDto requestDto = new TaskRequestDto("Trening", "Bieganie 5km", null);

        Task savedTask = new Task();
        savedTask.setTitle("Trening");
        savedTask.setDescription("Bieganie 5km");

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponseDto result = taskService.createTask(requestDto);

        assertThat(result.title()).isEqualTo("Trening");
        assertThat(result.description()).isEqualTo("Bieganie 5km");
        assertThat(result.goalId()).isNull();
        verify(goalRepository, never()).findById(any());
    }

    @Test
    void createTask_shouldAssignGoal_whenGoalIdProvided() {
        TaskRequestDto requestDto = new TaskRequestDto("Rozdzial 5", "Przeczytac", 1L);

        Goal goal = new Goal();
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponseDto result = taskService.createTask(requestDto);

        assertThat(result.title()).isEqualTo("Rozdzial 5");
        verify(goalRepository).findById(1L);
    }

    @Test
    void createTask_shouldThrowException_whenGoalDoesNotExist() {
        TaskRequestDto requestDto = new TaskRequestDto("Rozdzial 5", "Przeczytac", 99L);

        when(goalRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTask_shouldUpdateAndReturnTask_whenTaskExists() {
        Task existingTask = new Task();
        existingTask.setTitle("Stary tytul");
        existingTask.setDescription("Stary opis");

        TaskRequestDto requestDto = new TaskRequestDto("Nowy tytul", "Nowy opis", null);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(existingTask)).thenReturn(existingTask);

        TaskResponseDto result = taskService.updateTask(1L, requestDto);

        assertThat(result.title()).isEqualTo("Nowy tytul");
        assertThat(result.description()).isEqualTo("Nowy opis");
    }

    @Test
    void updateTask_shouldThrowException_whenTaskDoesNotExist() {
        TaskRequestDto requestDto = new TaskRequestDto("Tytul", "Opis", null);

        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTask_shouldDeleteTask_whenTaskExists() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository).deleteById(1L);
    }

    @Test
    void deleteTask_shouldThrowException_whenTaskDoesNotExist() {
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).deleteById(any());
    }
}