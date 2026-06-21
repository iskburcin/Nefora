package com.nefora.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "practice_log", indexes = {
        @Index(name = "idx_practice_user", columnList = "user_id"),
        @Index(name = "idx_practice_user_created", columnList = "user_id, created_at"),
        @Index(name = "idx_practice_user_type", columnList = "user_id, ref_type")
})
public class PracticeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "ref_type", length = 40, nullable = false)
    private RefType refType;

    @Column(name = "ref_id")
    private Long refId;

    @Column(name = "tempo_bpm")
    private Integer tempoBpm;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds = 0;

    @Column(name = "reps_completed", nullable = false)
    private Integer repsCompleted = 0;

    @Column(name = "completed", nullable = false)
    private Boolean completed = true;

    @Column(name = "ai_clarity_percent")
    private Integer aiClarityPercent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public RefType getRefType() {
        return refType;
    }

    public void setRefType(RefType refType) {
        this.refType = refType;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public Integer getTempoBpm() {
        return tempoBpm;
    }

    public void setTempoBpm(Integer tempoBpm) {
        this.tempoBpm = tempoBpm;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getRepsCompleted() {
        return repsCompleted;
    }

    public void setRepsCompleted(Integer repsCompleted) {
        this.repsCompleted = repsCompleted;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Integer getAiClarityPercent() {
        return aiClarityPercent;
    }

    public void setAiClarityPercent(Integer aiClarityPercent) {
        this.aiClarityPercent = aiClarityPercent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
