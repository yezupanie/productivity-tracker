package pl.marcelina.productivity_tracker.dto.task;

public record TaskResponseDto(
        Long id,
        String title,
        String description,
        Long goalId
) {
}