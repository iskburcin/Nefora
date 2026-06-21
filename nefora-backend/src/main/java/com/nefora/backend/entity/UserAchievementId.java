package com.nefora.backend.entity;

import java.io.Serializable;
import java.util.Objects;

public class UserAchievementId implements Serializable {

    private Long user;
    private Long achievement;

    public UserAchievementId() {}

    public UserAchievementId(Long user, Long achievement) {
        this.user = user;
        this.achievement = achievement;
    }

    public Long getUser() {
        return user;
    }

    public void setUser(Long user) {
        this.user = user;
    }

    public Long getAchievement() {
        return achievement;
    }

    public void setAchievement(Long achievement) {
        this.achievement = achievement;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserAchievementId that = (UserAchievementId) o;
        return Objects.equals(user, that.user) && Objects.equals(achievement, that.achievement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, achievement);
    }
}
