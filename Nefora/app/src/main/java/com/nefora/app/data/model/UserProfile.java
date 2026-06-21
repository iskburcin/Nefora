package com.nefora.app.data.model;

/**
 * UserProfile — Data model representing a NEFORA user.
 *
 * <p>Phase 1: Populated from {@code MockExerciseRepository} with hardcoded values.
 * Phase 2: Deserialized from the Spring backend REST response (JWT-authenticated endpoint).
 *
 * <p>All fields are immutable after construction (use the Builder or plain constructor).
 */
public class UserProfile {

    private final String id;
    private final String displayName;
    private final String email;
    /** Avatar resource name (e.g. {@code "ic_avatar_default"}) or remote URL in Phase 2. */
    private final String avatarUrl;
    private final String roleBadge;       // e.g. "Voice Student", "Performer"
    private final float practiceHours;
    private final int exercisesCompleted;

    public UserProfile(String id,
                       String displayName,
                       String email,
                       String avatarUrl,
                       String roleBadge,
                       float practiceHours,
                       int exercisesCompleted) {
        this.id = id;
        this.displayName = displayName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.roleBadge = roleBadge;
        this.practiceHours = practiceHours;
        this.exercisesCompleted = exercisesCompleted;
    }

    public String getId()               { return id; }
    public String getDisplayName()      { return displayName; }
    public String getEmail()            { return email; }
    public String getAvatarUrl()        { return avatarUrl; }
    public String getRoleBadge()        { return roleBadge; }
    public float getPracticeHours()     { return practiceHours; }
    public int getExercisesCompleted()  { return exercisesCompleted; }
}
