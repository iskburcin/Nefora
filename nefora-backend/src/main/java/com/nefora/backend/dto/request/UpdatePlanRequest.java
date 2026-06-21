package com.nefora.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdatePlanRequest {

    @NotBlank(message = "Plan name is required")
    @Size(max = 120, message = "Plan name must be less than 120 characters")
    private String name;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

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
