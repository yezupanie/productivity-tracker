package pl.marcelina.productivity_tracker.service.analytics;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.analytics.CategoryDurationDto;
import pl.marcelina.productivity_tracker.dto.analytics.DailySummaryDto;
import pl.marcelina.productivity_tracker.dto.analytics.WeeklySummaryDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;
import pl.marcelina.productivity_tracker.util.WeekRangeCalculator;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SummaryService {

    private final ActivityLogRepository activityLogRepository;
    private final CurrentUserProvider currentUserProvider;

    public SummaryService(
            ActivityLogRepository activityLogRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.activityLogRepository = activityLogRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public DailySummaryDto getDailySummary(LocalDate date) {
        User currentUser = currentUserProvider.getCurrentUser();

        List<ActivityLog> logs =
                activityLogRepository.findByUserAndDate(currentUser, date);

        List<CategoryDurationDto> timeByCategory = aggregateByCategory(logs);

        return new DailySummaryDto(date, timeByCategory);
    }

    public WeeklySummaryDto getWeeklySummary(LocalDate anyDateInWeek) {
        LocalDate weekStart = WeekRangeCalculator.startOfWeek(anyDateInWeek);
        LocalDate weekEnd = WeekRangeCalculator.endOfWeek(anyDateInWeek);

        User currentUser = currentUserProvider.getCurrentUser();

        List<ActivityLog> logs =
                activityLogRepository.findByUserAndDateBetween(
                        currentUser, weekStart, weekEnd
                );

        List<CategoryDurationDto> timeByCategory = aggregateByCategory(logs);

        return new WeeklySummaryDto(weekStart, weekEnd, timeByCategory);
    }

    private List<CategoryDurationDto> aggregateByCategory(List<ActivityLog> logs) {
        Map<Category, Long> minutesByCategory = new EnumMap<>(Category.class);

        for (ActivityLog log : logs) {
            minutesByCategory.merge(
                    log.getCategory(),
                    log.getDurationMinutes().longValue(),
                    Long::sum
            );
        }

        return minutesByCategory.entrySet().stream()
                .map(entry -> new CategoryDurationDto(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }
}