package com.nefora.app.data.remote;

public class SignUpRequest {
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String displayName;

    public SignUpRequest(String username, String firstName, String lastName,
                         String email, String password) {
        this.username    = username;
        this.firstName   = firstName;
        this.lastName    = lastName;
        this.email       = email;
        this.password    = password;
        this.displayName = firstName + " " + lastName;
    }

    public String getUsername()    { return username; }
    public String getFirstName()   { return firstName; }
    public String getLastName()    { return lastName; }
    public String getEmail()       { return email; }
    public String getPassword()    { return password; }
    public String getDisplayName() { return displayName; }
}
