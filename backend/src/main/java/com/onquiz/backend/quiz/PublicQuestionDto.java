package com.onquiz.backend.quiz;

public record PublicQuestionDto(
        long id,
        String prompt,
        String imageUrl,
        long timestamp,
        String contentTitle,
        String youtubeUrl,
        String memberName,
        String sourceType
) {
}
