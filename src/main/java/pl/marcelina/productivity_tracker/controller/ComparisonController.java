package pl.marcelina.productivity_tracker.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.marcelina.productivity_tracker.dto.analytics.PlanVsActualDto;
import pl.marcelina.productivity_tracker.service.analytics.ComparisonService;

import java.time.LocalDate;

@RestController
@RequestMapping("/analytics/comparison")
public class ComparisonController {

    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @GetMapping("/daily")
    public PlanVsActualDto getDaily(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return comparisonService.getDailyComparison(date);
    }

    @GetMapping("/weekly")
    public PlanVsActualDto getWeekly(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return comparisonService.getWeeklyComparison(date);
    }
}