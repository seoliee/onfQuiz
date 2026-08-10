package com.onquiz.backend.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuizSessionQuestionRepository extends JpaRepository<QuizSessionQuestion, Long> {
    List<QuizSessionQuestion> findBySession_IdOrderByQuestionOrder(UUID sessionId);

    Optional<QuizSessionQuestion> findBySession_IdAndQuestion_IdAndQuestionOrder(
            UUID sessionId,
            Long questionId,
            int questionOrder
    );
}
