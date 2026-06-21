package com.nefora.app.data.remote;

import java.util.List;

public class TrainingPlanResponse implements java.io.Serializable {
    private Long id;
    private String name;
    private String description;
    private Integer estimatedDurationSeconds;
    private String difficulty;
    private List<TrainingPlanItemResponse> items;

    public TrainingPlanResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getEstimatedDurationSeconds() {
        return estimatedDurationSeconds;
    }

    public void setEstimatedDurationSeconds(Integer estimatedDurationSeconds) {
        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public List<TrainingPlanItemResponse> getItems() {
        return items;
    }

    public void setItems(List<TrainingPlanItemResponse> items) {
        this.items = items;
    }
}
