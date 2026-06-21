package com.nefora.backend.dto.response;

public class CategoryResponse {

    private Long id;
    private String code;
    private String iconName;
    private Integer exerciseCount;
    private String name;
    private String description;

    public CategoryResponse() {}

    public CategoryResponse(Long id, String code, String iconName, Integer exerciseCount, String name, String description) {
        this.id = id;
        this.code = code;
        this.iconName = iconName;
        this.exerciseCount = exerciseCount;
        this.name = name;
        this.description = description;
    }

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

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public Integer getExerciseCount() {
        return exerciseCount;
    }

    public void setExerciseCount(Integer exerciseCount) {
        this.exerciseCount = exerciseCount;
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
}
