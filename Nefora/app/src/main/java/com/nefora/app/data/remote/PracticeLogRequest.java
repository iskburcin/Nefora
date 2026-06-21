package com.nefora.app.data.remote;

public class PracticeLogRequest {
    private String refType;
    private Long refId;
    private Integer tempoBpm;
    private Integer durationSeconds;
    private Integer repsCompleted;
    private Boolean completed;
    private Integer aiClarityPercent;

    public PracticeLogRequest() {}

    public PracticeLogRequest(String refType, Long refId, Integer tempoBpm, Integer durationSeconds, Integer repsCompleted, Boolean completed, Integer aiClarityPercent) {
        this.refType = refType;
        this.refId = refId;
        this.tempoBpm = tempoBpm;
        this.durationSeconds = durationSeconds;
        this.repsCompleted = repsCompleted;
        this.completed = completed;
        this.aiClarityPercent = aiClarityPercent;
    }

    public String getRefType() {
        return refType;
    }

    public void setRefType(String refType) {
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
