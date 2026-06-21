package com.nefora.backend.dto.request;

public class UpdateUserRequest {
    private String username;
    private String birthday; // yyyy-MM-dd
    private String displayName;
    private Integer dailyDurationTargetMinutes;
    private String streakAlertTime; // HH:mm
    private Boolean soundEffectsEnabled;
    private Boolean vibrationEnabled;
    private String metronomeSoundName;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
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
}
