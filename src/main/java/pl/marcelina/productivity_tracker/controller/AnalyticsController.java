package pl.marcelina.productivity_tracker.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.marcelina.productivity_tracker.dto.analytics.DailySummaryDto;
import pl.marcelina.productivity_tracker.dto.analytics.WeeklySummaryDto;
import pl.marcelina.productivity_tracker.service.analytics.SummaryService;

import java.time.LocalDate;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final SummaryService summaryService;

    public AnalyticsController(SummaryService summaryService) {
        this.summaryService = summaryService;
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
}