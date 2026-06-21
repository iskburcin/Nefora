package com.nefora.app.data.model;

import java.util.List;

/**
 * DashboardStats — Aggregate data displayed on the Dashboard home screen.
 *
 * <p>Contains streak, daily goal progress, weekly bar-chart heights, and
 * the recent activity list. All values are mocked in Phase 1 via
 * {@code MockExerciseRepository.getDashboardStats()}.
 *
 * <p>weeklyMinutes: 7-element array [Mon … Sun], minutes practiced per day.
 * Used to calculate relative bar heights in the weekly chart.
 *
 * <p>Phase 2: Replace mock data with data from {@code GET /api/v1/dashboard}.
 */
public class DashboardStats {

    private final int streakDays;
    private final int dailyGoalPercent;       // 0–100
    private final int[] weeklyMinutes;        // length 7: Mon=0 … Sun=6
    private final String recommendedSessionTitle;
    private final List<RecentActivity> recentActivities;

    public DashboardStats(int streakDays,
                          int dailyGoalPercent,
                          int[] weeklyMinutes,
                          String recommendedSessionTitle,
                          List<RecentActivity> recentActivities) {
        this.streakDays = streakDays;
        this.dailyGoalPercent = dailyGoalPercent;
        this.weeklyMinutes = weeklyMinutes;
        this.recommendedSessionTitle = recommendedSessionTitle;
        this.recentActivities = recentActivities;
    }

    public int getStreakDays()                        { return streakDays; }
    public int getDailyGoalPercent()                  { return dailyGoalPercent; }
    public int[] getWeeklyMinutes()                   { return weeklyMinutes; }
    public String getRecommendedSessionTitle()        { return recommendedSessionTitle; }
    public List<RecentActivity> getRecentActivities() { return recentActivities; }

    // ── Nested: RecentActivity ──────────────────────────────────────────

    /**
     * One row in the "Recent Activities" RecyclerView on the Dashboard.
     */
    public static class RecentActivity {
        private final String title;
        private final String timestamp;   // e.g. "2 hours ago"
        private final int accuracyPercent;
        private final String iconResName; // e.g. "ic_activity_breath"

        public RecentActivity(String title,
                              String timestamp,
                              int accuracyPercent,
                              String iconResName) {
            this.title = title;
            this.timestamp = timestamp;
            this.accuracyPercent = accuracyPercent;
            this.iconResName = iconResName;
        }

        public String getTitle()          { return title; }
        public String getTimestamp()      { return timestamp; }
        public int getAccuracyPercent()   { return accuracyPercent; }
        public String getIconResName()    { return iconResName; }
    }
}
