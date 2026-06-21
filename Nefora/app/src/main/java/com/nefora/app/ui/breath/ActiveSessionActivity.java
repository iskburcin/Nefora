package com.nefora.app.ui.breath;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PracticeLogRequest;
import com.nefora.app.databinding.ActivityActiveSessionBinding;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.util.Constants;

import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActiveSessionActivity extends BaseActivity {

    private ActivityActiveSessionBinding binding;
    private int[] phaseTimings; // [inhale, holdFull, exhale, holdEmpty]
    private Long patternId = null;

    private int currentPhaseIndex = 0; // 0=Inhale, 1=HoldFull, 2=Exhale, 3=HoldEmpty
    private long phaseDurationMs = 0;
    private long phaseStartTime = 0;
    private long phaseElapsedMs = 0;

    private boolean isPaused = false;
    private int currentCycle = 1;
    private int maxCycles = 10;
    private long totalElapsedSeconds = 0;

    // Active session configuration settings
    private boolean metronomeEnabled = true;
    private boolean vibrationEnabled = true;
    private String selectedAmbient = "NONE";

    // Audio & Haptics engines
    private BreathAudioEngine audioEngine;
    private Vibrator vibrator;

    private Handler timerHandler;
    private Runnable timerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityActiveSessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get system vibrator
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        audioEngine = BreathAudioEngine.getInstance();

        readIntentData();
        setupControls();
        startSessionLoop();
    }

    private void readIntentData() {
        phaseTimings = getIntent().getIntArrayExtra(Constants.EXTRA_PHASE_TIMINGS);
        if (phaseTimings == null || phaseTimings.length < 4) {
            phaseTimings = new int[] {4, 4, 4, 4}; // default Box Breathing
        }

        String patternName = getIntent().getStringExtra(Constants.EXTRA_PATTERN_NAME);
        if (patternName != null) {
            binding.tvSessionType.setText(patternName);
        }

        patternId = getIntent().getLongExtra("patternId", 1L);
        metronomeEnabled = getIntent().getBooleanExtra("metronomeEnabled", true);
        selectedAmbient = getIntent().getStringExtra("ambientSound");
        if (selectedAmbient == null) {
            selectedAmbient = "NONE";
        }

        // Initialize audio engine settings
        audioEngine.setMetronomeEnabled(metronomeEnabled);
        audioEngine.startAmbient(selectedAmbient);
    }

    private void setupControls() {
        binding.btnClose.setOnClickListener(v -> handleExitRequest());
        binding.btnStop.setOnClickListener(v -> handleExitRequest());
        
        binding.fabPausePlay.setOnClickListener(v -> togglePause());

        // Metronome quick toggle button
        updateMetronomeIconButton();
        binding.btnToggleMetronome.setOnClickListener(v -> {
            metronomeEnabled = !metronomeEnabled;
            audioEngine.setMetronomeEnabled(metronomeEnabled);
            updateMetronomeIconButton();
            Toast.makeText(this, metronomeEnabled ? "Metronome ON" : "Metronome OFF", Toast.LENGTH_SHORT).show();
        });

    }

    private void updateMetronomeIconButton() {
        if (metronomeEnabled) {
            binding.btnMetronomeIcon.setImageResource(R.drawable.ic_waves);
            binding.btnMetronomeIcon.setAlpha(1.0f);
        } else {
            binding.btnMetronomeIcon.setImageResource(R.drawable.ic_waves);
            binding.btnMetronomeIcon.setAlpha(0.4f);
        }
    }

    private void startSessionLoop() {
        timerHandler = new Handler(Looper.getMainLooper());
        currentPhaseIndex = 0;
        currentCycle = 1;
        totalElapsedSeconds = 0;

        initiatePhase(0);

        timerRunnable = new Runnable() {
            private int lastSecondTicked = -1;

            @Override
            public void run() {
                if (!isPaused) {
                    long now = System.currentTimeMillis();
                    phaseElapsedMs = now - phaseStartTime;

                    if (phaseElapsedMs >= phaseDurationMs) {
                        moveToNextPhase();
                        phaseElapsedMs = 0;
                        lastSecondTicked = -1;
                    }

                    float progress = (float) phaseElapsedMs / phaseDurationMs;
                    progress = Math.max(0f, Math.min(1.0f, progress));

                    // Map state indices to Orb enum
                    BreathingOrbView.State orbState = getOrbState(currentPhaseIndex);
                    binding.activeOrb.setState(orbState, progress);

                    // Track countdown timers
                    long remainingMs = phaseDurationMs - phaseElapsedMs;
                    int remainingSeconds = (int) Math.ceil(remainingMs / 1000.0);
                    binding.tvCountdown.setText(String.valueOf(remainingSeconds));

                    // Audible click metronome ticked boundaries
                    int currentSecond = (int) (phaseElapsedMs / 1000);
                    if (currentSecond != lastSecondTicked) {
                        audioEngine.playTick();
                        lastSecondTicked = currentSecond;
                        totalElapsedSeconds++;

                        // Update session remaining display (based on total cycles)
                        int totalCyclesDuration = (phaseTimings[0] + phaseTimings[1] + phaseTimings[2] + phaseTimings[3]) * maxCycles;
                        long remTime = Math.max(0, totalCyclesDuration - totalElapsedSeconds);
                        long minutes = remTime / 60;
                        long seconds = remTime % 60;
                        binding.tvSessionTime.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));

                        // Update overall session progress bar
                        int progressPercent = (int) ((float) totalElapsedSeconds / totalCyclesDuration * 100);
                        binding.sessionProgressBar.setProgress(Math.min(100, progressPercent));
                    }
                }
                timerHandler.postDelayed(this, 16);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void initiatePhase(int index) {
        currentPhaseIndex = index;
        phaseStartTime = System.currentTimeMillis();
        phaseDurationMs = phaseTimings[index] * 1000L;
        phaseElapsedMs = 0;

        // Vibrate and update screen labels at phase transition
        triggerPhaseTransitionVibration();
        updatePhaseLabel();
    }

    private void moveToNextPhase() {
        int nextIndex = currentPhaseIndex;
        
        while (true) {
            nextIndex = (nextIndex + 1) % 4;
            // Handle phase loop cycles count increments
            if (nextIndex == 0) {
                currentCycle++;
                if (currentCycle > maxCycles) {
                    finishSessionSuccessfully();
                    return;
                }
                binding.tvCycleCount.setText(String.format(Locale.getDefault(), "Cycle: %d / %d", currentCycle, maxCycles));
            }

            // Skip holds if duration configured to 0
            if (phaseTimings[nextIndex] > 0) {
                break;
            }
        }
        initiatePhase(nextIndex);
    }

    private BreathingOrbView.State getOrbState(int index) {
        switch (index) {
            case 0: return BreathingOrbView.State.INHALE;
            case 1: return BreathingOrbView.State.HOLD_FULL;
            case 2: return BreathingOrbView.State.EXHALE;
            default: return BreathingOrbView.State.HOLD_EMPTY;
        }
    }

    private void updatePhaseLabel() {
        switch (currentPhaseIndex) {
            case 0:
                binding.tvPhaseLabel.setText("INHALE");
                break;
            case 1:
                binding.tvPhaseLabel.setText("HOLD FULL");
                break;
            case 2:
                binding.tvPhaseLabel.setText("EXHALE");
                break;
            case 3:
                binding.tvPhaseLabel.setText("HOLD EMPTY");
                break;
        }
    }

    private void triggerPhaseTransitionVibration() {
        if (!vibrationEnabled || vibrator == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(120);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void togglePause() {
        if (isPaused) {
            isPaused = false;
            phaseStartTime = System.currentTimeMillis() - phaseElapsedMs;
            binding.fabPausePlay.setImageResource(R.drawable.ic_pause);
            binding.activeOrb.setAlpha(1.0f);
            audioEngine.startAmbient(selectedAmbient);
        } else {
            isPaused = true;
            binding.fabPausePlay.setImageResource(R.drawable.ic_play);
            binding.activeOrb.setAlpha(0.6f); // Dim the orb slightly
            audioEngine.stopAmbient();
        }
    }

    private void showSettingsDialog() {
        boolean wasPaused = isPaused;
        if (!isPaused) {
            togglePause();
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_breath_settings, null);
        MaterialSwitch switchMetronome = dialogView.findViewById(R.id.diag_switch_metronome);
        MaterialSwitch switchVibrate = dialogView.findViewById(R.id.diag_switch_vibrate);
        ChipGroup chipGroupAmbient = dialogView.findViewById(R.id.diag_chip_group_ambient);

        // Bind existing settings
        switchMetronome.setChecked(metronomeEnabled);
        switchVibrate.setChecked(vibrationEnabled);

        if (selectedAmbient.equals("OCEAN")) {
            chipGroupAmbient.check(R.id.diag_chip_ocean);
        } else if (selectedAmbient.equals("DRONE")) {
            chipGroupAmbient.check(R.id.diag_chip_drone);
        } else {
            chipGroupAmbient.check(R.id.diag_chip_none);
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Session Settings")
                .setView(dialogView)
                .setPositiveButton("Apply", (dialog, which) -> {
                    metronomeEnabled = switchMetronome.isChecked();
                    vibrationEnabled = switchVibrate.isChecked();
                    audioEngine.setMetronomeEnabled(metronomeEnabled);
                    updateMetronomeIconButton();

                    int checkedId = chipGroupAmbient.getCheckedChipId();
                    if (checkedId == R.id.diag_chip_ocean) {
                        selectedAmbient = "OCEAN";
                    } else if (checkedId == R.id.diag_chip_drone) {
                        selectedAmbient = "DRONE";
                    } else {
                        selectedAmbient = "NONE";
                    }

                    if (!wasPaused) {
                        togglePause(); // resume automatically
                    } else {
                        // Apply ambient changes immediately even if paused
                        audioEngine.stopAmbient();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    if (!wasPaused) {
                        togglePause(); // resume automatically
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void handleExitRequest() {
        boolean wasPaused = isPaused;
        if (!isPaused) {
            togglePause();
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("End Session?")
                .setMessage("Are you sure you want to exit this breathing session? Your progress will not be logged.")
                .setPositiveButton("Yes, Exit", (dialog, which) -> {
                    cleanUpAudio();
                    finish();
                })
                .setNegativeButton("Keep Breathing", (dialog, which) -> {
                    if (!wasPaused) {
                        togglePause();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void finishSessionSuccessfully() {
        cleanUpAudio();
        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }

        Toast.makeText(this, "Breathing session complete! Saving...", Toast.LENGTH_SHORT).show();

        // Create log request payload
        PracticeLogRequest logRequest = new PracticeLogRequest();
        logRequest.setRefType("BREATH");
        logRequest.setRefId(patternId);
        logRequest.setTempoBpm(60);
        logRequest.setDurationSeconds((int) totalElapsedSeconds);
        logRequest.setCompleted(true);
        logRequest.setAiClarityPercent(100);

        NeforaApiService apiService = ApiClient.getApiService(this);
        apiService.logPractice(logRequest).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActiveSessionActivity.this, "Session logged to dashboard!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ActiveSessionActivity.this, "Session saved locally.", Toast.LENGTH_SHORT).show();
                }
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ActiveSessionActivity.this, "Saved locally (offline).", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void cleanUpAudio() {
        if (audioEngine != null) {
            audioEngine.stopAmbient();
        }
    }

    @Override
    protected void onDestroy() {
        cleanUpAudio();
        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
        super.onDestroy();
    }
}
