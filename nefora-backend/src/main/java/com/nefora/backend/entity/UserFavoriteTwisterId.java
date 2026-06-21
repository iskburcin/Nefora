package com.nefora.backend.entity;

import java.io.Serializable;
import java.util.Objects;

public class UserFavoriteTwisterId implements Serializable {

    private Long user;
    private Long twister;

    public UserFavoriteTwisterId() {}

    public UserFavoriteTwisterId(Long user, Long twister) {
        this.user = user;
        this.twister = twister;
    }

    public Long getUser() {
        return user;
    }

    public void setUser(Long user) {
        this.user = user;
    }

    public Long getTwister() {
        return twister;
    }

    public void setTwister(Long twister) {
        this.twister = twister;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserFavoriteTwisterId that = (UserFavoriteTwisterId) o;
        return Objects.equals(user, that.user) && Objects.equals(twister, that.twister);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, twister);
    }
}
