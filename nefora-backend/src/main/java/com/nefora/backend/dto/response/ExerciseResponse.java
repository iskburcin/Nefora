package com.nefora.backend.dto.response;

public class ExerciseResponse {

    private Long id;
    private Long categoryId;
    private String categoryCode;
    private String code;
    private String difficulty;
    private String executionMode;
    private String targetMuscles;
    private String iconName;
    private String name;
    private String description;
    private String instructionText;

    // Active configurations (may be overridden by user_exercise_setting)
    private Integer durationSeconds;
    private Integer reps;
    private Integer restSeconds;
    private Integer tempoBpm;
    private Boolean isOverridden;
    private Boolean isBookmarked = false;

    public ExerciseResponse() {}

    public ExerciseResponse(Long id, Long categoryId, String categoryCode, String code, String difficulty,
                            String executionMode, String targetMuscles, String iconName, String name,
                            String description, String instructionText, Integer durationSeconds, Integer reps,
                            Integer restSeconds, Integer tempoBpm, Boolean isOverridden, Boolean isBookmarked) {
        this.id = id;
        this.categoryId = categoryId;
        this.categoryCode = categoryCode;
        this.code = code;
        this.difficulty = difficulty;
        this.executionMode = executionMode;
        this.targetMuscles = targetMuscles;
        this.iconName = iconName;
        this.name = name;
        this.description = description;
        this.instructionText = instructionText;
        this.durationSeconds = durationSeconds;
        this.reps = reps;
        this.restSeconds = restSeconds;
        this.tempoBpm = tempoBpm;
        this.isOverridden = isOverridden;
        this.isBookmarked = isBookmarked;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getExecutionMode() {
        return executionMode;
    }

    public void setExecutionMode(String executionMode) {
        this.executionMode = executionMode;
    }

    public String getTargetMuscles() {
        return targetMuscles;
    }

    public void setTargetMuscles(String targetMuscles) {
        this.targetMuscles = targetMuscles;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getInstructionText() {
        return instructionText;
    }

    public void setInstructionText(String instructionText) {
        this.instructionText = instructionText;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getReps() {
        return reps;
    }

    public void setReps(Integer reps) {
        this.reps = reps;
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

    public Boolean getOverridden() {
        return isOverridden;
    }

    public void setOverridden(Boolean overridden) {
        isOverridden = overridden;
    }

    public Boolean getBookmarked() {
        return isBookmarked;
    }

    public void setBookmarked(Boolean bookmarked) {
        isBookmarked = bookmarked;
    }
}
