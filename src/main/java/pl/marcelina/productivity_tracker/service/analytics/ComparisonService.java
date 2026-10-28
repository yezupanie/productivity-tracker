package pl.marcelina.productivity_tracker.service.analytics;

import org.springframework.stereotype.Service;
import pl.marcelina.productivity_tracker.dto.analytics.CategoryComparisonDto;
import pl.marcelina.productivity_tracker.dto.analytics.PlanVsActualDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;
import pl.marcelina.productivity_tracker.util.WeekRangeCalculator;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ComparisonService {

    private final ActivityLogRepository activityLogRepository;
    private final TimeBlockRepository timeBlockRepository;
    private final CurrentUserProvider currentUserProvider;

    public ComparisonService(ActivityLogRepository activityLogRepository,
                             TimeBlockRepository timeBlockRepository,
                             CurrentUserProvider currentUserProvider) {
        this.activityLogRepository = activityLogRepository;
        this.timeBlockRepository = timeBlockRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public PlanVsActualDto getDailyComparison(LocalDate date) {
        return compare(date, date);
    }

    public PlanVsActualDto getWeeklyComparison(LocalDate anyDateInWeek) {
        return compare(
                WeekRangeCalculator.startOfWeek(anyDateInWeek),
                WeekRangeCalculator.endOfWeek(anyDateInWeek)
        );
    }

    private PlanVsActualDto compare(LocalDate startDate, LocalDate endDate) {
        User user = currentUserProvider.getCurrentUser();

        Map<Category, Long> planned = new EnumMap<>(Category.class);
        for (TimeBlock block : timeBlockRepository.findByUserAndDateBetween(user, startDate, endDate)) {
            long minutes = Duration.between(block.getStartTime(), block.getEndTime()).toMinutes();
            planned.merge(block.getCategory(), minutes, Long::sum);
        }

        Map<Category, Long> actual = new EnumMap<>(Category.class);
        for (ActivityLog log : activityLogRepository.findByUserAndDateBetween(user, startDate, endDate)) {
            if (log.getDurationMinutes() == null) {
                continue;
            }
            actual.merge(log.getCategory(), log.getDurationMinutes().longValue(), Long::sum);
        }

        List<CategoryComparisonDto> categories = new ArrayList<>();
        for (Category category : Category.values()) {
            long plannedMinutes = planned.getOrDefault(category, 0L);
            long actualMinutes = actual.getOrDefault(category, 0L);
            if (plannedMinutes == 0 && actualMinutes == 0) {
                continue;
            }
            categories.add(new CategoryComparisonDto(
                    category, plannedMinutes, actualMinutes, actualMinutes - plannedMinutes));
        }
        return new PlanVsActualDto(startDate, endDate, categories);
    }
}