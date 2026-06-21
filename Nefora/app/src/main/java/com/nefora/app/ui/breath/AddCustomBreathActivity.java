package com.nefora.app.ui.breath;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.res.Configuration;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.view.View;
import android.webkit.WebView;
import android.widget.SeekBar;
import android.widget.Toast;
import android.widget.EditText;

import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.CustomPatternRequest;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PatternResponse;
import com.nefora.app.databinding.ActivityAddCustomBreathBinding;
import com.nefora.app.ui.base.BaseActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCustomBreathActivity extends BaseActivity {

    private ActivityAddCustomBreathBinding binding;

    // Timings configurations (default Box Breathing)
    private int inhaleSec = 4;
    private int holdFullSec = 4;
    private int exhaleSec = 4;
    private int holdEmptySec = 4;

    // Edit mode parameters
    private boolean isEditMode = false;
    private long patternId = -1L;

    // Live preview variables
    private Handler previewHandler;
    private Runnable previewRunnable;
    private BreathingOrbView.State previewState = BreathingOrbView.State.INHALE;
    private long phaseStartTime = 0;
    private long phaseDurationMs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddCustomBreathBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnClose.setOnClickListener(v -> finish());

        // Read edit mode extras if any
        isEditMode = getIntent().getBooleanExtra("edit_mode", false);
        patternId = getIntent().getLongExtra("pattern_id", -1L);

        setupSliders();
        setupFormValidation();

        if (isEditMode) {
            binding.tvTitle.setText("Edit Breath Pattern");
            binding.btnSavePattern.setText("Update Pattern");
            String prefilledName = getIntent().getStringExtra("pattern_name");
            if (prefilledName != null) {
                binding.etCustomName.setText(prefilledName);
            }
            // Set slider values from incoming extras
            int prefilledInhale = getIntent().getIntExtra("inhale_seconds", 4);
            int prefilledHoldFull = getIntent().getIntExtra("hold_full_seconds", 0);
            int prefilledExhale = getIntent().getIntExtra("exhale_seconds", 4);
            int prefilledHoldEmpty = getIntent().getIntExtra("hold_empty_seconds", 0);

            binding.sbInhale.setProgress(prefilledInhale);
            binding.etInhaleVal.setText(String.valueOf(prefilledInhale));
            inhaleSec = prefilledInhale;

            binding.sbHoldFull.setProgress(prefilledHoldFull);
            binding.etHoldFullVal.setText(String.valueOf(prefilledHoldFull));
            holdFullSec = prefilledHoldFull;

            binding.sbExhale.setProgress(prefilledExhale);
            binding.etExhaleVal.setText(String.valueOf(prefilledExhale));
            exhaleSec = prefilledExhale;

            binding.sbHoldEmpty.setProgress(prefilledHoldEmpty);
            binding.etHoldEmptyVal.setText(String.valueOf(prefilledHoldEmpty));
            holdEmptySec = prefilledHoldEmpty;
        }

        startLivePreview();
        setupShaderBackground();
    }

    private interface ValueChangedListener {
        void onValueChanged(int newValue);
    }

    private void setupSeekBarAndEditText(SeekBar seekBar, EditText editText, int min, int max, int defaultVal, ValueChangedListener listener) {
        seekBar.setMax(max);
        seekBar.setProgress(defaultVal);
        editText.setText(String.valueOf(defaultVal));

        final boolean[] isUpdating = {false};

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int val = Math.max(min, progress);
                if (progress < min) {
                    sb.setProgress(min);
                }
                if (fromUser) {
                    isUpdating[0] = true;
                    editText.setText(String.valueOf(val));
                    isUpdating[0] = false;
                }
                listener.onValueChanged(val);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating[0]) return;
                String input = s.toString().trim();
                if (input.isEmpty()) return;
                try {
                    int val = Integer.parseInt(input);
                    if (val > max) {
                        val = max;
                        isUpdating[0] = true;
                        editText.setText(String.valueOf(max));
                        editText.setSelection(editText.getText().length());
                        isUpdating[0] = false;
                    }
                    if (val >= min) {
                        isUpdating[0] = true;
                        seekBar.setProgress(val);
                        isUpdating[0] = false;
                        listener.onValueChanged(val);
                    }
                } catch (NumberFormatException ignored) {}
            }
        });

        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String input = editText.getText().toString().trim();
                if (input.isEmpty()) {
                    editText.setText(String.valueOf(min));
                    seekBar.setProgress(min);
                    listener.onValueChanged(min);
                } else {
                    try {
                        int val = Integer.parseInt(input);
                        if (val < min) {
                            editText.setText(String.valueOf(min));
                            seekBar.setProgress(min);
                            listener.onValueChanged(min);
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        });
    }

    private void setupSliders() {
        // Inhale Setup (min = 1, max = 120)
        setupSeekBarAndEditText(binding.sbInhale, binding.etInhaleVal, 1, 120, 4, val -> {
            inhaleSec = val;
            resetLivePreview();
        });

        // Hold Full Setup (min = 0, max = 120)
        setupSeekBarAndEditText(binding.sbHoldFull, binding.etHoldFullVal, 0, 120, 4, val -> {
            holdFullSec = val;
            resetLivePreview();
        });

        // Exhale Setup (min = 1, max = 120)
        setupSeekBarAndEditText(binding.sbExhale, binding.etExhaleVal, 1, 120, 4, val -> {
            exhaleSec = val;
            resetLivePreview();
        });

        // Hold Empty Setup (min = 0, max = 120)
        setupSeekBarAndEditText(binding.sbHoldEmpty, binding.etHoldEmptyVal, 0, 120, 4, val -> {
            holdEmptySec = val;
            resetLivePreview();
        });
    }

    private void setupFormValidation() {
        binding.btnSavePattern.setOnClickListener(v -> savePattern());

        binding.etCustomName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSaveButtonState(s.toString().trim().length() > 0);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Initial check
        updateSaveButtonState(false);
    }

    private void updateSaveButtonState(boolean isValid) {
        if (isValid) {
            binding.btnSavePattern.setEnabled(true);
            binding.btnSavePattern.setAlpha(1.0f);
            
            // Start pulsing effect on valid button
            ScaleAnimation pulse = new ScaleAnimation(1.0f, 1.03f, 1.0f, 1.03f,
                    Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
            pulse.setDuration(1200);
            pulse.setRepeatCount(Animation.INFINITE);
            pulse.setRepeatMode(Animation.REVERSE);
            binding.btnSavePattern.startAnimation(pulse);
        } else {
            binding.btnSavePattern.setEnabled(false);
            binding.btnSavePattern.setAlpha(0.5f);
            binding.btnSavePattern.clearAnimation();
        }
    }

    private void startLivePreview() {
        previewHandler = new Handler(Looper.getMainLooper());
        phaseStartTime = System.currentTimeMillis();
        previewState = BreathingOrbView.State.INHALE;
        phaseDurationMs = inhaleSec * 1000L;

        previewRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - phaseStartTime;
                if (elapsed >= phaseDurationMs) {
                    // Move to next phase
                    moveToNextPreviewPhase();
                    elapsed = 0;
                }

                float progress = (float) elapsed / phaseDurationMs;
                progress = Math.max(0.0f, Math.min(1.0f, progress));

                // Update Orb view state
                binding.previewOrb.setState(previewState, progress);

                // Update overlaid indicators
                long remainingSeconds = (int) Math.ceil((phaseDurationMs - elapsed) / 1000.0);
                binding.tvPreviewCountdown.setText(String.valueOf(remainingSeconds));
                binding.tvPreviewPhase.setText(previewState.name().replace("_", " "));

                previewHandler.postDelayed(this, 30);
            }
        };
        previewHandler.post(previewRunnable);
    }

    private void moveToNextPreviewPhase() {
        phaseStartTime = System.currentTimeMillis();
        switch (previewState) {
            case INHALE:
                if (holdFullSec > 0) {
                    previewState = BreathingOrbView.State.HOLD_FULL;
                    phaseDurationMs = holdFullSec * 1000L;
                } else {
                    previewState = BreathingOrbView.State.EXHALE;
                    phaseDurationMs = exhaleSec * 1000L;
                }
                break;
            case HOLD_FULL:
                previewState = BreathingOrbView.State.EXHALE;
                phaseDurationMs = exhaleSec * 1000L;
                break;
            case EXHALE:
                if (holdEmptySec > 0) {
                    previewState = BreathingOrbView.State.HOLD_EMPTY;
                    phaseDurationMs = holdEmptySec * 1000L;
                } else {
                    previewState = BreathingOrbView.State.INHALE;
                    phaseDurationMs = inhaleSec * 1000L;
                }
                break;
            case HOLD_EMPTY:
                previewState = BreathingOrbView.State.INHALE;
                phaseDurationMs = inhaleSec * 1000L;
                break;
        }
    }

    private void resetLivePreview() {
        if (previewHandler != null && previewRunnable != null) {
            previewHandler.removeCallbacks(previewRunnable);
        }
        startLivePreview();
    }

    private void savePattern() {
        String name = binding.etCustomName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            return;
        }

        int finalInhale = inhaleSec;
        try {
            finalInhale = Integer.parseInt(binding.etInhaleVal.getText().toString().trim());
            if (finalInhale < 1) finalInhale = 1;
            if (finalInhale > 120) finalInhale = 120;
        } catch (Exception ignored) {}

        int finalHoldFull = holdFullSec;
        try {
            finalHoldFull = Integer.parseInt(binding.etHoldFullVal.getText().toString().trim());
            if (finalHoldFull < 0) finalHoldFull = 0;
            if (finalHoldFull > 120) finalHoldFull = 120;
        } catch (Exception ignored) {}

        int finalExhale = exhaleSec;
        try {
            finalExhale = Integer.parseInt(binding.etExhaleVal.getText().toString().trim());
            if (finalExhale < 1) finalExhale = 1;
            if (finalExhale > 120) finalExhale = 120;
        } catch (Exception ignored) {}

        int finalHoldEmpty = holdEmptySec;
        try {
            finalHoldEmpty = Integer.parseInt(binding.etHoldEmptyVal.getText().toString().trim());
            if (finalHoldEmpty < 0) finalHoldEmpty = 0;
            if (finalHoldEmpty > 120) finalHoldEmpty = 120;
        } catch (Exception ignored) {}

        // Selected background ambient sound tag
        String selectedAmbient = "NONE";
        if (binding.chipAmbientOcean.isChecked()) {
            selectedAmbient = "OCEAN";
        } else if (binding.chipAmbientDrone.isChecked()) {
            selectedAmbient = "DRONE";
        }

        CustomPatternRequest request = new CustomPatternRequest();
        request.setCustomName(name);
        request.setCustomSubtitle("Custom breathing pattern");
        request.setInhaleSeconds(finalInhale);
        request.setHoldFullSeconds(finalHoldFull);
        request.setExhaleSeconds(finalExhale);
        request.setHoldEmptySeconds(finalHoldEmpty);
        request.setTotalCycles(10);
        request.setDifficulty("BEGINNER");
        request.setFocusTag("FOCUS");
        request.setMetronomeEnabled(binding.switchMetronome.isChecked());
        request.setAudioGuidanceEnabled(binding.switchAudioGuidance.isChecked());

        binding.btnSavePattern.setEnabled(false);

        NeforaApiService apiService = ApiClient.getApiService(this);
        Call<PatternResponse> call;
        if (isEditMode) {
            call = apiService.updateBreathPattern(patternId, request);
        } else {
            call = apiService.createCustomBreathPattern(request);
        }

        call.enqueue(new Callback<PatternResponse>() {
            @Override
            public void onResponse(Call<PatternResponse> call, Response<PatternResponse> response) {
                if (response.isSuccessful()) {
                    String msg = isEditMode ? "Pattern updated successfully" : "Pattern saved successfully";
                    Toast.makeText(AddCustomBreathActivity.this, msg, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String msg = isEditMode ? "Failed to update pattern" : "Failed to save pattern";
                    Toast.makeText(AddCustomBreathActivity.this, msg, Toast.LENGTH_SHORT).show();
                    binding.btnSavePattern.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<PatternResponse> call, Throwable t) {
                Toast.makeText(AddCustomBreathActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.btnSavePattern.setEnabled(true);
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (previewHandler != null && previewRunnable != null) {
            previewHandler.removeCallbacks(previewRunnable);
        }
        super.onDestroy();
    }

    @android.annotation.SuppressLint("SetJavaScriptEnabled")
    private void setupShaderBackground() {
        binding.webShaderBackground.getSettings().setJavaScriptEnabled(true);
        binding.webShaderBackground.getSettings().setDomStorageEnabled(true);
        binding.webShaderBackground.setBackgroundColor(0); // transparent background before load
        binding.webShaderBackground.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        boolean isNight = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        binding.webShaderBackground.loadUrl("file:///android_asset/shader.html?theme=" + (isNight ? "dark" : "light"));
    }

    private static abstract class SimpleOnSeekBarChangeListener implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
    }
}
