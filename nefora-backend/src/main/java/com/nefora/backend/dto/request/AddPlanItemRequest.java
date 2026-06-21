package com.nefora.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AddPlanItemRequest {

    @NotBlank(message = "Ref type is required")
    private String refType; // EXERCISE or BREATH_PATTERN

    @NotNull(message = "Ref ID is required")
    private Long refId;

    private Integer overrideDurationSeconds;
    private Integer overrideReps;
    private Integer restAfterSeconds;
    private Boolean metronomeEnabled;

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
