package pl.marcelina.productivity_tracker.dto.task;

public record TaskRequestDto(
        String title,
        String description
) {
}