package com.nefora.app.data.model;

/**
 * BreathPattern — Represents one breath training pattern (e.g. Box Breathing).
 *
 * <p>Phase timings array: {@code [inhale, hold, exhale, hold]} in seconds.
 * This exact array is passed via {@code Intent} to {@code ActiveSessionActivity}
 * using the key {@code Constants.EXTRA_PHASE_TIMINGS}.
 *
 * <p>Phase 1: Static list from {@code MockExerciseRepository}.
 * Phase 2: Fetched from {@code GET /api/v1/breath-patterns}.
 */
public class BreathPattern {

    /** Filter tag constants — match the ChipGroup filter labels in BreathPatternsActivity. */
    public static final String FILTER_FOCUS  = "focus";
    public static final String FILTER_RELAX  = "relax";
    public static final String FILTER_ENERGY = "energy";

    /** Difficulty level constants — match strings.xml keys. */
    public static final String DIFFICULTY_BEGINNER     = "beginner";
    public static final String DIFFICULTY_INTERMEDIATE = "intermediate";
    public static final String DIFFICULTY_ADVANCED     = "advanced";

    private final String id;
    private final String name;           // e.g. "Box Breathing"
    private final String subtitle;       // short description
    private final int[] phaseTimings;    // [inhale, hold, exhale, hold] in seconds
    private final String durationLabel;  // e.g. "5 min"
    private final String difficulty;     // one of DIFFICULTY_* constants above
    private final String filterTag;      // one of FILTER_* constants above

    public BreathPattern(String id,
                         String name,
                         String subtitle,
                         int[] phaseTimings,
                         String durationLabel,
                         String difficulty,
                         String filterTag) {
        this.id = id;
        this.name = name;
        this.subtitle = subtitle;
        this.phaseTimings = phaseTimings;
        this.durationLabel = durationLabel;
        this.difficulty = difficulty;
        this.filterTag = filterTag;
    }

    public String getId()            { return id; }
    public String getName()          { return name; }
    public String getSubtitle()      { return subtitle; }
    public int[] getPhaseTimings()   { return phaseTimings; }
    public String getDurationLabel() { return durationLabel; }
    public String getDifficulty()    { return difficulty; }
    public String getFilterTag()     { return filterTag; }
}
