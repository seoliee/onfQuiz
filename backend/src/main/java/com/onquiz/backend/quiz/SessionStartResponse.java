package com.onquiz.backend.quiz;

import java.util.List;
import java.util.UUID;

public record SessionStartResponse(
        UUID sessionId,
        List<PublicQuestionDto> questions
) {
}
