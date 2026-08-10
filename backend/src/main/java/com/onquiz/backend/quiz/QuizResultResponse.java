package com.onquiz.backend.quiz;

import java.util.List;
import java.util.UUID;

public record QuizResultResponse(
        UUID sessionId,
        int totalQuestions,
        int correctCount,
        int closeCount,
        int wrongCount,
        List<QuizAttemptResultDto> attempts
) {
}
