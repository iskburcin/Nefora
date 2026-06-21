package com.nefora.backend.dto.response;

public class TwisterResponse {

    private Long id;
    private String text;
    private String language;
    private String difficulty;
    private String targetLetters;
    private Integer wordCount;
    private Integer estimatedDurationSeconds;
    private Boolean isFavorite;
    private Boolean isCustom;

    public TwisterResponse() {}

    public TwisterResponse(Long id, String text, String language, String difficulty, String targetLetters,
                           Integer wordCount, Integer estimatedDurationSeconds, Boolean isFavorite, Boolean isCustom) {
        this.id = id;
        this.text = text;
        this.language = language;
        this.difficulty = difficulty;
        this.targetLetters = targetLetters;
        this.wordCount = wordCount;
        this.estimatedDurationSeconds = estimatedDurationSeconds;
        this.isFavorite = isFavorite;
        this.isCustom = isCustom;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Integer getWordCount() {
        return wordCount;
    }

    public void setWordCount(Integer wordCount) {
        this.wordCount = wordCount;
    }

    public Integer getEstimatedDurationSeconds() {
        return estimatedDurationSeconds;
    }

    public void setEstimatedDurationSeconds(Integer estimatedDurationSeconds) {
        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    public Boolean getFavorite() {
        return isFavorite;
    }

    public void setFavorite(Boolean favorite) {
        isFavorite = favorite;
    }

    public Boolean getCustom() {
        return isCustom;
    }

    public void setCustom(Boolean custom) {
        isCustom = custom;
    }
}
