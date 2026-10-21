package pl.marcelina.productivity_tracker.service.analytics;

import org.springframework.stereotype.Service;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RecommendationService {

    private static final int NEGLECTED_CATEGORY_WINDOW_DAYS = 7;
    private static final int GOAL_DEADLINE_WINDOW_DAYS = 7;
    private static final int ACTIVITY_LOOKBACK_DAYS = 14;

    private final TimeBlockRepository timeBlockRepository;
    private final ActivityLogRepository activityLogRepository;
    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;
    private final CurrentUserProvider currentUserProvider;

    public RecommendationService(TimeBlockRepository timeBlockRepository,
                                 ActivityLogRepository activityLogRepository,
                                 GoalRepository goalRepository,
                                 TaskRepository taskRepository,
                                 CurrentUserProvider currentUserProvider) {
        this.timeBlockRepository = timeBlockRepository;
        this.activityLogRepository = activityLogRepository;
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<RecommendationDto> getRecommendations() {
        User currentUser = currentUserProvider.getCurrentUser();

        List<RecommendationDto> recommendations = new ArrayList<>();
        recommendations.addAll(checkNeglectedCategories(currentUser));
        recommendations.addAll(checkGoalsWithoutRecentActivity(currentUser));

        return recommendations;
    }

    private List<RecommendationDto> checkNeglectedCategories(User currentUser) {
        LocalDate today = LocalDate.now();
        LocalDate windowStart = today.minusDays(NEGLECTED_CATEGORY_WINDOW_DAYS);

        List<TimeBlock> blocks = timeBlockRepository.findByUserAndDateBetween(currentUser, windowStart, today);
        List<ActivityLog> logs = activityLogRepository.findByUserAndDateBetween(currentUser, windowStart, today);

        Set<Category> activeCategories = new HashSet<>();
        blocks.forEach(block -> activeCategories.add(block.getCategory()));
        logs.forEach(log -> activeCategories.add(log.getCategory()));

        if (activeCategories.isEmpty()) {
            return List.of();
        }

        List<RecommendationDto> recommendations = new ArrayList<>();
        for (Category category : Category.values()) {
            if (!activeCategories.contains(category)) {
                recommendations.add(new RecommendationDto(
                        "NEGLECTED_CATEGORY",
                        "Kategoria " + category + " nie pojawiła się w ciągu ostatnich "
                                + NEGLECTED_CATEGORY_WINDOW_DAYS + " dni."
                ));
            }
        }
        return recommendations;
    }

    private List<RecommendationDto> checkGoalsWithoutRecentActivity(User currentUser) {
        LocalDate today = LocalDate.now();
        LocalDate deadlineThreshold = today.plusDays(GOAL_DEADLINE_WINDOW_DAYS);
        LocalDate lookbackStart = today.minusDays(ACTIVITY_LOOKBACK_DAYS);

        List<Goal> upcomingGoals = goalRepository.findByUser(currentUser).stream()
                .filter(goal -> !goal.getDeadline().isBefore(today))
                .filter(goal -> !goal.getDeadline().isAfter(deadlineThreshold))
                .toList();

        List<RecommendationDto> recommendations = new ArrayList<>();

        for (Goal goal : upcomingGoals) {
            List<Task> relatedTasks = taskRepository.findByGoalAndUser(goal, currentUser);

            boolean hasRecentActivity = relatedTasks.stream()
                    .anyMatch(task -> !timeBlockRepository.findByTaskAndUser(task, currentUser).stream()
                            .filter(timeBlock -> !timeBlock.getDate().isBefore(lookbackStart))
                            .toList()
                            .isEmpty());

            if (relatedTasks.isEmpty() || !hasRecentActivity) {
                recommendations.add(new RecommendationDto(
                        "GOAL_DEADLINE_APPROACHING",
                        "Cel \"" + goal.getTitle() + "\" ma termin " + goal.getDeadline()
                                + ", ale brak powiązanej aktywności w ciągu ostatnich "
                                + ACTIVITY_LOOKBACK_DAYS + " dni."
                ));
            }
        }
        return recommendations;
    }
}