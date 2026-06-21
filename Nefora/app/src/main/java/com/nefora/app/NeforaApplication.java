package com.nefora.app;

import android.app.Application;
import android.content.Context;
import android.os.StrictMode;
import com.nefora.app.data.repository.RemoteExerciseRepository;


import com.nefora.app.util.LocaleHelper;
import com.nefora.app.util.ThemeHelper;

/**
 * NeforaApplication — Custom Application class for NEFORA.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Apply persisted night-mode setting on startup (before any Activity inflates views).</li>
 *   <li>Apply persisted locale on startup (via LocaleHelper).</li>
 *   <li>Serve as the global application context for singletons (Phase 2: Glide, Retrofit, etc.).</li>
 * </ul>
 *
 * <p>Declared in AndroidManifest.xml via {@code android:name=".NeforaApplication"}.
 *
 * <p>Phase 2 additions expected here:
 * <ul>
 *   <li>Timber / SLF4J logging init</li>
 *   <li>Glide module registration (if custom)</li>
 *   <li>Retrofit / OkHttp base URL configuration</li>
 * </ul>
 */
public class NeforaApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Allow synchronous network calls during this development phase
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);

        // Initialize remote repository singleton
        RemoteExerciseRepository.initialize(this);

        // Apply persisted night-mode preference BEFORE any Activity starts.
        // ThemeHelper reads from SharedPreferences and calls AppCompatDelegate.setDefaultNightMode().
        ThemeHelper.applyPersistedTheme(this);
    }

    /**
     * Override attachBaseContext to wrap the context with the user's persisted locale.
     * This ensures every string resource loaded by Activities uses the correct language.
     */
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.wrap(base));
    }
}
