package pl.marcelina.productivity_tracker.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.marcelina.productivity_tracker.dto.analytics.DailySummaryDto;
import pl.marcelina.productivity_tracker.dto.analytics.RecommendationDto;
import pl.marcelina.productivity_tracker.dto.analytics.WeeklySummaryDto;
import pl.marcelina.productivity_tracker.service.analytics.RecommendationService;
import pl.marcelina.productivity_tracker.service.analytics.SummaryService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final SummaryService summaryService;
    private final RecommendationService recommendationService;

    public AnalyticsController(SummaryService summaryService, RecommendationService recommendationService) {
        this.summaryService = summaryService;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/summary/daily")
    public ResponseEntity<DailySummaryDto> getDailySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(summaryService.getDailySummary(date));
    }

    @GetMapping("/summary/weekly")
    public ResponseEntity<WeeklySummaryDto> getWeeklySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(summaryService.getWeeklySummary(date));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<RecommendationDto>> getRecommendations() {
        return ResponseEntity.ok(recommendationService.getRecommendations());
    }
}