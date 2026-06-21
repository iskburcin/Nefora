package com.nefora.backend.dto.request;

public class UpdateProfileRequest {

    private String displayName;
    private Integer dailyDurationTargetMinutes;
    private String streakAlertTime;
    private Boolean soundEffectsEnabled;
    private Boolean vibrationEnabled;
    private String metronomeSoundName;

    // Getters and Setters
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
