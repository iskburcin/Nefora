package com.nefora.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "breath_pattern", indexes = {
        @Index(name = "idx_pattern_owner", columnList = "owner_user_id"),
        @Index(name = "idx_pattern_code", columnList = "code", unique = true),
        @Index(name = "idx_pattern_focus_tag", columnList = "focus_tag"),
        @Index(name = "idx_pattern_difficulty", columnList = "difficulty")
})
public class BreathPattern {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id")
    private User ownerUser;

    @Column(name = "code", length = 40, unique = true)
    private String code;

    @Column(name = "inhale_seconds", nullable = false)
    private Integer inhaleSeconds;

    @Column(name = "hold_full_seconds", nullable = false)
    private Integer holdFullSeconds = 0;

    @Column(name = "exhale_seconds", nullable = false)
    private Integer exhaleSeconds;

    @Column(name = "hold_empty_seconds", nullable = false)
    private Integer holdEmptySeconds = 0;

    @Column(name = "total_cycles", nullable = false)
    private Integer totalCycles = 10;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", length = 20, nullable = false)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(name = "focus_tag", length = 20, nullable = false)
    private FocusTag focusTag = FocusTag.FOCUS;

    @Column(name = "metronome_enabled", nullable = false)
    private Boolean metronomeEnabled = true;

    @Column(name = "audio_guidance_enabled", nullable = false)
    private Boolean audioGuidanceEnabled = false;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "custom_name", length = 120)
    private String customName;

    @Column(name = "custom_subtitle", length = 200)
    private String customSubtitle;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    // Computed attributes helper (not persisted)
    @Transient
    public int getCycleDurationSeconds() {
        return inhaleSeconds + holdFullSeconds + exhaleSeconds + holdEmptySeconds;
    }

    @Transient
    public int getTotalDurationSeconds() {
        return getCycleDurationSeconds() * totalCycles;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getInhaleSeconds() {
        return inhaleSeconds;
    }

    public void setInhaleSeconds(Integer inhaleSeconds) {
        this.inhaleSeconds = inhaleSeconds;
    }

    public Integer getHoldFullSeconds() {
        return holdFullSeconds;
    }

    public void setHoldFullSeconds(Integer holdFullSeconds) {
        this.holdFullSeconds = holdFullSeconds;
    }

    public Integer getExhaleSeconds() {
        return exhaleSeconds;
    }

    public void setExhaleSeconds(Integer exhaleSeconds) {
        this.exhaleSeconds = exhaleSeconds;
    }

    public Integer getHoldEmptySeconds() {
        return holdEmptySeconds;
    }

    public void setHoldEmptySeconds(Integer holdEmptySeconds) {
        this.holdEmptySeconds = holdEmptySeconds;
    }

    public Integer getTotalCycles() {
        return totalCycles;
    }

    public void setTotalCycles(Integer totalCycles) {
        this.totalCycles = totalCycles;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public FocusTag getFocusTag() {
        return focusTag;
    }

    public void setFocusTag(FocusTag focusTag) {
        this.focusTag = focusTag;
    }

    public Boolean getMetronomeEnabled() {
        return metronomeEnabled;
    }

    public void setMetronomeEnabled(Boolean metronomeEnabled) {
        this.metronomeEnabled = metronomeEnabled;
    }

    public Boolean getAudioGuidanceEnabled() {
        return audioGuidanceEnabled;
    }

    public void setAudioGuidanceEnabled(Boolean audioGuidanceEnabled) {
        this.audioGuidanceEnabled = audioGuidanceEnabled;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public String getCustomName() {
        return customName;
    }

    public void setCustomName(String customName) {
        this.customName = customName;
    }

    public String getCustomSubtitle() {
        return customSubtitle;
    }

    public void setCustomSubtitle(String customSubtitle) {
        this.customSubtitle = customSubtitle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
