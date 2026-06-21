package com.nefora.backend.dto.response;

public class TrainingPlanItemResponse {
    private Long id;
    private String refType;
    private Long refId;
    private Integer orderIndex;
    private Integer overrideDurationSeconds;
    private Integer overrideReps;
    private Integer restAfterSeconds;
    private Boolean metronomeEnabled;
    private String name;
    private String description;
    private String iconName;
    private String categoryCode;

    public TrainingPlanItemResponse() {}

    public TrainingPlanItemResponse(Long id, String refType, Long refId, Integer orderIndex,
                                    Integer overrideDurationSeconds, Integer overrideReps,
                                    Integer restAfterSeconds, Boolean metronomeEnabled,
                                    String name, String description, String iconName, String categoryCode) {
        this.id = id;
        this.refType = refType;
        this.refId = refId;
        this.orderIndex = orderIndex;
        this.overrideDurationSeconds = overrideDurationSeconds;
        this.overrideReps = overrideReps;
        this.restAfterSeconds = restAfterSeconds;
        this.metronomeEnabled = metronomeEnabled;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.categoryCode = categoryCode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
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

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }
}
