package com.nefora.backend.dto.response;

public class AuthResponse {

    private String token;
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String role;
    private Integer dailyDurationTargetMinutes;
    private String streakAlertTime;
    private Boolean soundEffectsEnabled;
    private Boolean vibrationEnabled;
    private String metronomeSoundName;
    private Integer currentStreak;
    private Integer longestStreak;

    public AuthResponse(String token, Long id, String username, String email, String displayName, String role,
                        Integer dailyDurationTargetMinutes, String streakAlertTime, Boolean soundEffectsEnabled,
                        Boolean vibrationEnabled, String metronomeSoundName, Integer currentStreak, Integer longestStreak) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
        this.dailyDurationTargetMinutes = dailyDurationTargetMinutes;
        this.streakAlertTime = streakAlertTime;
        this.soundEffectsEnabled = soundEffectsEnabled;
        this.vibrationEnabled = vibrationEnabled;
        this.metronomeSoundName = metronomeSoundName;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
    }

    // Getters and Setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getDailyDurationTargetMinutes() {
        return dailyDurationTargetMinutes;
    }

    public void setDailyDurationTargetMinutes(Integer dailyDurationTargetMinutes) {
        this.dailyDurationTargetMinutes = dailyDurationTargetMinutes;
    }

    public String getStreakAlertTime() {
        return streakAlertTime;
    }

    public void setStreakAlertTime(String streakAlertTime) {
        this.streakAlertTime = streakAlertTime;
    }

    public Boolean getSoundEffectsEnabled() {
        return soundEffectsEnabled;
    }

    public void setSoundEffectsEnabled(Boolean soundEffectsEnabled) {
        this.soundEffectsEnabled = soundEffectsEnabled;
    }

    public Boolean getVibrationEnabled() {
        return vibrationEnabled;
    }

    public void setVibrationEnabled(Boolean vibrationEnabled) {
        this.vibrationEnabled = vibrationEnabled;
    }

    public String getMetronomeSoundName() {
        return metronomeSoundName;
    }

    public void setMetronomeSoundName(String metronomeSoundName) {
        this.metronomeSoundName = metronomeSoundName;
    }

    public Integer getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(Integer currentStreak) {
        this.currentStreak = currentStreak;
    }

    public Integer getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(Integer longestStreak) {
        this.longestStreak = longestStreak;
    }
}
