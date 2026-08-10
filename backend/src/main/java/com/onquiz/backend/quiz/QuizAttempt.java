package com.onquiz.backend.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "quiz_attempt")
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private QuizSession session;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private QuizQuestion question;

    @Column(name = "question_order", nullable = false)
    private int questionOrder;

    @Column(name = "given_answer", columnDefinition = "text")
    private String givenAnswer;

    @Column(name = "normalized_answer", columnDefinition = "text")
    private String normalizedAnswer;

    @Column(nullable = false)
    private int similarity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Judgement judgement;

    @Column(nullable = false)
    private int score;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected QuizAttempt() {
    }

    public QuizAttempt(QuizSession session, QuizQuestion question, int questionOrder) {
        this.session = session;
        this.question = question;
        this.questionOrder = questionOrder;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public int getQuestionOrder() {
        return questionOrder;
    }

    public String getGivenAnswer() {
        return givenAnswer;
    }

    public int getSimilarity() {
        return similarity;
    }

    public Judgement getJudgement() {
        return judgement;
    }

    public int getScore() {
        return score;
    }

    public void applyResult(String givenAnswer, GradeResponse result) {
        this.givenAnswer = givenAnswer;
        this.normalizedAnswer = result.normalizedAnswer();
        this.similarity = result.similarity();
        this.judgement = result.judgement();
        this.score = result.score();
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
