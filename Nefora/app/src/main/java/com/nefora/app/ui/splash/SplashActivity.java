package com.nefora.app.ui.splash;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.nefora.app.databinding.ActivitySplashBinding;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.ui.auth.SignInActivity;
import com.nefora.app.ui.onboarding.OnboardingActivity;
import com.nefora.app.util.Constants;

/**
 * SplashActivity — Entry point of the application.
 *
 * <p>Shown for {@link Constants#SPLASH_DELAY_MS} ms, then routes to:
 * <ul>
 *   <li>{@link OnboardingActivity} — if the user has never seen onboarding
 *       ({@code SharedPreferences["has_seen_onboarding"] == false}).</li>
 *   <li>{@link SignInActivity} — if onboarding was already completed
 *       (Phase 1: no real session check; always goes to SignIn after onboarding).</li>
 * </ul>
 *
 * <p>Layout: {@code activity_splash.xml}
 * Theme:  {@code Theme.Nefora.NoActionBar} (full-screen, no status bar).
 *
 * <p>Components:
 * <ul>
 *   <li>Centered logo ImageView (placeholder {@code @drawable/ic_logo_glyph})</li>
 *   <li>Two-line tagline TextView ({@code splash_tagline_line1/2})</li>
 *   <li>Three small loading dots (animated in Phase 2; static circles in Phase 1)</li>
 * </ul>
 */
public class SplashActivity extends BaseActivity {

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(this::navigateNext, Constants.SPLASH_DELAY_MS);
    }

    private void navigateNext() {
        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        boolean hasSeenOnboarding = prefs.getBoolean(Constants.PREF_HAS_SEEN_ONBOARDING, false);
        boolean isLoggedIn = prefs.getBoolean(Constants.PREF_IS_LOGGED_IN, false);
        String token = prefs.getString("auth_token", null);

        Intent intent;
        if (!hasSeenOnboarding) {
            intent = new Intent(this, OnboardingActivity.class);
        } else if (isLoggedIn && token != null && !token.isEmpty()) {
            intent = new Intent(this, com.nefora.app.ui.main.MainActivity.class);
        } else {
            intent = new Intent(this, SignInActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
