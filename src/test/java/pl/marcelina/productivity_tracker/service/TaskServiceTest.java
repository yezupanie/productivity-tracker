package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.marcelina.productivity_tracker.dto.task.TaskRequestDto;
import pl.marcelina.productivity_tracker.dto.task.TaskResponseDto;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.List;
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

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private TaskService taskService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");

        when(currentUserProvider.getCurrentUser()).thenReturn(testUser);
    }

    @Test
    void getAllTasks_shouldReturnTasksForCurrentUser() {
        Task task = new Task();
        task.setTitle("Nauka Javy");
        task.setDescription("Powtorka Spring Boot");

        when(taskRepository.findByUser(testUser))
                .thenReturn(List.of(task));

        List<TaskResponseDto> result = taskService.getAllTasks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Nauka Javy");
    }

    @Test
    void getTaskById_shouldReturnTask_whenTaskExists() {
        Task task = new Task();
        task.setTitle("Nauka Javy");
        task.setDescription("Powtorka Spring Boot");

        when(taskRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(task));

        TaskResponseDto result = taskService.getTaskById(1L);

        assertThat(result.title()).isEqualTo("Nauka Javy");
        assertThat(result.description()).isEqualTo("Powtorka Spring Boot");
    }

    @Test
    void getTaskById_shouldThrowException_whenTaskDoesNotExist() {
        when(taskRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createTask_shouldReturnSavedTask_whenNoGoalProvided() {
        TaskRequestDto requestDto =
                new TaskRequestDto("Trening", "Bieganie 5km", null, null, null, null);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponseDto result = taskService.createTask(requestDto);

        assertThat(result.title()).isEqualTo("Trening");
        assertThat(result.description()).isEqualTo("Bieganie 5km");
        assertThat(result.goalId()).isNull();

        verify(goalRepository, never()).findByIdAndUser(any(), any());
        verify(taskRepository).save(argThat(task -> task.getUser() == testUser));
    }

    @Test
    void createTask_shouldAssignGoal_whenGoalIdProvided() {
        TaskRequestDto requestDto =
                new TaskRequestDto("Rozdzial 5", "Przeczytac", 1L, null, null, null);

        Goal goal = new Goal();

        when(goalRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(goal));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponseDto result = taskService.createTask(requestDto);

        assertThat(result.title()).isEqualTo("Rozdzial 5");

        verify(goalRepository).findByIdAndUser(1L, testUser);
        verify(taskRepository).save(argThat(task ->
                task.getUser() == testUser && task.getGoal() == goal
        ));
    }

    @Test
    void createTask_shouldThrowException_whenGoalDoesNotExist() {
        TaskRequestDto requestDto =
                new TaskRequestDto("Rozdzial 5", "Przeczytac", 99L, null, null, null);

        when(goalRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateTask_shouldUpdateAndReturnTask_whenTaskExists() {
        Task existingTask = new Task();
        existingTask.setTitle("Stary tytul");
        existingTask.setDescription("Stary opis");

        TaskRequestDto requestDto =
                new TaskRequestDto("Nowy tytul", "Nowy opis", null, null, null, null);

        when(taskRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(existingTask));

        when(taskRepository.save(existingTask)).thenReturn(existingTask);

        TaskResponseDto result = taskService.updateTask(1L, requestDto);

        assertThat(result.title()).isEqualTo("Nowy tytul");
        assertThat(result.description()).isEqualTo("Nowy opis");
    }

    @Test
    void updateTask_shouldThrowException_whenTaskDoesNotExist() {
        TaskRequestDto requestDto =
                new TaskRequestDto("Tytul", "Opis", null, null, null, null);

        when(taskRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(99L, requestDto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTask_shouldDeleteTask_whenTaskExists() {
        Task task = new Task();

        when(taskRepository.findByIdAndUser(1L, testUser))
                .thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_shouldThrowException_whenTaskDoesNotExist() {
        when(taskRepository.findByIdAndUser(99L, testUser))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(taskRepository, never()).delete(any(Task.class));
    }
}