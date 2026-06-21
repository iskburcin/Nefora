package com.nefora.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_email", columnList = "email", unique = true),
        @Index(name = "idx_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_role", columnList = "role"),
        @Index(name = "idx_users_is_active", columnList = "is_active")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", length = 120, nullable = false)
    private String fullName;

    @Column(name = "first_name", length = 80)
    private String firstName;

    @Column(name = "last_name", length = 80)
    private String lastName;

    @Column(name = "username", length = 60, unique = true)
    private String username;

    @Column(name = "email", length = 160, unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20, nullable = false)
    private UserRole role = UserRole.USER;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "daily_goal_minutes", nullable = false)
    private Integer dailyGoalMinutes = 15;

    @Column(name = "current_streak_days", nullable = false)
    private Integer currentStreakDays = 0;

    @Column(name = "longest_streak_days", nullable = false)
    private Integer longestStreakDays = 0;

    @Column(name = "total_training_seconds", nullable = false)
    private Integer totalTrainingSeconds = 0;

    @Column(name = "display_name", length = 120)
    private String displayName;

    @Column(name = "streak_alert_time")
    private java.time.LocalTime streakAlertTime;

    @Column(name = "sound_effects_enabled", nullable = false)
    private Boolean soundEffectsEnabled = true;

    @Column(name = "vibration_enabled", nullable = false)
    private Boolean vibrationEnabled = true;

    @Column(name = "metronome_sound_name", length = 50)
    private String metronomeSoundName = "classic";

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public Integer getDailyGoalMinutes() {
        return dailyGoalMinutes;
    }

    public void setDailyGoalMinutes(Integer dailyGoalMinutes) {
        this.dailyGoalMinutes = dailyGoalMinutes;
    }

    public Integer getCurrentStreakDays() {
        return currentStreakDays;
    }

    public void setCurrentStreakDays(Integer currentStreakDays) {
        this.currentStreakDays = currentStreakDays;
    }

    public Integer getLongestStreakDays() {
        return longestStreakDays;
    }

    public void setLongestStreakDays(Integer longestStreakDays) {
        this.longestStreakDays = longestStreakDays;
    }

    public Integer getTotalTrainingSeconds() {
        return totalTrainingSeconds;
    }

    public void setTotalTrainingSeconds(Integer totalTrainingSeconds) {
        this.totalTrainingSeconds = totalTrainingSeconds;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : fullName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public java.time.LocalTime getStreakAlertTime() {
        return streakAlertTime;
    }

    public void setStreakAlertTime(java.time.LocalTime streakAlertTime) {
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

    // Alias / Compatibility Getters and Setters
    public Integer getCurrentStreak() {
        return currentStreakDays;
    }

    public void setCurrentStreak(Integer currentStreak) {
        this.currentStreakDays = currentStreak != null ? currentStreak : 0;
    }

    public Integer getLongestStreak() {
        return longestStreakDays;
    }

    public void setLongestStreak(Integer longestStreak) {
        this.longestStreakDays = longestStreak != null ? longestStreak : 0;
    }

    public Integer getDailyDurationTargetMinutes() {
        return dailyGoalMinutes;
    }

    public void setDailyDurationTargetMinutes(Integer dailyDurationTargetMinutes) {
        this.dailyGoalMinutes = dailyDurationTargetMinutes != null ? dailyDurationTargetMinutes : 15;
    }
}
