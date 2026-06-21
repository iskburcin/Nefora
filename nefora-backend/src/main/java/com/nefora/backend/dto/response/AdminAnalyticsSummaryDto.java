package com.nefora.backend.dto.response;

public class AdminAnalyticsSummaryDto {
    private Long totalUsers;
    private Long signupsThisWeek;
    private Long totalSessions;
    private Double completionRate;

    public AdminAnalyticsSummaryDto() {}

    public AdminAnalyticsSummaryDto(Long totalUsers, Long signupsThisWeek, Long totalSessions, Double completionRate) {
        this.totalUsers = totalUsers;
        this.signupsThisWeek = signupsThisWeek;
        this.totalSessions = totalSessions;
        this.completionRate = completionRate;
    }

    public Long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }

    public Long getSignupsThisWeek() { return signupsThisWeek; }
    public void setSignupsThisWeek(Long signupsThisWeek) { this.signupsThisWeek = signupsThisWeek; }

    public Long getTotalSessions() { return totalSessions; }
    public void setTotalSessions(Long totalSessions) { this.totalSessions = totalSessions; }

    public Double getCompletionRate() { return completionRate; }
    public void setCompletionRate(Double completionRate) { this.completionRate = completionRate; }
}
