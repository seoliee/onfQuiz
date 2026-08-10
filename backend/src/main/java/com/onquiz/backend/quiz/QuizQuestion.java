package com.onquiz.backend.quiz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "quiz_question")
public class QuizQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content_title", nullable = false)
    private String contentTitle;

    @Column(nullable = false, length = 500)
    private String prompt;

    @Column(nullable = false, columnDefinition = "text")
    private String answer;

    @Column(name = "image_url", nullable = false, columnDefinition = "text")
    private String imageUrl;

    @Column(name = "clip_url", columnDefinition = "text")
    private String clipUrl;

    @Column(name = "youtube_url", nullable = false, columnDefinition = "text")
    private String youtubeUrl;

    @Column(name = "timestamp_seconds", nullable = false)
    private int timestampSeconds;

    @Column(name = "member_name")
    private String memberName;

    @Column(name = "source_type")
    private String sourceType;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected QuizQuestion() {
    }

    public Long getId() {
        return id;
    }

    public String getContentTitle() {
        return contentTitle;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getAnswer() {
        return answer;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getClipUrl() {
        return clipUrl;
    }

    public String getYoutubeUrl() {
        return youtubeUrl;
    }

    public int getTimestampSeconds() {
        return timestampSeconds;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getSourceType() {
        return sourceType;
    }

    public boolean isActive() {
        return active;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
