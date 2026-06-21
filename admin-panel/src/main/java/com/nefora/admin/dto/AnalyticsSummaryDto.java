package com.nefora.admin.dto;

public class AnalyticsSummaryDto {
    private Long totalUsers;
    private Long signupsThisWeek;
    private Long totalSessions;
    private Double completionRate;

    public AnalyticsSummaryDto() {}

    public Long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }

    public Long getSignupsThisWeek() { return signupsThisWeek; }
    public void setSignupsThisWeek(Long signupsThisWeek) { this.signupsThisWeek = signupsThisWeek; }

    public Long getTotalSessions() { return totalSessions; }
    public void setTotalSessions(Long totalSessions) { this.totalSessions = totalSessions; }

    public Double getCompletionRate() { return completionRate; }
    public void setCompletionRate(Double completionRate) { this.completionRate = completionRate; }
}
