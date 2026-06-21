package com.nefora.app.data.remote;

public class AddPlanItemRequest {
    private String refType;
    private Long refId;
    private Integer overrideDurationSeconds;
    private Integer overrideReps;
    private Integer restAfterSeconds;
    private Boolean metronomeEnabled;

    public AddPlanItemRequest() {}

    public AddPlanItemRequest(String refType, Long refId, Integer overrideDurationSeconds, Integer overrideReps, Integer restAfterSeconds, Boolean metronomeEnabled) {
        this.refType = refType;
        this.refId = refId;
        this.overrideDurationSeconds = overrideDurationSeconds;
        this.overrideReps = overrideReps;
        this.restAfterSeconds = restAfterSeconds;
        this.metronomeEnabled = metronomeEnabled;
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

    public Integer getOverrideDurationSeconds() {
        return overrideDurationSeconds;
    }

    public void setOverrideDurationSeconds(Integer overrideDurationSeconds) {
        this.overrideDurationSeconds = overrideDurationSeconds;
    }

    public Integer getOverrideReps() {
        return overrideReps;
    }

    public void setOverrideReps(Integer overrideReps) {
        this.overrideReps = overrideReps;
    }

    public Integer getRestAfterSeconds() {
        return restAfterSeconds;
    }

    public void setRestAfterSeconds(Integer restAfterSeconds) {
        this.restAfterSeconds = restAfterSeconds;
    }

    public Boolean getMetronomeEnabled() {
        return metronomeEnabled;
    }

    public void setMetronomeEnabled(Boolean metronomeEnabled) {
        this.metronomeEnabled = metronomeEnabled;
    }
}
