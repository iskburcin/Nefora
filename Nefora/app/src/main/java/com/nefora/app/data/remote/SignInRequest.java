package com.nefora.app.data.remote;

import com.google.gson.annotations.SerializedName;

public class SignInRequest {
    @SerializedName("usernameOrEmail")
    private String email;
    private String password;

    public SignInRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
