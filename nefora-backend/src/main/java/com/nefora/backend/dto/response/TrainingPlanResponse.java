package com.nefora.backend.dto.response;

import java.util.List;

public class TrainingPlanResponse {
    private Long id;
    private String name;
    private String description;
    private Integer estimatedDurationSeconds;
    private String difficulty;
    private List<TrainingPlanItemResponse> items;

    public TrainingPlanResponse() {}

    public TrainingPlanResponse(Long id, String name, String description, Integer estimatedDurationSeconds, String difficulty, List<TrainingPlanItemResponse> items) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.estimatedDurationSeconds = estimatedDurationSeconds;
        this.difficulty = difficulty;
        this.items = items;
    }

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
