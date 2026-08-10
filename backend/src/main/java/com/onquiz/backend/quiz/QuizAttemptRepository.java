package com.onquiz.backend.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findBySession_IdOrderByQuestionOrder(UUID sessionId);

    Optional<QuizAttempt> findBySession_IdAndQuestionOrder(UUID sessionId, int questionOrder);
}
