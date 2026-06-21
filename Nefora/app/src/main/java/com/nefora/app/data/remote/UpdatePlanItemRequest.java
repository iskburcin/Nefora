package com.nefora.app.data.remote;

public class UpdatePlanItemRequest {
    private Integer overrideDurationSeconds;
    private Integer overrideReps;
    private Integer restAfterSeconds;
    private Boolean metronomeEnabled;
    private Integer orderIndex;

    public UpdatePlanItemRequest() {}

    public UpdatePlanItemRequest(Integer overrideDurationSeconds, Integer overrideReps, Integer restAfterSeconds, Boolean metronomeEnabled, Integer orderIndex) {
        this.overrideDurationSeconds = overrideDurationSeconds;
        this.overrideReps = overrideReps;
        this.restAfterSeconds = restAfterSeconds;
        this.metronomeEnabled = metronomeEnabled;
        this.orderIndex = orderIndex;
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

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }
}
