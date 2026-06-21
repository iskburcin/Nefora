package com.nefora.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

/**
 * LocaleHelper — Locale/language management utility for NEFORA.
 *
 * <p>Supported locales in Phase 1:
 * <ul>
 *   <li>{@code "en"} — English (default)</li>
 *   <li>{@code "tr"} — Turkish</li>
 * </ul>
 *
 * <p>How it works:
 * <ol>
 *   <li>The user selects a language via the EN/TR toggle on SignUpActivity.</li>
 *   <li>{@link #setLocale(Context, String)} persists the choice to SharedPreferences
 *       and triggers an Activity recreate.</li>
 *   <li>{@link #wrap(Context)} is called in every Activity's {@code attachBaseContext()}
 *       and in {@code NeforaApplication.attachBaseContext()} to apply the saved locale.</li>
 * </ol>
 *
 * <p>Usage in Activities:
 * <pre>
 *   {@literal @}Override
 *   protected void attachBaseContext(Context newBase) {
 *       super.attachBaseContext(LocaleHelper.wrap(newBase));
 *   }
 * </pre>
 */
public final class LocaleHelper {

    private static final String PREFS_NAME = "nefora_prefs";
    private static final String KEY_LANGUAGE = "selected_language";
    private static final String DEFAULT_LANGUAGE = "en";

    // Private constructor — utility class, not instantiable.
    private LocaleHelper() { }

    /**
     * Persists the chosen locale and returns a context wrapped with that locale.
     * Call this from the language toggle's click listener, then call
     * {@code activity.recreate()} so the new locale takes effect immediately.
     *
     * @param context  Any context (Activity or Application).
     * @param language ISO 639-1 language code, e.g. {@code "en"} or {@code "tr"}.
     * @return A context configured with the new locale.
     */
    public static Context setLocale(Context context, String language) {
        persist(context, language);
        return wrap(context, language);
    }

    /**
     * Returns a context wrapped with the previously persisted locale.
     * If no locale has been saved, falls back to {@link #DEFAULT_LANGUAGE}.
     *
     * @param context Base context from {@code attachBaseContext}.
     * @return Context with the correct locale applied.
     */
    public static Context wrap(Context context) {
        String language = getPersistedLanguage(context);
        return wrap(context, language);
    }

    /**
     * Returns the currently persisted language code.
     *
     * @param context Any context.
     * @return ISO 639-1 language code (default: {@code "en"}).
     */
    public static String getPersistedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE);
    }

    // ── Private helpers ───────────────────────────────────────────────────

    private static void persist(Context context, String language) {
        SharedPreferences.Editor editor = context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit();
        editor.putString(KEY_LANGUAGE, language);
        editor.apply();
    }

    private static Context wrap(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);

        return context.createConfigurationContext(config);
    }
}
