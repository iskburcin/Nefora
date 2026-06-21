package com.nefora.backend.dto.response;

public class PatternResponse {

    private Long id;
    private String code;
    private Integer inhaleSeconds;
    private Integer holdFullSeconds;
    private Integer exhaleSeconds;
    private Integer holdEmptySeconds;
    private Integer totalCycles;
    private String difficulty;
    private String focusTag;
    private Boolean metronomeEnabled;
    private Boolean audioGuidanceEnabled;
    private String name;
    private String subtitle;
    private Long ownerUserId;
    private Integer cycleDurationSeconds;
    private Integer totalDurationSeconds;
    private Boolean isCustom;

    public PatternResponse() {}

    public PatternResponse(Long id, String code, Integer inhaleSeconds, Integer holdFullSeconds, Integer exhaleSeconds,
                           Integer holdEmptySeconds, Integer totalCycles, String difficulty, String focusTag,
                           Boolean metronomeEnabled, Boolean audioGuidanceEnabled, String name, String subtitle,
                           Long ownerUserId, Integer cycleDurationSeconds, Integer totalDurationSeconds, Boolean isCustom) {
        this.id = id;
        this.code = code;
        this.inhaleSeconds = inhaleSeconds;
        this.holdFullSeconds = holdFullSeconds;
        this.exhaleSeconds = exhaleSeconds;
        this.holdEmptySeconds = holdEmptySeconds;
        this.totalCycles = totalCycles;
        this.difficulty = difficulty;
        this.focusTag = focusTag;
        this.metronomeEnabled = metronomeEnabled;
        this.audioGuidanceEnabled = audioGuidanceEnabled;
        this.name = name;
        this.subtitle = subtitle;
        this.ownerUserId = ownerUserId;
        this.cycleDurationSeconds = cycleDurationSeconds;
        this.totalDurationSeconds = totalDurationSeconds;
        this.isCustom = isCustom;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getFocusTag() {
        return focusTag;
    }

    public void setFocusTag(String focusTag) {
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public Integer getCycleDurationSeconds() {
        return cycleDurationSeconds;
    }

    public void setCycleDurationSeconds(Integer cycleDurationSeconds) {
        this.cycleDurationSeconds = cycleDurationSeconds;
    }

    public Integer getTotalDurationSeconds() {
        return totalDurationSeconds;
    }

    public void setTotalDurationSeconds(Integer totalDurationSeconds) {
        this.totalDurationSeconds = totalDurationSeconds;
    }

    public Boolean getCustom() {
        return isCustom;
    }

    public void setCustom(Boolean custom) {
        isCustom = custom;
    }
}
