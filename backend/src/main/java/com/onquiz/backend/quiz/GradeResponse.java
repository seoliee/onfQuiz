package com.onquiz.backend.quiz;

public record GradeResponse(
        String normalizedAnswer,
        String normalizedExpected,
        int similarity,
        Judgement judgement,
        int score,
        String correctAnswer
) {
}
