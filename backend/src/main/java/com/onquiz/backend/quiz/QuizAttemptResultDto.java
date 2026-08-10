package com.onquiz.backend.quiz;

public record QuizAttemptResultDto(
        long questionId,
        int questionOrder,
        String contentTitle,
        String prompt,
        String givenAnswer,
        String correctAnswer,
        int similarity,
        Judgement judgement,
        int score,
        String imageUrl,
        String clipUrl,
        String youtubeUrl,
        long timestamp
) {
}
