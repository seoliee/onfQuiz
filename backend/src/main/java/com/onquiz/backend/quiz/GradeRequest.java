package com.onquiz.backend.quiz;

import jakarta.validation.constraints.NotBlank;

public record GradeRequest(
        @NotBlank(message = "answer is required")
        String answer,
        @NotBlank(message = "expectedAnswer is required")
        String expectedAnswer
) {
}
