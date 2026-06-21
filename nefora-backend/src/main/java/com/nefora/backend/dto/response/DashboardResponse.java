package com.nefora.backend.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DashboardResponse {

    private Integer streakDays;
    private Double todayMinutes;
    private Integer targetMinutes;
    private Map<String, Double> weeklyMinutesByDay;
    private List<RecentSessionDto> recentSessions;
    private List<AchievementDto> achievements;
    private List<RecommendationDto> recommendations;

    // Getters and Setters
    public Integer getStreakDays() {
        return streakDays;
    }

    public void setStreakDays(Integer streakDays) {
        this.streakDays = streakDays;
    }

    public Double getTodayMinutes() {
        return todayMinutes;
    }

    public void setTodayMinutes(Double todayMinutes) {
        this.todayMinutes = todayMinutes;
    }

    public Integer getTargetMinutes() {
        return targetMinutes;
    }

    public void setTargetMinutes(Integer targetMinutes) {
        this.targetMinutes = targetMinutes;
    }

    public Map<String, Double> getWeeklyMinutesByDay() {
        return weeklyMinutesByDay;
    }

    public void setWeeklyMinutesByDay(Map<String, Double> weeklyMinutesByDay) {
        this.weeklyMinutesByDay = weeklyMinutesByDay;
    }

    public List<RecentSessionDto> getRecentSessions() {
        return recentSessions;
    }

    public void setRecentSessions(List<RecentSessionDto> recentSessions) {
        this.recentSessions = recentSessions;
    }

    public List<AchievementDto> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<AchievementDto> achievements) {
        this.achievements = achievements;
    }

    public List<RecommendationDto> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<RecommendationDto> recommendations) {
        this.recommendations = recommendations;
    }

    // Inner DTOs
    public static class RecentSessionDto {
        private Long sessionId;
        private String type; // "BREATH" or "PRACTICE"
        private String name;
        private Integer durationSeconds;
        private LocalDateTime endedAt;
        private Boolean completed;
        private Integer accuracyOrClarity;

        public RecentSessionDto() {}

        public RecentSessionDto(Long sessionId, String type, String name, Integer durationSeconds,
                                LocalDateTime endedAt, Boolean completed, Integer accuracyOrClarity) {
            this.sessionId = sessionId;
            this.type = type;
            this.name = name;
            this.durationSeconds = durationSeconds;
            this.endedAt = endedAt;
            this.completed = completed;
            this.accuracyOrClarity = accuracyOrClarity;
        }

        public Long getSessionId() { return sessionId; }
        public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Integer getDurationSeconds() { return durationSeconds; }
        public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }

        public LocalDateTime getEndedAt() { return endedAt; }
        public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }

        public Boolean getCompleted() { return completed; }
        public void setCompleted(Boolean completed) { this.completed = completed; }

        public Integer getAccuracyOrClarity() { return accuracyOrClarity; }
        public void setAccuracyOrClarity(Integer accuracyOrClarity) { this.accuracyOrClarity = accuracyOrClarity; }
    }

    public static class AchievementDto {
        private String code;
        private String title;
        private String description;
        private String iconName;
        private LocalDateTime unlockedAt;

        public AchievementDto() {}

        public AchievementDto(String code, String title, String description, String iconName, LocalDateTime unlockedAt) {
            this.code = code;
            this.title = title;
            this.description = description;
            this.iconName = iconName;
            this.unlockedAt = unlockedAt;
        }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getIconName() { return iconName; }
        public void setIconName(String iconName) { this.iconName = iconName; }

        public LocalDateTime getUnlockedAt() { return unlockedAt; }
        public void setUnlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; }
    }

    public static class RecommendationDto {
        private Long id;
        private String type;
        private String title;
        private String body;
        private String refType;
        private Long refId;

        public RecommendationDto() {}

        public RecommendationDto(Long id, String type, String title, String body, String refType, Long refId) {
            this.id = id;
            this.type = type;
            this.title = title;
            this.body = body;
            this.refType = refType;
            this.refId = refId;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }

        public String getRefType() { return refType; }
        public void setRefType(String refType) { this.refType = refType; }

        public Long getRefId() { return refId; }
        public void setRefId(Long refId) { this.refId = refId; }
    }
}
