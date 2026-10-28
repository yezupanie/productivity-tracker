package pl.marcelina.productivity_tracker.service.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.analytics.RecommendationDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private TimeBlockRepository timeBlockRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private RecommendationService recommendationService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");

        when(currentUserProvider.getCurrentUser()).thenReturn(testUser);
    }

    private ActivityLog buildActivityLog(LocalDate date, int minutes, Category category) {
        ActivityLog log = new ActivityLog();
        log.setDate(date);
        log.setDurationMinutes(minutes);
        log.setCategory(category);
        return log;
    }

    @Test
    void getRecommendations_shouldReturnEmptyList_whenNoActivityAtAllInWindow() {
        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of());

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result).isEmpty();
    }

    @Test
    void getRecommendations_shouldFlagNeglectedCategories_whenOnlyOneCategoryHasActivity() {
        ActivityLog naukaLog = buildActivityLog(LocalDate.now(), 60, Category.NAUKA);

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of(naukaLog));
        when(goalRepository.findByUser(testUser)).thenReturn(List.of());

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result)
                .extracting(RecommendationDto::type)
                .contains("NEGLECTED_CATEGORY");

        long neglectedCount = result.stream()
                .filter(r -> r.type().equals("NEGLECTED_CATEGORY"))
                .count();
        assertThat(neglectedCount).isEqualTo(Category.values().length - 1);
    }

    @Test
    void getRecommendations_shouldIgnoreTimeBlocks_whenCheckingNeglectedCategories() {
        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of());

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result).isEmpty();
        verify(timeBlockRepository, never()).findByUserAndDateBetween(any(), any(), any());
    }

    @Test
    void getRecommendations_shouldFlagGoal_whenDeadlineApproachingAndNoRelatedTasks() {
        Goal goal = new Goal();
        goal.setTitle("Nauczyć się Springa");
        goal.setDeadline(LocalDate.now().plusDays(3));

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, testUser)).thenReturn(List.of());

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result)
                .extracting(RecommendationDto::type)
                .contains("GOAL_DEADLINE_APPROACHING");
    }

    @Test
    void getRecommendations_shouldFlagGoal_whenRelatedTaskHasNoRecentTimeBlock() {
        Goal goal = new Goal();
        goal.setTitle("Przeczytać 12 książek");
        goal.setDeadline(LocalDate.now().plusDays(2));

        Task task = new Task();
        task.setTitle("Przeczytać rozdział 5");

        TimeBlock oldBlock = new TimeBlock();
        oldBlock.setDate(LocalDate.now().minusDays(20));
        oldBlock.setStartTime(LocalTime.of(9, 0));
        oldBlock.setEndTime(LocalTime.of(10, 0));
        oldBlock.setCategory(Category.NAUKA);

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, testUser)).thenReturn(List.of(task));
        when(timeBlockRepository.findByTaskAndUser(task, testUser)).thenReturn(List.of(oldBlock));

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result)
                .extracting(RecommendationDto::type)
                .contains("GOAL_DEADLINE_APPROACHING");
    }

    @Test
    void getRecommendations_shouldNotFlagGoal_whenRelatedTaskHasRecentTimeBlock() {
        Goal goal = new Goal();
        goal.setTitle("Przeczytać 12 książek");
        goal.setDeadline(LocalDate.now().plusDays(2));

        Task task = new Task();
        task.setTitle("Przeczytać rozdział 5");

        TimeBlock recentBlock = new TimeBlock();
        recentBlock.setDate(LocalDate.now().minusDays(2));
        recentBlock.setStartTime(LocalTime.of(9, 0));
        recentBlock.setEndTime(LocalTime.of(10, 0));
        recentBlock.setCategory(Category.NAUKA);

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of(goal));
        when(taskRepository.findByGoalAndUser(goal, testUser)).thenReturn(List.of(task));
        when(timeBlockRepository.findByTaskAndUser(task, testUser)).thenReturn(List.of(recentBlock));

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result)
                .extracting(RecommendationDto::type)
                .doesNotContain("GOAL_DEADLINE_APPROACHING");
    }

    @Test
    void getRecommendations_shouldNotFlagGoal_whenDeadlineIsFarInFuture() {
        Goal goal = new Goal();
        goal.setTitle("Cel odległy");
        goal.setDeadline(LocalDate.now().plusDays(30));

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of(goal));

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result)
                .extracting(RecommendationDto::type)
                .doesNotContain("GOAL_DEADLINE_APPROACHING");
    }

    @Test
    void getRecommendations_shouldSkipGoal_whenGoalHasNoDeadline() {
        Goal goal = new Goal();
        goal.setTitle("Cel bez terminu");

        when(activityLogRepository.findByUserAndDateBetween(any(), any(), any())).thenReturn(List.of());
        when(goalRepository.findByUser(testUser)).thenReturn(List.of(goal));

        List<RecommendationDto> result = recommendationService.getRecommendations();

        assertThat(result).isEmpty();
    }
}