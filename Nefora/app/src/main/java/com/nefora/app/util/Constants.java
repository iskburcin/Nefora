package com.nefora.app.util;

/**
 * Constants — App-wide constant values for NEFORA.
 *
 * <p>Rules:
 * <ul>
 *   <li>User-visible text → {@code strings.xml}, never here.</li>
 *   <li>Colors → {@code colors.xml}, never here.</li>
 *   <li>This class holds technical constants: SharedPreferences keys,
 *       Intent extra keys, request codes, timer durations, etc.</li>
 * </ul>
 *
 * <p>Add new constants in the relevant section below. Group by feature area.
 */
public final class Constants {

    // Private constructor — utility class, not instantiable.
    private Constants() { }

    // ── SharedPreferences ──────────────────────────────────────────────────

    /** Name of the single SharedPreferences file used across the app. */
    public static final String PREFS_NAME = "nefora_prefs";

    /** Boolean. True if the user has completed the onboarding flow at least once. */
    public static final String PREF_HAS_SEEN_ONBOARDING = "has_seen_onboarding";

    /** String. The user's mock display name (set on SignUp, used on Dashboard greeting). */
    public static final String PREF_USER_NAME = "user_name";

    /** Boolean. True if a mock session token exists (used in Phase 1 to skip Sign In). */
    public static final String PREF_IS_LOGGED_IN = "is_logged_in";

    // ── Intent Extras — ActiveSessionActivity ─────────────────────────────

    /**
     * String extra. The display name of the breath pattern, e.g. "Box Breathing".
     * Passed from BreathPatternsActivity → ActiveSessionActivity.
     */
    public static final String EXTRA_PATTERN_NAME = "extra_pattern_name";

    /**
     * int[] extra. Phase timings in seconds: [inhale, hold, exhale, hold].
     * Passed from BreathPatternsActivity → ActiveSessionActivity.
     * Default (if missing): {4, 4, 4, 4}.
     */
    public static final String EXTRA_PHASE_TIMINGS = "extra_phase_timings";

    // ── Defaults ──────────────────────────────────────────────────────────

    /** Default splash screen display duration in milliseconds. */
    public static final long SPLASH_DELAY_MS = 1500L;

    /** Default breath session phase timings (Box Breathing: 4-4-4-4). */
    public static final int[] DEFAULT_PHASE_TIMINGS = {4, 4, 4, 4};

    /** Default mock user name shown on the Dashboard greeting. */
    public static final String DEFAULT_USER_NAME = "Alex";
}
