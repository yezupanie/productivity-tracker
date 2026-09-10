package pl.marcelina.productivity_tracker.dto.timeblock;

import jakarta.validation.constraints.NotNull;
import pl.marcelina.productivity_tracker.entity.enums.Category;

import java.time.LocalDate;
import java.time.LocalTime;

public record TimeBlockRequestDto(
        @NotNull(message = "Data jest wymagana")
        LocalDate date,

        @NotNull(message = "Godzina rozpoczęcia jest wymagana")
        LocalTime startTime,

        @NotNull(message = "Godzina zakończenia jest wymagana")
        LocalTime endTime,

        @NotNull(message = "Kategoria jest wymagana")
        Category category,

        Long taskId
) {
}