package pl.marcelina.productivity_tracker.dto.goal;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.marcelina.productivity_tracker.entity.enums.GoalType;

import java.time.LocalDate;

public record GoalRequestDto(
        @NotBlank(message = "Tytuł jest wymagany")
        @Size(min = 3, max = 100, message = "Tytuł musi mieć od 3 do 100 znaków")
        String title,

        @Size(max = 500, message = "Opis może mieć maksymalnie 500 znaków")
        String description,

        @NotNull(message = "Typ celu jest wymagany")
        GoalType type,

        @Size(max = 200, message = "Opis metryki może mieć maksymalnie 200 znaków")
        String targetMetric,

        @FutureOrPresent(message = "Deadline nie może być datą z przeszłości")
        LocalDate deadline
) {
}