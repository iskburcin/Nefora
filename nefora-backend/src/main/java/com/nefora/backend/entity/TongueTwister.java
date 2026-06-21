package com.nefora.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "tongue_twister", indexes = {
        @Index(name = "idx_twister_owner", columnList = "owner_user_id"),
        @Index(name = "idx_twister_lang", columnList = "language"),
        @Index(name = "idx_twister_difficulty", columnList = "difficulty"),
        @Index(name = "idx_twister_active", columnList = "is_active")
})
public class TongueTwister {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id")
    private User ownerUser;

    @Column(name = "text", length = 500, nullable = false)
    private String text;

    @Column(name = "language", length = 5, nullable = false)
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", length = 20, nullable = false)
    private Difficulty difficulty;

    @Column(name = "target_letters", length = 100)
    private String targetLetters;

    @Column(name = "word_count", nullable = false)
    private Integer wordCount = 0;

    @Column(name = "estimated_duration_seconds", nullable = false)
    private Integer estimatedDurationSeconds = 30;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    // Helper to calculate word count and duration before persisting/updating
    @PrePersist
    @PreUpdate
    public void calculateMetadata() {
        if (text != null) {
            String cleanText = text.trim();
            if (cleanText.isEmpty()) {
                wordCount = 0;
            } else {
                wordCount = cleanText.split("\\s+").length;
            }
            // Roughly 2 words per second, minimum 10 seconds, default calculation
            estimatedDurationSeconds = Math.max(10, (int) Math.ceil(wordCount * 0.5));
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwnerUser() {
        return ownerUser;
    }

    public void setOwnerUser(User ownerUser) {
        this.ownerUser = ownerUser;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getTargetLetters() {
        return targetLetters;
    }

    public void setTargetLetters(String targetLetters) {
        this.targetLetters = targetLetters;
    }

    public Integer getWordCount() {
        return wordCount;
    }

    public void setWordCount(Integer wordCount) {
        this.wordCount = wordCount;
    }

    public Integer getEstimatedDurationSeconds() {
        return estimatedDurationSeconds;
    }

    public void setEstimatedDurationSeconds(Integer estimatedDurationSeconds) {
        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
