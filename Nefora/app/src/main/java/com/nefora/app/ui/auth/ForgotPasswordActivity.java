package com.nefora.app.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.R;
import com.nefora.app.databinding.ActivityForgotPasswordBinding;

/**
 * ForgotPasswordActivity — Implements 6-digit email token verification flow.
 *
 * <p>Flow:
 * <ol>
 *   <li>Step 1 (Email): Enter email, click "Send Code" -> sends mock code (e.g. 123456)</li>
 *   <li>Step 2 (Token): Enter 6-digit code, click "Verify Code" -> validates code</li>
 *   <li>Step 3 (Password): Enter new password and confirm it -> mock reset and returns to Sign In</li>
 * </ol>
 *
 * <p>Layout: {@code activity_forgot_password.xml}
 */
public class ForgotPasswordActivity extends BaseActivity {

    private ActivityForgotPasswordBinding binding;
    private String userEmail = "";
    private final String mockToken = "123456";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Back to Sign In Link
        binding.tvBackToSignIn.setOnClickListener(v -> finish());

        setupStepEmail();
        setupStepToken();
        setupStepPassword();
    }

    private void setupStepEmail() {
        binding.btnSendCode.setOnClickListener(v -> {
            String email = binding.inputEmail.getEditText().getText().toString().trim();
            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.inputEmail.setError(getString(R.string.auth_signup_error_email_invalid));
                return;
            }
            binding.inputEmail.setError(null);
            userEmail = email;

            // Transition to Step 2
            sendMockCode();
        });
    }

    private void sendMockCode() {
        // Formatted verification text
        String descFormat = getString(R.string.auth_forgot_token_subtitle);
        binding.tvTokenDesc.setText(String.format(descFormat, userEmail));

        // Toast with the mock verification code
        Toast.makeText(this, "Mock Code Sent: " + mockToken, Toast.LENGTH_LONG).show();
        Snackbar.make(binding.getRoot(), R.string.auth_forgot_mock_success, Snackbar.LENGTH_SHORT).show();

        binding.layoutStepEmail.setVisibility(View.GONE);
        binding.layoutStepToken.setVisibility(View.VISIBLE);
        binding.layoutStepPassword.setVisibility(View.GONE);
    }

    private void setupStepToken() {
        binding.btnResendCode.setOnClickListener(v -> sendMockCode());

        binding.btnVerifyCode.setOnClickListener(v -> {
            String token = binding.etToken.getText().toString().trim();
            if (token.length() < 6) {
                binding.inputToken.setError(getString(R.string.auth_forgot_token_error_invalid));
                return;
            }

            if (!mockToken.equals(token)) {
                binding.inputToken.setError(getString(R.string.auth_forgot_token_error_invalid));
                return;
            }

            binding.inputToken.setError(null);
            Toast.makeText(this, R.string.auth_forgot_token_mock_success, Toast.LENGTH_SHORT).show();

            // Transition to Step 3
            binding.layoutStepToken.setVisibility(View.GONE);
            binding.layoutStepPassword.setVisibility(View.VISIBLE);
        });

        // Clear error when typing
        binding.etToken.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.inputToken.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupStepPassword() {
        binding.btnResetPassword.setOnClickListener(v -> {
            String newPassword = binding.etNewPassword.getText().toString();
            String confirmPassword = binding.etConfirmPassword.getText().toString();

            if (TextUtils.isEmpty(newPassword)) {
                binding.inputNewPassword.setError(getString(R.string.auth_forgot_pass_error_empty));
                return;
            }
            binding.inputNewPassword.setError(null);

            if (newPassword.length() < 8) {
                binding.inputNewPassword.setError(getString(R.string.auth_signup_error_password_short));
                return;
            }
            binding.inputNewPassword.setError(null);

            if (!newPassword.equals(confirmPassword)) {
                binding.inputConfirmPassword.setError(getString(R.string.auth_forgot_pass_error_mismatch));
                return;
            }
            binding.inputConfirmPassword.setError(null);

            // Mock Success -> Save password mock & return to sign in
            Snackbar.make(binding.getRoot(), R.string.auth_forgot_pass_mock_success, Snackbar.LENGTH_LONG).show();

            // Return to Sign In after delay
            new Handler(Looper.getMainLooper()).postDelayed(this::finish, 2000);
        });

        binding.etNewPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.inputNewPassword.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.etConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.inputConfirmPassword.setError(null);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
}
