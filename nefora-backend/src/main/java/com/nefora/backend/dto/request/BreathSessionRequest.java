package com.nefora.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class BreathSessionRequest {

    private Long patternId;

    @NotNull(message = "Started at timestamp is required")
    private LocalDateTime startedAt;

    private LocalDateTime endedAt;

    @NotNull(message = "Completed flag is required")
    private Boolean completed;

    @NotNull(message = "Cycles completed is required")
    private Integer cyclesCompleted;

    @NotNull(message = "Total cycles is required")
    private Integer totalCycles;

    @NotNull(message = "Duration in seconds is required")
    private Integer durationSeconds;

    private Integer accuracyPercent;

    // Getters and Setters
    public Long getPatternId() {
        return patternId;
    }

    public void setPatternId(Long patternId) {
        this.patternId = patternId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Integer getCyclesCompleted() {
        return cyclesCompleted;
    }

    public void setCyclesCompleted(Integer cyclesCompleted) {
        this.cyclesCompleted = cyclesCompleted;
    }

    public Integer getTotalCycles() {
        return totalCycles;
    }

    public void setTotalCycles(Integer totalCycles) {
        this.totalCycles = totalCycles;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getAccuracyPercent() {
        return accuracyPercent;
    }

    public void setAccuracyPercent(Integer accuracyPercent) {
        this.accuracyPercent = accuracyPercent;
    }
}
