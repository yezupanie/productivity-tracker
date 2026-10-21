package pl.marcelina.productivity_tracker.service.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.marcelina.productivity_tracker.dto.analytics.CategoryDurationDto;
import pl.marcelina.productivity_tracker.dto.analytics.DailySummaryDto;
import pl.marcelina.productivity_tracker.dto.analytics.WeeklySummaryDto;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummaryServiceTest {

    @Mock
    private TimeBlockRepository timeBlockRepository;

    @Mock
    private ActivityLogRepository activityLogRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private SummaryService summaryService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");

        when(currentUserProvider.getCurrentUser()).thenReturn(testUser);
    }

    private TimeBlock buildTimeBlock(LocalDate date, LocalTime start, LocalTime end, Category category) {
        TimeBlock timeBlock = new TimeBlock();
        timeBlock.setDate(date);
        timeBlock.setStartTime(start);
        timeBlock.setEndTime(end);
        timeBlock.setCategory(category);
        return timeBlock;
    }

    private ActivityLog buildActivityLog(LocalDate date, int durationMinutes, Category category) {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setDate(date);
        activityLog.setDurationMinutes(durationMinutes);
        activityLog.setCategory(category);
        return activityLog;
    }

    @Test
    void getDailySummary_shouldReturnEmptyList_whenNoEntriesExist() {
        LocalDate date = LocalDate.of(2026, 10, 20);

        when(timeBlockRepository.findByUserAndDate(testUser, date)).thenReturn(List.of());
        when(activityLogRepository.findByUserAndDate(testUser, date)).thenReturn(List.of());

        DailySummaryDto result = summaryService.getDailySummary(date);

        assertThat(result.date()).isEqualTo(date);
        assertThat(result.timeByCategory()).isEmpty();
    }

    @Test
    void getDailySummary_shouldSumTimeBlockAndActivityLog_whenSameCategory() {
        LocalDate date = LocalDate.of(2026, 10, 20);

        TimeBlock timeBlock = buildTimeBlock(date, LocalTime.of(9, 0), LocalTime.of(10, 30), Category.NAUKA);
        ActivityLog activityLog = buildActivityLog(date, 45, Category.NAUKA);

        when(timeBlockRepository.findByUserAndDate(testUser, date)).thenReturn(List.of(timeBlock));
        when(activityLogRepository.findByUserAndDate(testUser, date)).thenReturn(List.of(activityLog));

        DailySummaryDto result = summaryService.getDailySummary(date);

        assertThat(result.timeByCategory()).hasSize(1);
        CategoryDurationDto entry = result.timeByCategory().get(0);
        assertThat(entry.category()).isEqualTo(Category.NAUKA);
        assertThat(entry.totalMinutes()).isEqualTo(135);
    }

    @Test
    void getDailySummary_shouldReturnSeparateEntries_whenDifferentCategories() {
        LocalDate date = LocalDate.of(2026, 10, 20);

        TimeBlock naukaBlock = buildTimeBlock(date, LocalTime.of(9, 0), LocalTime.of(10, 0), Category.NAUKA);
        TimeBlock sportBlock = buildTimeBlock(date, LocalTime.of(18, 0), LocalTime.of(19, 0), Category.SPORT);

        when(timeBlockRepository.findByUserAndDate(testUser, date))
                .thenReturn(List.of(naukaBlock, sportBlock));
        when(activityLogRepository.findByUserAndDate(testUser, date)).thenReturn(List.of());

        DailySummaryDto result = summaryService.getDailySummary(date);

        assertThat(result.timeByCategory()).hasSize(2);
        assertThat(result.timeByCategory())
                .extracting(CategoryDurationDto::category)
                .containsExactlyInAnyOrder(Category.NAUKA, Category.SPORT);
    }

    @Test
    void getWeeklySummary_shouldUseMondayToSundayRange_regardlessOfGivenDayOfWeek() {
        LocalDate wednesday = LocalDate.of(2026, 10, 21);
        LocalDate expectedMonday = LocalDate.of(2026, 10, 19);
        LocalDate expectedSunday = LocalDate.of(2026, 10, 25);

        when(timeBlockRepository.findByUserAndDateBetween(testUser, expectedMonday, expectedSunday))
                .thenReturn(List.of());
        when(activityLogRepository.findByUserAndDateBetween(testUser, expectedMonday, expectedSunday))
                .thenReturn(List.of());

        WeeklySummaryDto result = summaryService.getWeeklySummary(wednesday);

        assertThat(result.weekStart()).isEqualTo(expectedMonday);
        assertThat(result.weekEnd()).isEqualTo(expectedSunday);
        assertThat(result.timeByCategory()).isEmpty();
    }

    @Test
    void getWeeklySummary_shouldAggregateEntriesAcrossMultipleDaysInWeek() {
        LocalDate monday = LocalDate.of(2026, 10, 19);
        LocalDate sunday = LocalDate.of(2026, 10, 25);
        LocalDate wednesday = LocalDate.of(2026, 10, 21);
        LocalDate friday = LocalDate.of(2026, 10, 23);

        TimeBlock mondayBlock = buildTimeBlock(wednesday, LocalTime.of(9, 0), LocalTime.of(9, 30), Category.PRACA_TWORCZA);
        ActivityLog fridayLog = buildActivityLog(friday, 30, Category.PRACA_TWORCZA);

        when(timeBlockRepository.findByUserAndDateBetween(testUser, monday, sunday))
                .thenReturn(List.of(mondayBlock));
        when(activityLogRepository.findByUserAndDateBetween(testUser, monday, sunday))
                .thenReturn(List.of(fridayLog));

        WeeklySummaryDto result = summaryService.getWeeklySummary(wednesday);

        assertThat(result.timeByCategory()).hasSize(1);
        assertThat(result.timeByCategory().get(0).totalMinutes()).isEqualTo(60);
    }
}