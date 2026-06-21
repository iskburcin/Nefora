package com.nefora.backend.dto.response;

public class AdminPatternDto {
    private Long id;
    private String code;
    private Integer inhaleSeconds;
    private Integer holdFullSeconds;
    private Integer exhaleSeconds;
    private Integer holdEmptySeconds;
    private Integer totalCycles;
    private String difficulty;
    private String focusTag;
    private Integer sortOrder;
    private Boolean isActive;
    private String nameEn;
    private String subtitleEn;
    private String nameTr;
    private String subtitleTr;

    public AdminPatternDto() {}

    public AdminPatternDto(Long id, String code, Integer inhaleSeconds, Integer holdFullSeconds,
                           Integer exhaleSeconds, Integer holdEmptySeconds, Integer totalCycles,
                           String difficulty, String focusTag, Integer sortOrder, Boolean isActive,
                           String nameEn, String subtitleEn, String nameTr, String subtitleTr) {
        this.id = id;
        this.code = code;
        this.inhaleSeconds = inhaleSeconds;
        this.holdFullSeconds = holdFullSeconds;
        this.exhaleSeconds = exhaleSeconds;
        this.holdEmptySeconds = holdEmptySeconds;
        this.totalCycles = totalCycles;
        this.difficulty = difficulty;
        this.focusTag = focusTag;
        this.sortOrder = sortOrder;
        this.isActive = isActive;
        this.nameEn = nameEn;
        this.subtitleEn = subtitleEn;
        this.nameTr = nameTr;
        this.subtitleTr = subtitleTr;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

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

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getSubtitleEn() { return subtitleEn; }
    public void setSubtitleEn(String subtitleEn) { this.subtitleEn = subtitleEn; }

    public String getNameTr() { return nameTr; }
    public void setNameTr(String nameTr) { this.nameTr = nameTr; }

    public String getSubtitleTr() { return subtitleTr; }
    public void setSubtitleTr(String subtitleTr) { this.subtitleTr = subtitleTr; }
}
