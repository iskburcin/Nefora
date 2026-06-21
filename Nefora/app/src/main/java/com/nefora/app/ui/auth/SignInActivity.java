package com.nefora.app.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.R;
import com.nefora.app.databinding.ActivitySignInBinding;
import com.nefora.app.ui.main.MainActivity;
import com.nefora.app.util.Constants;
import com.nefora.app.util.LocaleHelper;
import com.nefora.app.util.ThemeHelper;
import androidx.appcompat.app.AppCompatDelegate;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.SignInRequest;
import com.nefora.app.data.remote.AuthResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * SignInActivity — User login screen.
 *
 * <p>Source mockup: {@code sign_in_light_mode.html}
 * <p>Layout: {@code activity_sign_in.xml}
 *
 * <p>Components:
 * <ul>
 *   <li>Email + Password TextInputLayouts</li>
 *   <li>"Forgot Password?" end-aligned link → {@link ForgotPasswordActivity}</li>
 *   <li>"Sign In" MaterialButton → mock auth → MainActivity (clears back-stack)</li>
 *   <li>"OR" divider</li>
 *   <li>"Sign in with Google" outlined button (Phase 1: Snackbar "Coming soon")</li>
 *   <li>Footer link → {@link SignUpActivity}</li>
 * </ul>
 *
 * <p>Back-stack: After navigating to MainActivity, SignInActivity is finished so
 * pressing Back from MainActivity does NOT return here.
 * Use {@code Intent.FLAG_ACTIVITY_CLEAR_TOP | FLAG_ACTIVITY_SINGLE_TOP} on the
 * MainActivity intent.
 */
public class SignInActivity extends BaseActivity {

    private ActivitySignInBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE);
        boolean hasSeenOnboarding = prefs.getBoolean(Constants.PREF_HAS_SEEN_ONBOARDING, false);
        if (hasSeenOnboarding) {
            binding.signInTopBar.setVisibility(android.view.View.VISIBLE);
            setupSwitchers();
        }

        binding.tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));

        binding.btnSignIn.setOnClickListener(v -> performSignIn());

        binding.btnGoogleSignIn.setOnClickListener(v ->
                Snackbar.make(binding.getRoot(),
                        R.string.auth_signin_google_coming_soon, Snackbar.LENGTH_SHORT).show());

        binding.tvFooterLink.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void setupSwitchers() {
        // 1. Language Toggle
        String currentLang = LocaleHelper.getPersistedLanguage(this);
        binding.toggleLanguage.check("en".equals(currentLang) ? R.id.btnLangEn : R.id.btnLangTr);
        binding.toggleLanguage.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            String lang = (checkedId == R.id.btnLangEn) ? "en" : "tr";
            if (!lang.equals(LocaleHelper.getPersistedLanguage(this))) {
                LocaleHelper.setLocale(this, lang);
                recreate();
            }
        });

        // 2. Theme Toggle
        int currentMode = ThemeHelper.getPersistedNightMode(this);
        updateThemeIcon(currentMode);
        binding.btnThemeToggle.setOnClickListener(v -> {
            int activeMode = ThemeHelper.getPersistedNightMode(this);
            int newMode = (activeMode == AppCompatDelegate.MODE_NIGHT_YES)
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES;
            ThemeHelper.setNightMode(this, newMode);
            updateThemeIcon(newMode);
            recreate();
        });
    }

    private void updateThemeIcon(int mode) {
        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.btnThemeToggle.setIconResource(R.drawable.ic_moon);
        } else {
            binding.btnThemeToggle.setIconResource(R.drawable.ic_sun);
        }
    }

    private void performSignIn() {
        if (!validateInputs()) return;

        String email = binding.inputEmail.getEditText().getText().toString().trim();
        String password = binding.inputPassword.getEditText().getText().toString();

        binding.btnSignIn.setEnabled(false);

        SignInRequest request = new SignInRequest(email, password);
        NeforaApiService apiService = ApiClient.getApiService(this);
        apiService.signIn(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    String token = auth.getToken();
                    String displayName = auth.getDisplayName();
                    if (displayName == null || displayName.isEmpty()) {
                        displayName = auth.getUsername();
                    }

                    getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
                            .edit()
                            .putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                            .putString(Constants.PREF_USER_NAME, displayName)
                            .putString("auth_token", token)
                            .apply();

                    // Force a fresh ApiClient so the new token is picked up on first protected request
                    ApiClient.resetInstance();

                    Snackbar.make(binding.getRoot(), "Signed in successfully", Snackbar.LENGTH_SHORT).show();

                    binding.getRoot().postDelayed(() -> {
                        Intent intent = new Intent(SignInActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    }, 1000);
                } else {
                    binding.btnSignIn.setEnabled(true);
                    Snackbar.make(binding.getRoot(), "Authentication failed. Please check your credentials.", Snackbar.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                binding.btnSignIn.setEnabled(true);
                Snackbar.make(binding.getRoot(), "Network error: " + t.getMessage(), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private boolean validateInputs() {
        boolean valid = true;

        String email = binding.inputEmail.getEditText().getText().toString().trim();
        if (android.text.TextUtils.isEmpty(email)) {
            binding.inputEmail.setError("Email is required");
            valid = false;
        } else {
            binding.inputEmail.setError(null);
        }

        String password = binding.inputPassword.getEditText().getText().toString();
        if (password.length() < 4) {
            binding.inputPassword.setError("Password must be at least 4 characters");
            valid = false;
        } else {
            binding.inputPassword.setError(null);
        }

        return valid;
    }
}
