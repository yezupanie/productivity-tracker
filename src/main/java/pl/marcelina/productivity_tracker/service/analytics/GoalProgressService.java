package pl.marcelina.productivity_tracker.service.analytics;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.analytics.GoalProgressDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.Goal;
import pl.marcelina.productivity_tracker.entity.Task;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.GoalRepository;
import pl.marcelina.productivity_tracker.repository.TaskRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.util.ArrayList;
import java.util.List;

@Service
public class GoalProgressService {

    private final GoalRepository goalRepository;
    private final TaskRepository taskRepository;
    private final ActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public GoalProgressService(GoalRepository goalRepository,
                               TaskRepository taskRepository,
                               ActivityLogRepository activityLogRepository,
                               CurrentUserProvider currentUserProvider) {
        this.goalRepository = goalRepository;
        this.taskRepository = taskRepository;
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<GoalProgressDto> getGoalProgress() {
        User user = currentUserProvider.getCurrentUser();
        List<GoalProgressDto> result = new ArrayList<>();

        for (Goal goal : goalRepository.findByUser(user)) {
            List<Task> tasks = taskRepository.findByGoalAndUser(goal, user);
            List<ActivityLog> logs = activityLogRepository.findByUserAndTask_Goal(user, goal);

            long totalMinutes = 0;
            for (ActivityLog log : logs) {
                if (log.getDurationMinutes() != null) {
                    totalMinutes += log.getDurationMinutes();
                }
            }

            result.add(new GoalProgressDto(
                    goal.getId(),
                    goal.getTitle(),
                    goal.getType(),
                    goal.getTargetMetric(),
                    goal.getDeadline(),
                    tasks.size(),
                    logs.size(),
                    totalMinutes
            ));
        }
        return result;
    }
}