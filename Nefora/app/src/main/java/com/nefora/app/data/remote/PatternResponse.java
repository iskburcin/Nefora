package com.nefora.app.data.remote;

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

    public Long getId() { return id; }
    public String getCode() { return code; }
    public Integer getInhaleSeconds() { return inhaleSeconds; }
    public Integer getHoldFullSeconds() { return holdFullSeconds; }
    public Integer getExhaleSeconds() { return exhaleSeconds; }
    public Integer getHoldEmptySeconds() { return holdEmptySeconds; }
    public Integer getTotalCycles() { return totalCycles; }
    public String getDifficulty() { return difficulty; }
    public String getFocusTag() { return focusTag; }
    public Boolean getMetronomeEnabled() { return metronomeEnabled; }
    public Boolean getAudioGuidanceEnabled() { return audioGuidanceEnabled; }
    public String getName() { return name; }
    public String getSubtitle() { return subtitle; }
    public Long getOwnerUserId() { return ownerUserId; }
    public Integer getCycleDurationSeconds() { return cycleDurationSeconds; }
    public Integer getTotalDurationSeconds() { return totalDurationSeconds; }
    public Boolean getCustom() { return isCustom != null && isCustom; }
}
