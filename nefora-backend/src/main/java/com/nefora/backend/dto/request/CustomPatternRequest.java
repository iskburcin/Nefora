package com.nefora.backend.dto.request;

import com.nefora.backend.entity.Difficulty;
import com.nefora.backend.entity.FocusTag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CustomPatternRequest {

    @NotBlank(message = "Custom name is required")
    private String customName;

    private String customSubtitle;

    @NotNull(message = "Inhale duration is required")
    @Min(value = 1, message = "Inhale must be at least 1 second")
    @Max(value = 120, message = "Inhale cannot exceed 120 seconds")
    private Integer inhaleSeconds;

    @NotNull(message = "Hold full duration is required")
    @Min(value = 0, message = "Hold full must be at least 0 seconds")
    @Max(value = 120, message = "Hold full cannot exceed 120 seconds")
    private Integer holdFullSeconds = 0;

    @NotNull(message = "Exhale duration is required")
    @Min(value = 1, message = "Exhale must be at least 1 second")
    @Max(value = 120, message = "Exhale cannot exceed 120 seconds")
    private Integer exhaleSeconds;

    @NotNull(message = "Hold empty duration is required")
    @Min(value = 0, message = "Hold empty must be at least 0 seconds")
    @Max(value = 120, message = "Hold empty cannot exceed 120 seconds")
    private Integer holdEmptySeconds = 0;

    @NotNull(message = "Total cycles is required")
    @Min(value = 1, message = "Total cycles must be at least 1")
    @Max(value = 100, message = "Total cycles cannot exceed 100")
    private Integer totalCycles = 10;

    @NotNull(message = "Difficulty is required")
    private Difficulty difficulty = Difficulty.BEGINNER;

    @NotNull(message = "Focus tag is required")
    private FocusTag focusTag = FocusTag.FOCUS;

    private Boolean metronomeEnabled = true;

    private Boolean audioGuidanceEnabled = false;

    // Getters and Setters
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
}
