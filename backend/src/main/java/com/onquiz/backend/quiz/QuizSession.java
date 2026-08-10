package com.onquiz.backend.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "quiz_session")
public class QuizSession {

    @Id
    private UUID id;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "correct_count", nullable = false)
    private int correctCount;

    @Column(name = "close_count", nullable = false)
    private int closeCount;

    @Column(name = "wrong_count", nullable = false)
    private int wrongCount;

    protected QuizSession() {
    }

    public QuizSession(UUID id, int totalQuestions) {
        this.id = id;
        this.totalQuestions = totalQuestions;
    }

    public UUID getId() {
        return id;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getCloseCount() {
        return closeCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }

    public void setCloseCount(int closeCount) {
        this.closeCount = closeCount;
    }

    public void setWrongCount(int wrongCount) {
        this.wrongCount = wrongCount;
    }

    public void setFinishedAt(OffsetDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    @PrePersist
    void onCreate() {
        if (startedAt == null) {
            startedAt = OffsetDateTime.now();
        }
    }
}
