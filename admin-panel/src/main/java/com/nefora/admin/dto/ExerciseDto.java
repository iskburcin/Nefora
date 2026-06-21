package com.nefora.admin.dto;

public class ExerciseDto {
    private Long id;
    private Long categoryId;
    private String categoryCode;
    private String code;
    private String difficulty;
    private String executionMode;
    private Integer defaultDurationSeconds;
    private Integer defaultReps;
    private String targetMuscles;
    private String iconName;
    private Integer sortOrder;
    private Boolean isActive;
    
    private String nameEn;
    private String descEn;
    private String instructionTextEn;
    
    private String nameTr;
    private String descTr;
    private String instructionTextTr;

    public ExerciseDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getExecutionMode() { return executionMode; }
    public void setExecutionMode(String executionMode) { this.executionMode = executionMode; }

    public Integer getDefaultDurationSeconds() { return defaultDurationSeconds; }
    public void setDefaultDurationSeconds(Integer defaultDurationSeconds) { this.defaultDurationSeconds = defaultDurationSeconds; }

    public Integer getDefaultReps() { return defaultReps; }
    public void setDefaultReps(Integer defaultReps) { this.defaultReps = defaultReps; }

    public String getTargetMuscles() { return targetMuscles; }
    public void setTargetMuscles(String targetMuscles) { this.targetMuscles = targetMuscles; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getDescEn() { return descEn; }
    public void setDescEn(String descEn) { this.descEn = descEn; }

    public String getInstructionTextEn() { return instructionTextEn; }
    public void setInstructionTextEn(String instructionTextEn) { this.instructionTextEn = instructionTextEn; }

    public String getNameTr() { return nameTr; }
    public void setNameTr(String nameTr) { this.nameTr = nameTr; }

    public String getDescTr() { return descTr; }
    public void setDescTr(String descTr) { this.descTr = descTr; }

    public String getInstructionTextTr() { return instructionTextTr; }
    public void setInstructionTextTr(String instructionTextTr) { this.instructionTextTr = instructionTextTr; }
}
