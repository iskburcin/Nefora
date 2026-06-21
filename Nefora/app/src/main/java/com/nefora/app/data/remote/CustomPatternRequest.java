package com.nefora.app.data.remote;

public class CustomPatternRequest {
    private String customName;
    private String customSubtitle;
    private Integer inhaleSeconds;
    private Integer holdFullSeconds;
    private Integer exhaleSeconds;
    private Integer holdEmptySeconds;
    private Integer totalCycles;
    private String difficulty;
    private String focusTag;
    private Boolean metronomeEnabled;
    private Boolean audioGuidanceEnabled;

    public CustomPatternRequest() {}

    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }

    public String getCustomSubtitle() { return customSubtitle; }
    public void setCustomSubtitle(String customSubtitle) { this.customSubtitle = customSubtitle; }

    public Integer getInhaleSeconds() { return inhaleSeconds; }
    public void setInhaleSeconds(Integer inhaleSeconds) { this.inhaleSeconds = inhaleSeconds; }

    public Integer getHoldFullSeconds() { return holdFullSeconds; }
    public void setHoldFullSeconds(Integer holdFullSeconds) { this.holdFullSeconds = holdFullSeconds; }

    public Integer getExhaleSeconds() { return exhaleSeconds; }
    public void setExhaleSeconds(Integer exhaleSeconds) { this.exhaleSeconds = exhaleSeconds; }

    public Integer getHoldEmptySeconds() { return holdEmptySeconds; }
    public void setHoldEmptySeconds(Integer holdEmptySeconds) { this.holdEmptySeconds = holdEmptySeconds; }

    public Integer getTotalCycles() { return totalCycles; }
    public void setTotalCycles(Integer totalCycles) { this.totalCycles = totalCycles; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getFocusTag() { return focusTag; }
    public void setFocusTag(String focusTag) { this.focusTag = focusTag; }

    public Boolean getMetronomeEnabled() { return metronomeEnabled; }
    public void setMetronomeEnabled(Boolean metronomeEnabled) { this.metronomeEnabled = metronomeEnabled; }

    public Boolean getAudioGuidanceEnabled() { return audioGuidanceEnabled; }
    public void setAudioGuidanceEnabled(Boolean audioGuidanceEnabled) { this.audioGuidanceEnabled = audioGuidanceEnabled; }
}
