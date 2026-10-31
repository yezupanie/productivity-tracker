package pl.marcelina.productivity_tracker.dto.activitylog;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import pl.marcelina.productivity_tracker.entity.enums.Category;

import java.time.LocalDate;

public record ActivityLogRequestDto(

        @NotNull(message = "Data jest wymagana")
        LocalDate date,

        @NotNull(message = "Czas trwania jest wymagany")
        @Min(value = 1, message = "Czas trwania musi być większy od 0")
        Integer durationMinutes,

        @NotNull(message = "Kategoria jest wymagana")
        Category category,

        Long taskId
) {
}