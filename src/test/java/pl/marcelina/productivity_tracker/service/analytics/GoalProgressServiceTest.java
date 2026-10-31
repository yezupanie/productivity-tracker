package pl.marcelina.productivity_tracker.service.analytics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.analytics.GoalProgressDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.GoalType;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoalProgressServiceTest {

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private User user;

    @InjectMocks
    private GoalProgressService goalProgressService;

    private Goal goal() {
        Goal goal = mock(Goal.class);
        when(goal.getId()).thenReturn(1L);
        when(goal.getTitle()).thenReturn("Nauka Javy");
        when(goal.getType()).thenReturn(GoalType.SHORT_TERM);
        when(goal.getTargetMetric()).thenReturn("100 godzin");
        when(goal.getDeadline()).thenReturn(LocalDate.of(2026, 12, 31));
        return goal;
    }

    private ActivityLog log(Integer minutes) {
        ActivityLog log = mock(ActivityLog.class);
        when(log.getDurationMinutes()).thenReturn(minutes);
        return log;
    }

    @Test
    void getGoalProgress_sumsMinutesOfActivitiesLinkedToGoal() {
        Goal goal = goal();
        Task task = mock(Task.class);
        ActivityLog first = log(60);
        ActivityLog second = log(30);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(goalRepository.findByUser(user)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, user)).thenReturn(List.of(task));
        when(activityLogRepository.findByUserAndTask_Goal(user, goal)).thenReturn(List.of(first, second));

        List<GoalProgressDto> result = goalProgressService.getGoalProgress();

        assertEquals(1, result.size());
        GoalProgressDto progress = result.get(0);
        assertEquals("Nauka Javy", progress.title());
        assertEquals(1, progress.taskCount());
        assertEquals(2, progress.activityCount());
        assertEquals(90, progress.totalMinutes());
    }

    @Test
    void getGoalProgress_goalWithoutActivities_hasZeroMinutes() {
        Goal goal = goal();

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(goalRepository.findByUser(user)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, user)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndTask_Goal(user, goal)).thenReturn(List.of());

        GoalProgressDto progress = goalProgressService.getGoalProgress().get(0);

        assertEquals(0, progress.taskCount());
        assertEquals(0, progress.activityCount());
        assertEquals(0, progress.totalMinutes());
    }

    @Test
    void getGoalProgress_ignoresActivitiesWithoutDuration() {
        Goal goal = goal();
        ActivityLog withoutDuration = log(null);
        ActivityLog withDuration = log(45);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(goalRepository.findByUser(user)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, user)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndTask_Goal(user, goal))
                .thenReturn(List.of(withoutDuration, withDuration));

        GoalProgressDto progress = goalProgressService.getGoalProgress().get(0);

        assertEquals(45, progress.totalMinutes());
    }

    @Test
    void getGoalProgress_noGoals_returnsEmptyList() {
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(goalRepository.findByUser(user)).thenReturn(List.of());

        assertTrue(goalProgressService.getGoalProgress().isEmpty());
    }
}