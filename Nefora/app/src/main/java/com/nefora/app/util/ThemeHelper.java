package com.nefora.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * ThemeHelper — Night mode (Dark/Light) management utility for NEFORA.
 *
 * <p>Persists the user's preferred theme to SharedPreferences and applies it
 * via {@link AppCompatDelegate#setDefaultNightMode(int)}. Because this sets
 * the global default, it affects every Activity automatically — no per-Activity
 * theme switching needed.
 *
 * <p>Usage:
 * <pre>
 *   // In NeforaApplication.onCreate():
 *   ThemeHelper.applyPersistedTheme(this);
 *
 *   // In the dark/light toggle listener:
 *   ThemeHelper.setNightMode(this, AppCompatDelegate.MODE_NIGHT_YES);
 * </pre>
 */
public final class ThemeHelper {

    private static final String PREFS_NAME = "nefora_prefs";
    private static final String KEY_NIGHT_MODE = "night_mode";
    private static final int DEFAULT_NIGHT_MODE = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

    // Private constructor — utility class, not instantiable.
    private ThemeHelper() { }

    /**
     * Applies the previously persisted night mode. Call this once in
     * {@code NeforaApplication.onCreate()} so the theme is set before any
     * Activity is created.
     *
     * @param context Application context.
     */
    public static void applyPersistedTheme(Context context) {
        int nightMode = getPersistedNightMode(context);
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }

    /**
     * Persists and immediately applies the chosen night mode.
     * The system will recreate all Activities to reflect the change.
     *
     * @param context  Any context.
     * @param nightMode One of:
     *                  {@link AppCompatDelegate#MODE_NIGHT_YES} (dark),
     *                  {@link AppCompatDelegate#MODE_NIGHT_NO} (light),
     *                  {@link AppCompatDelegate#MODE_NIGHT_FOLLOW_SYSTEM}.
     */
    public static void setNightMode(Context context, int nightMode) {
        persist(context, nightMode);
        AppCompatDelegate.setDefaultNightMode(nightMode);
    }

    /**
     * Returns the currently persisted night mode integer.
     *
     * @param context Any context.
     * @return One of {@code AppCompatDelegate.MODE_NIGHT_*} constants.
     */
    public static int getPersistedNightMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_NIGHT_MODE, DEFAULT_NIGHT_MODE);
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private static void persist(Context context, int nightMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_NIGHT_MODE, nightMode)
                .apply();
    }
}
