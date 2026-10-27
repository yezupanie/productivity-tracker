package pl.marcelina.productivity_tracker.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.marcelina.productivity_tracker.entity.enums.Category;
import pl.marcelina.productivity_tracker.entity.enums.Priority;

import java.time.LocalDate;

public record TaskRequestDto(
        @NotBlank(message = "Tytuł jest wymagany")
        @Size(min = 3, max = 100, message = "Tytuł musi mieć od 3 do 100 znaków")
        String title,

        @Size(max = 500, message = "Opis może mieć maksymalnie 500 znaków")
        String description,

        Long goalId,
        Category category,
        Priority priority,
        LocalDate deadline
) {
}