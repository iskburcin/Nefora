package com.nefora.app.ui.exercise;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.TwisterResponse;
import com.nefora.app.databinding.ActivityAddCustomTwisterBinding;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.util.LocaleHelper;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCustomTwisterActivity extends BaseActivity {

    private ActivityAddCustomTwisterBinding binding;
    private String selectedDifficulty = "Beginner";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddCustomTwisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Header close button
        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnCancel.setOnClickListener(v -> finish());

        // Language indicator based on locale
        String currentLang = LocaleHelper.getPersistedLanguage(this);
        String langLabel = currentLang.equalsIgnoreCase("tr") ? "Turkish" : "English";
        binding.tvActiveLanguage.setText("Target Language: " + langLabel);

        // Difficulty Chips selection listener
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedDifficulty = chip.getText().toString();
                }
            }
        });

        // Save Button listener
        binding.btnSave.setOnClickListener(v -> saveCustomTwister());
    }

    private void saveCustomTwister() {
        String text = binding.etTwisterText.getText().toString().trim();
        String targetLetters = binding.etTargetSound.getText().toString().trim();
        String languageCode = LocaleHelper.getPersistedLanguage(this);

        if (text.isEmpty()) {
            binding.etTwisterText.setError("Text is required");
            binding.etTwisterText.requestFocus();
            return;
        }

        // Prepare request object
        TwisterResponse twisterRequest = new TwisterResponse();
        twisterRequest.setText(text);
        twisterRequest.setDifficulty(selectedDifficulty.toUpperCase());
        twisterRequest.setTargetLetters(targetLetters.isEmpty() ? null : targetLetters);
        twisterRequest.setLanguage(languageCode);
        twisterRequest.setEstimatedDurationSeconds(60);

        // Disable save button to avoid duplicate submits
        binding.btnSave.setEnabled(false);

        NeforaApiService apiService = ApiClient.getApiService(this);
        apiService.createTwister(twisterRequest).enqueue(new Callback<TwisterResponse>() {
            @Override
            public void onResponse(Call<TwisterResponse> call, Response<TwisterResponse> response) {
                binding.btnSave.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(AddCustomTwisterActivity.this, "Tongue twister added successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String errorMsg = "Failed to add twister. Error: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (IOException ignored) {}
                    Toast.makeText(AddCustomTwisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<TwisterResponse> call, Throwable t) {
                binding.btnSave.setEnabled(true);
                Toast.makeText(AddCustomTwisterActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
