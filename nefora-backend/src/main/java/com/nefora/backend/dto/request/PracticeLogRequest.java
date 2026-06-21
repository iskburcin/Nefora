package com.nefora.backend.dto.request;

import com.nefora.backend.entity.RefType;
import jakarta.validation.constraints.NotNull;

public class PracticeLogRequest {

    @NotNull(message = "Ref type is required")
    private RefType refType;

    private Long refId;

    private Integer tempoBpm;

    @NotNull(message = "Duration in seconds is required")
    private Integer durationSeconds;

    @NotNull(message = "Reps completed is required")
    private Integer repsCompleted;

    private Boolean completed = true;

    private Integer aiClarityPercent;

    // Getters and Setters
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
}
