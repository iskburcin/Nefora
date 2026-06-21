package com.nefora.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserExerciseSettingRequest {

    @NotBlank(message = "Ref type is required")
    private String refType;

    @NotNull(message = "Ref ID is required")
    private Long refId;

    @NotBlank(message = "Mode is required")
    private String mode;

    @NotNull(message = "Duration is required")
    private Integer durationSeconds;

    @NotNull(message = "Rest is required")
    private Integer restSeconds;

    @NotNull(message = "Tempo is required")
    private Integer tempoBpm;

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

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getRestSeconds() {
        return restSeconds;
    }

    public void setRestSeconds(Integer restSeconds) {
        this.restSeconds = restSeconds;
    }

    public Integer getTempoBpm() {
        return tempoBpm;
    }

    public void setTempoBpm(Integer tempoBpm) {
        this.tempoBpm = tempoBpm;
    }
}
