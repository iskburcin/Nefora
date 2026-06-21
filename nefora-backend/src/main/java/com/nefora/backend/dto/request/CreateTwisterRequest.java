package com.nefora.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateTwisterRequest {

    @NotBlank(message = "Twister text is required")
    @Size(max = 500, message = "Twister text must be less than 500 characters")
    private String text;

    @NotBlank(message = "Language is required")
    @Size(max = 5, message = "Language code must be less than 5 characters")
    private String language;

    @NotBlank(message = "Difficulty is required")
    private String difficulty;

    @Size(max = 100, message = "Target letters must be less than 100 characters")
    private String targetLetters;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getTargetLetters() {
        return targetLetters;
    }

    public void setTargetLetters(String targetLetters) {
        this.targetLetters = targetLetters;
    }
}
