package com.nefora.backend.dto.response;

public class UserExerciseSettingResponse {
    private String refType;
    private Long refId;
    private String mode;
    private Integer durationSeconds;
    private Integer restSeconds;
    private Integer tempoBpm;

    public UserExerciseSettingResponse() {}

    public UserExerciseSettingResponse(String refType, Long refId, String mode, Integer durationSeconds, Integer restSeconds, Integer tempoBpm) {
        this.refType = refType;
        this.refId = refId;
        this.mode = mode;
        this.durationSeconds = durationSeconds;
        this.restSeconds = restSeconds;
        this.tempoBpm = tempoBpm;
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
