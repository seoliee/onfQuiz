package com.onquiz.backend.quiz;

public record QuestionDto(
        long id,
        String prompt,
        String answer,
        String imageUrl,
        String clipUrl,
        long timestamp,
        String contentTitle,
        String youtubeUrl,
        String memberName,
        String sourceType
) {
}
