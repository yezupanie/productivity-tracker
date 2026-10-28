package pl.marcelina.productivity_tracker.service.analytics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.analytics.CategoryComparisonDto;
import pl.marcelina.productivity_tracker.dto.analytics.PlanVsActualDto;
import pl.marcelina.productivity_tracker.entity.ActivityLog;
import pl.marcelina.productivity_tracker.entity.TimeBlock;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.repository.ActivityLogRepository;
import pl.marcelina.productivity_tracker.repository.TimeBlockRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComparisonServiceTest {

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private TimeBlockRepository timeBlockRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private User user;

    @InjectMocks
    private ComparisonService comparisonService;

    private static final LocalDate DAY = LocalDate.of(2026, 10, 27);

    private TimeBlock block(Category category, int startH, int startM, int endH, int endM) {
        TimeBlock block = mock(TimeBlock.class);
        when(block.getCategory()).thenReturn(category);
        when(block.getStartTime()).thenReturn(LocalTime.of(startH, startM));
        when(block.getEndTime()).thenReturn(LocalTime.of(endH, endM));
        return block;
    }

    private ActivityLog activity(Category category, int minutes) {
        ActivityLog log = mock(ActivityLog.class);
        when(log.getCategory()).thenReturn(category);
        when(log.getDurationMinutes()).thenReturn(minutes);
        return log;
    }

    @Test
    void dailyComparison_keepsPlanAndActualSeparate() {
        TimeBlock naukaBlock = block(Category.NAUKA, 7, 45, 8, 30);
        ActivityLog naukaLog = activity(Category.NAUKA, 180);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(timeBlockRepository.findByUserAndDateBetween(user, DAY, DAY))
                .thenReturn(List.of(naukaBlock));
        when(activityLogRepository.findByUserAndDateBetween(user, DAY, DAY))
                .thenReturn(List.of(naukaLog));

        PlanVsActualDto result = comparisonService.getDailyComparison(DAY);

        assertEquals(1, result.categories().size());
        CategoryComparisonDto nauka = result.categories().get(0);
        assertEquals(Category.NAUKA, nauka.category());
        assertEquals(45, nauka.plannedMinutes());
        assertEquals(180, nauka.actualMinutes());
        assertEquals(135, nauka.differenceMinutes());
    }

    @Test
    void dailyComparison_onlyActivities_hasZeroPlan() {
        ActivityLog sportLog = activity(Category.SPORT, 30);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(timeBlockRepository.findByUserAndDateBetween(user, DAY, DAY)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndDateBetween(user, DAY, DAY))
                .thenReturn(List.of(sportLog));

        PlanVsActualDto result = comparisonService.getDailyComparison(DAY);

        CategoryComparisonDto sport = result.categories().get(0);
        assertEquals(0, sport.plannedMinutes());
        assertEquals(30, sport.actualMinutes());
        assertEquals(30, sport.differenceMinutes());
    }

    @Test
    void dailyComparison_onlyPlan_hasZeroActual() {
        TimeBlock blockSport = block(Category.SPORT, 9, 0, 10, 0);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(timeBlockRepository.findByUserAndDateBetween(user, DAY, DAY))
                .thenReturn(List.of(blockSport));
        when(activityLogRepository.findByUserAndDateBetween(user, DAY, DAY)).thenReturn(List.of());

        PlanVsActualDto result = comparisonService.getDailyComparison(DAY);

        CategoryComparisonDto sport = result.categories().get(0);
        assertEquals(60, sport.plannedMinutes());
        assertEquals(0, sport.actualMinutes());
        assertEquals(-60, sport.differenceMinutes());
    }

    @Test
    void dailyComparison_noData_returnsEmptyList() {
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(timeBlockRepository.findByUserAndDateBetween(user, DAY, DAY)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndDateBetween(user, DAY, DAY)).thenReturn(List.of());

        PlanVsActualDto result = comparisonService.getDailyComparison(DAY);

        assertTrue(result.categories().isEmpty());
    }

    @Test
    void weeklyComparison_usesMondayToSunday() {
        LocalDate monday = LocalDate.of(2026, 10, 26);
        LocalDate sunday = LocalDate.of(2026, 11, 1);

        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(timeBlockRepository.findByUserAndDateBetween(user, monday, sunday)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndDateBetween(user, monday, sunday)).thenReturn(List.of());

        PlanVsActualDto result = comparisonService.getWeeklyComparison(LocalDate.of(2026, 10, 28));

        assertEquals(monday, result.startDate());
        assertEquals(sunday, result.endDate());
    }
}