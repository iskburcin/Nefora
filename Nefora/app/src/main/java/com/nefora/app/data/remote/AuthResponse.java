package com.nefora.app.data.remote;

public class AuthResponse {
    private String token;
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String role;
    private Integer dailyDurationTargetMinutes;

    public String getToken() { return token; }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
    public Integer getDailyDurationTargetMinutes() { return dailyDurationTargetMinutes; }
}
