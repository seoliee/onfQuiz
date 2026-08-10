package com.onquiz.backend.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "quiz_session_question")
public class QuizSessionQuestion {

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

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected QuizSessionQuestion() {
    }

    public QuizSessionQuestion(QuizSession session, QuizQuestion question, int questionOrder) {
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

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }
}
