package com.nefora.app.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;

import com.nefora.app.ui.base.BaseActivity;
import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.databinding.ActivitySignUpBinding;
import com.nefora.app.ui.main.MainActivity;
import com.nefora.app.util.Constants;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.SignUpRequest;
import com.nefora.app.data.remote.AuthResponse;

/**
 * SignUpActivity — New user registration screen.
 *
 * <p>Fields: username, first name, last name, email, password, confirm password.
 * <p>Layout: {@code activity_sign_up.xml}
 */
public class SignUpActivity extends BaseActivity {

    private ActivitySignUpBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupPasswordStrengthWatcher();
        setupCreateAccountButton();
        setupFooterLink();
    }

    /** Live password-strength bar updates as the user types. */
    private void setupPasswordStrengthWatcher() {
        binding.inputPassword.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                int strength = calculatePasswordStrength(s.toString());
                updateStrengthBar(strength);
            }
        });
    }

    private int calculatePasswordStrength(String pw) {
        int score = 0;
        if (pw.length() >= 8) score++;
        if (pw.matches(".*[A-Z].*")) score++;
        if (pw.matches(".*[0-9].*")) score++;
        if (pw.matches(".*[^a-zA-Z0-9].*")) score++;
        return score;
    }

    private void updateStrengthBar(int strength) {
        int[] colors = {
            getColor(R.color.nefora_error),      // weak
            0xFFE67E22,                           // fair (orange)
            0xFF27AE60,                           // good (green)
            getColor(R.color.nefora_primary)      // strong
        };
        int grey = com.google.android.material.color.MaterialColors.getColor(binding.getRoot(), com.google.android.material.R.attr.colorOutline, 0xFF888888);

        android.view.View[] segs = {
            binding.pwSeg1, binding.pwSeg2, binding.pwSeg3, binding.pwSeg4
        };

        String[] labels = { "", "Weak", "Fair", "Good", "Strong" };
        for (int i = 0; i < segs.length; i++) {
            if (i < strength) {
                segs[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(colors[Math.min(strength - 1, colors.length - 1)]));
                segs[i].setAlpha(1f);
            } else {
                segs[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(grey));
                segs[i].setAlpha(0.35f);
            }
        }
        binding.tvPasswordStrength.setText(labels[strength]);
    }

    private void setupCreateAccountButton() {
        binding.btnCreateAccount.setOnClickListener(v -> {
            if (!validateInputs()) return;

            String username  = binding.inputUsername.getEditText().getText().toString().trim();
            String firstName = binding.inputFirstName.getEditText().getText().toString().trim();
            String lastName  = binding.inputLastName.getEditText().getText().toString().trim();
            String email     = binding.inputEmail.getEditText().getText().toString().trim();
            String password  = binding.inputPassword.getEditText().getText().toString();

            binding.btnCreateAccount.setEnabled(false);

            SignUpRequest request = new SignUpRequest(username, firstName, lastName, email, password);
            NeforaApiService apiService = ApiClient.getApiService(this);
            apiService.signUp(request).enqueue(new retrofit2.Callback<AuthResponse>() {
                @Override
                public void onResponse(retrofit2.Call<AuthResponse> call, retrofit2.Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        AuthResponse auth = response.body();
                        String token = auth.getToken();

                        getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
                                .edit()
                                .putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                                .putString(Constants.PREF_USER_NAME, firstName + " " + lastName)
                                .putString("auth_token", token)
                                .apply();

                        ApiClient.resetInstance();

                        Snackbar.make(binding.getRoot(), "Account created successfully!", Snackbar.LENGTH_LONG).show();

                        binding.getRoot().postDelayed(() -> {
                            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                            finish();
                        }, 1200);
                    } else {
                        binding.btnCreateAccount.setEnabled(true);
                        String errMsg = "Registration failed. Email or username may already be taken.";
                        try {
                            if (response.errorBody() != null) {
                                String body = response.errorBody().string();
                                if (body.contains("message")) errMsg = body;
                            }
                        } catch (Exception ignored) {}
                        Snackbar.make(binding.getRoot(), errMsg, Snackbar.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<AuthResponse> call, Throwable t) {
                    binding.btnCreateAccount.setEnabled(true);
                    Snackbar.make(binding.getRoot(), "Network error: " + t.getMessage(), Snackbar.LENGTH_LONG).show();
                }
            });
        });
    }

    private void setupFooterLink() {
        binding.tvFooterLink.setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class)));
    }

    private boolean validateInputs() {
        boolean valid = true;

        // Username
        String username = binding.inputUsername.getEditText().getText().toString().trim();
        if (username.length() < 3) {
            binding.inputUsername.setError("Username must be at least 3 characters");
            valid = false;
        } else if (!username.matches("[a-zA-Z0-9_]+")) {
            binding.inputUsername.setError("Only letters, numbers, and underscores allowed");
            valid = false;
        } else {
            binding.inputUsername.setError(null);
        }

        // First name
        String firstName = binding.inputFirstName.getEditText().getText().toString().trim();
        if (TextUtils.isEmpty(firstName)) {
            binding.inputFirstName.setError("First name is required");
            valid = false;
        } else {
            binding.inputFirstName.setError(null);
        }

        // Last name
        String lastName = binding.inputLastName.getEditText().getText().toString().trim();
        if (TextUtils.isEmpty(lastName)) {
            binding.inputLastName.setError("Last name is required");
            valid = false;
        } else {
            binding.inputLastName.setError(null);
        }

        // Email
        String email = binding.inputEmail.getEditText().getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.inputEmail.setError(getString(R.string.auth_signup_error_email_invalid));
            valid = false;
        } else {
            binding.inputEmail.setError(null);
        }

        // Password
        String password = binding.inputPassword.getEditText().getText().toString();
        if (password.length() < 6) {
            binding.inputPassword.setError(getString(R.string.auth_signup_error_password_short));
            valid = false;
        } else {
            binding.inputPassword.setError(null);
        }

        // Confirm password
        String confirm = binding.inputConfirmPassword.getEditText().getText().toString();
        if (!confirm.equals(password)) {
            binding.inputConfirmPassword.setError("Passwords do not match");
            valid = false;
        } else {
            binding.inputConfirmPassword.setError(null);
        }

        return valid;
    }
}
