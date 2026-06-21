package com.nefora.app.data.remote;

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

    public Integer getStreakDays() { return streakDays; }
    public Double getTodayMinutes() { return todayMinutes; }
    public Integer getTargetMinutes() { return targetMinutes; }
    public Map<String, Double> getWeeklyMinutesByDay() { return weeklyMinutesByDay; }
    public List<RecentSessionDto> getRecentSessions() { return recentSessions; }
    public List<AchievementDto> getAchievements() { return achievements; }
    public List<RecommendationDto> getRecommendations() { return recommendations; }

    public static class RecentSessionDto {
        private Long sessionId;
        private String type;
        private String name;
        private Integer durationSeconds;
        private String endedAt;
        private Boolean completed;
        private Integer accuracyOrClarity;

        public Long getSessionId() { return sessionId; }
        public String getType() { return type; }
        public String getName() { return name; }
        public Integer getDurationSeconds() { return durationSeconds; }
        public String getEndedAt() { return endedAt; }
        public Boolean getCompleted() { return completed; }
        public Integer getAccuracyOrClarity() { return accuracyOrClarity; }
    }

    public static class AchievementDto {
        private String code;
        private String title;
        private String description;
        private String iconName;
        private String unlockedAt;

        public String getCode() { return code; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getIconName() { return iconName; }
        public String getUnlockedAt() { return unlockedAt; }
    }

    public static class RecommendationDto {
        private Long id;
        private String type;
        private String title;
        private String body;
        private String refType;
        private Long refId;

        public Long getId() { return id; }
        public String getType() { return type; }
        public String getTitle() { return title; }
        public String getBody() { return body; }
        public String getRefType() { return refType; }
        public Long getRefId() { return refId; }
    }
}
