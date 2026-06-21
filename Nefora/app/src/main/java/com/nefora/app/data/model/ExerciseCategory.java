package com.nefora.app.data.model;

/**
 * ExerciseCategory — Represents one exercise category card shown in the
 * Exercise Library grid and the Select Category grid.
 */
public class ExerciseCategory {

    private final String id;
    private final String nameStringKey;   // points to a strings.xml key, e.g. "category_breath"
    private final String iconResName;     // e.g. "ic_category_breath"
    private final int exerciseCount;
    private final String description;
    private final String displayName;

    public ExerciseCategory(String id,
                            String nameStringKey,
                            String iconResName,
                            int exerciseCount,
                            String description,
                            String displayName) {
        this.id = id;
        this.nameStringKey = nameStringKey;
        this.iconResName = iconResName;
        this.exerciseCount = exerciseCount;
        this.description = description;
        this.displayName = displayName;
    }

    public ExerciseCategory(String id,
                            String nameStringKey,
                            String iconResName,
                            int exerciseCount) {
        this(id, nameStringKey, iconResName, exerciseCount, "", null);
    }

    public String getId()             { return id; }
    public String getNameStringKey()  { return nameStringKey; }
    public String getIconResName()    { return iconResName; }
    public int getExerciseCount()     { return exerciseCount; }
    public String getDescription()    { return description; }
    public String getDisplayName()    { return displayName; }
}
