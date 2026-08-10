package com.onquiz.backend.quiz;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SessionGradeRequest(
        @NotNull(message = "sessionId is required")
        UUID sessionId,
        @NotNull(message = "questionId is required")
        Long questionId,
        @Min(value = 1, message = "questionOrder must be at least 1")
        int questionOrder,
        @NotBlank(message = "givenAnswer is required")
        String givenAnswer
) {
}
