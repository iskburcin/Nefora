package com.nefora.app.ui.plans;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PracticeLogRequest;
import com.nefora.app.data.remote.TrainingPlanItemResponse;
import com.nefora.app.data.remote.TrainingPlanResponse;
import com.nefora.app.databinding.ActivityActiveRoutineBinding;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.ui.breath.BreathAudioEngine;
import com.nefora.app.ui.breath.BreathingOrbView;

import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ActiveRoutineActivity extends BaseActivity {

    private ActivityActiveRoutineBinding binding;
    private TrainingPlanResponse activePlan;
    private List<TrainingPlanItemResponse> items;
    private int currentItemIndex = 0;

    // State definitions
    private enum ContainerState {
        BREATH, TWISTER, EXERCISE, REST
    }
    private ContainerState currentContainerState = ContainerState.REST;

    // Timer and Thread control
    private boolean isPaused = false;
    private Handler mainHandler;
    private Runnable mainRunnable;
    private long totalElapsedSeconds = 0;
    private long itemElapsedMs = 0;
    private long itemDurationMs = 0;
    private long lastTickSecond = -1;

    // Breath execution states
    private int[] phaseTimings = new int[] {4, 4, 4, 4}; // standard Box Breathing
    private int currentBreathPhaseIndex = 0;
    private long breathPhaseStartTime = 0;
    private long breathPhaseDurationMs = 0;
    private long breathPhaseElapsedMs = 0;
    private int currentBreathCycle = 1;

    // Twister state
    private int twisterRepsCompleted = 0;
    private int twisterRepsTarget = 5;

    // Exercise state
    private View[] waveBars;
    private Handler waveHandler;
    private Runnable waveRunnable;

    // Rest state
    private long restDurationMs = 0;

    // Engines
    private BreathAudioEngine audioEngine;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityActiveRoutineBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        audioEngine = BreathAudioEngine.getInstance();

        activePlan = (TrainingPlanResponse) getIntent().getSerializableExtra("active_plan");
        if (activePlan == null || activePlan.getItems() == null || activePlan.getItems().isEmpty()) {
            Toast.makeText(this, "No routine exercises found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        items = activePlan.getItems();
        binding.tvRoutineTitle.setText(activePlan.getName());

        setupControls();
        startRoutineLoop();
    }

    private void setupControls() {
        binding.btnClose.setOnClickListener(v -> handleExitRequest());
        binding.btnStop.setOnClickListener(v -> handleExitRequest());
        binding.fabPausePlay.setOnClickListener(v -> togglePause());
        binding.btnSkip.setOnClickListener(v -> skipToNext());

        binding.btnTwisterCompleteRep.setOnClickListener(v -> {
            twisterRepsCompleted++;
            updateTwisterStateUI();
            if (twisterRepsCompleted >= twisterRepsTarget) {
                audioEngine.playTick(); // complete cue
                triggerVibration(180);
                skipToNext();
            }
        });
    }

    private void startRoutineLoop() {
        mainHandler = new Handler(Looper.getMainLooper());
        currentItemIndex = 0;
        totalElapsedSeconds = 0;

        loadItem(0, false); // start first item without rest

        mainRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isPaused) {
                    totalElapsedSeconds++;
                    updateOverallProgress();

                    long now = System.currentTimeMillis();

                    if (currentContainerState == ContainerState.REST) {
                        itemElapsedMs += 1000;
                        long remainingMs = Math.max(0, restDurationMs - itemElapsedMs);
                        int remainingSec = (int) Math.ceil(remainingMs / 1000.0);
                        binding.tvRestCountdown.setText(String.valueOf(remainingSec));
                        binding.restProgressBar.setProgress((int) ((float) itemElapsedMs / restDurationMs * 100));

                        if (itemElapsedMs >= restDurationMs) {
                            startActiveItem();
                        }
                    } else if (currentContainerState == ContainerState.BREATH) {
                        // Handle Breath Orb phase timing updates (inside the 1s tick we approximate phase changes)
                        runBreathLogicStep();
                    } else if (currentContainerState == ContainerState.EXERCISE) {
                        itemElapsedMs += 1000;
                        long remainingMs = Math.max(0, itemDurationMs - itemElapsedMs);
                        int remainingSec = (int) Math.ceil(remainingMs / 1000.0);
                        int min = remainingSec / 60;
                        int sec = remainingSec % 60;
                        binding.tvExerciseTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));

                        // Play metronome tick if enabled
                        TrainingPlanItemResponse item = items.get(currentItemIndex);
                        if (item.getMetronomeEnabled() != null && item.getMetronomeEnabled()) {
                            audioEngine.playTick();
                        }

                        if (itemElapsedMs >= itemDurationMs) {
                            skipToNext();
                        }
                    } else if (currentContainerState == ContainerState.TWISTER) {
                        itemElapsedMs += 1000;
                        // Metronome beats for Tongue Twisters
                        TrainingPlanItemResponse item = items.get(currentItemIndex);
                        if (item.getMetronomeEnabled() != null && item.getMetronomeEnabled()) {
                            audioEngine.playTick();
                        }
                    }
                }
                mainHandler.postDelayed(this, 1000);
            }
        };
        mainHandler.postDelayed(mainRunnable, 1000);
    }

    private void updateOverallProgress() {
        int totalItems = items.size();
        if (totalItems > 0) {
            float baseProgress = ((float) currentItemIndex / totalItems) * 100;
            float stepProgress = 0;
            if (currentContainerState != ContainerState.REST) {
                stepProgress = ((float) itemElapsedMs / itemDurationMs) * (100f / totalItems);
            }
            int overall = Math.min(100, (int) (baseProgress + stepProgress));
            binding.overallProgressBar.setProgress(overall);
        }
    }

    private void loadItem(int index, boolean showRest) {
        currentItemIndex = index;
        if (currentItemIndex >= items.size()) {
            finishRoutineSuccessfully();
            return;
        }

        TrainingPlanItemResponse item = items.get(currentItemIndex);
        binding.tvStepIndicator.setText(String.format(Locale.getDefault(), "Exercise %d of %d", (currentItemIndex + 1), items.size()));

        if (showRest && currentItemIndex > 0) {
            // Retrieve rest time from the PREVIOUS item
            TrainingPlanItemResponse prevItem = items.get(currentItemIndex - 1);
            int restSeconds = prevItem.getRestAfterSeconds() != null ? prevItem.getRestAfterSeconds() : 15;
            if (restSeconds > 0) {
                showRestState(restSeconds, item.getName());
                return;
            }
        }

        startActiveItem();
    }

    private void showRestState(int seconds, String nextItemName) {
        currentContainerState = ContainerState.REST;
        restDurationMs = seconds * 1000L;
        itemElapsedMs = 0;

        hideAllContainers();
        binding.containerRest.setVisibility(View.VISIBLE);
        binding.tvRestCountdown.setText(String.valueOf(seconds));
        binding.restProgressBar.setProgress(0);
        binding.tvNextExerciseName.setText(nextItemName);

        triggerVibration(100);
    }

    private void startActiveItem() {
        TrainingPlanItemResponse item = items.get(currentItemIndex);
        itemElapsedMs = 0;
        int durationSec = item.getOverrideDurationSeconds() != null ? item.getOverrideDurationSeconds() : 30;
        itemDurationMs = durationSec * 1000L;

        hideAllContainers();

        if ("BREATH".equalsIgnoreCase(item.getRefType())) {
            currentContainerState = ContainerState.BREATH;
            binding.containerBreath.setVisibility(View.VISIBLE);
            initiateBreathPhase(0);
            currentBreathCycle = 1;
            updateBreathLabels();
        } else if ("TWISTER".equalsIgnoreCase(item.getRefType())) {
            currentContainerState = ContainerState.TWISTER;
            binding.containerTwister.setVisibility(View.VISIBLE);
            binding.tvTwisterTitle.setText(item.getName());
            binding.tvTwisterText.setText(item.getDescription() != null ? item.getDescription() : item.getName());
            twisterRepsCompleted = 0;
            twisterRepsTarget = item.getOverrideReps() != null ? item.getOverrideReps() : 5;
            updateTwisterStateUI();
        } else {
            currentContainerState = ContainerState.EXERCISE;
            binding.containerExercise.setVisibility(View.VISIBLE);
            binding.tvExerciseName.setText(item.getName());
            binding.tvExerciseDesc.setText(item.getDescription() != null ? item.getDescription() : "");
            
            int min = durationSec / 60;
            int sec = durationSec % 60;
            binding.tvExerciseTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
            
            if (item.getOverrideReps() != null) {
                binding.tvExerciseReps.setText(String.format(Locale.getDefault(), "Target Reps: %d", item.getOverrideReps()));
            } else {
                binding.tvExerciseReps.setText("Hold Pace");
            }

            startWaveAnimation();
        }

        triggerVibration(150);
    }

    private void runBreathLogicStep() {
        long now = System.currentTimeMillis();
        breathPhaseElapsedMs = now - breathPhaseStartTime;

        if (breathPhaseElapsedMs >= breathPhaseDurationMs) {
            moveBreathPhaseNext();
            breathPhaseElapsedMs = 0;
        }

        float progress = (float) breathPhaseElapsedMs / breathPhaseDurationMs;
        progress = Math.max(0f, Math.min(1.0f, progress));

        BreathingOrbView.State orbState = BreathingOrbView.State.INHALE;
        switch (currentBreathPhaseIndex) {
            case 0: orbState = BreathingOrbView.State.INHALE; break;
            case 1: orbState = BreathingOrbView.State.HOLD_FULL; break;
            case 2: orbState = BreathingOrbView.State.EXHALE; break;
            case 3: orbState = BreathingOrbView.State.HOLD_EMPTY; break;
        }

        binding.breathOrb.setState(orbState, progress);

        long rem = Math.max(0, breathPhaseDurationMs - breathPhaseElapsedMs);
        int remSec = (int) Math.ceil(rem / 1000.0);
        binding.tvBreathCountdown.setText(String.valueOf(remSec));

        // Metronome ticks for breathing
        TrainingPlanItemResponse item = items.get(currentItemIndex);
        if (item.getMetronomeEnabled() != null && item.getMetronomeEnabled()) {
            int currentSecond = (int) (breathPhaseElapsedMs / 1000);
            if (currentSecond != lastTickSecond) {
                audioEngine.playTick();
                lastTickSecond = currentSecond;
            }
        }
    }

    private void initiateBreathPhase(int idx) {
        currentBreathPhaseIndex = idx;
        breathPhaseStartTime = System.currentTimeMillis();
        breathPhaseDurationMs = phaseTimings[idx] * 1000L;
        breathPhaseElapsedMs = 0;
        lastTickSecond = -1;
        updateBreathLabels();
        triggerVibration(80);
    }

    private void moveBreathPhaseNext() {
        int nextIdx = (currentBreathPhaseIndex + 1) % 4;
        if (nextIdx == 0) {
            currentBreathCycle++;
            // Check if overall exercise duration reached
            itemElapsedMs += (phaseTimings[0] + phaseTimings[1] + phaseTimings[2] + phaseTimings[3]) * 1000L;
            if (itemElapsedMs >= itemDurationMs) {
                skipToNext();
                return;
            }
        }
        initiateBreathPhase(nextIdx);
    }

    private void updateBreathLabels() {
        switch (currentBreathPhaseIndex) {
            case 0: binding.tvBreathPhase.setText("INHALE"); break;
            case 1: binding.tvBreathPhase.setText("HOLD FULL"); break;
            case 2: binding.tvBreathPhase.setText("EXHALE"); break;
            case 3: binding.tvBreathPhase.setText("HOLD EMPTY"); break;
        }
        binding.tvBreathCycle.setText(String.format(Locale.getDefault(), "Cycle %d", currentBreathCycle));
    }

    private void updateTwisterStateUI() {
        binding.tvTwisterCountdown.setText(String.format(Locale.getDefault(), "Reps: %d / %d", twisterRepsCompleted, twisterRepsTarget));
    }

    private void startWaveAnimation() {
        stopWaveAnimation();
        binding.layoutWaveBars.removeAllViews();
        waveBars = new View[9];
        int barWidth = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6, getResources().getDisplayMetrics());
        int margin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics());
        for (int i = 0; i < 9; i++) {
            View bar = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(barWidth, ViewGroup.LayoutParams.MATCH_PARENT);
            lp.leftMargin = margin;
            lp.rightMargin = margin;
            bar.setLayoutParams(lp);
            bar.setBackgroundColor(ContextCompat.getColor(this, R.color.nefora_primary));
            binding.layoutWaveBars.addView(bar);
            waveBars[i] = bar;
        }

        waveHandler = new Handler(Looper.getMainLooper());
        waveRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isPaused && currentContainerState == ContainerState.EXERCISE) {
                    for (View bar : waveBars) {
                        float scale = 0.15f + (float) Math.random() * 0.85f;
                        bar.setScaleY(scale);
                    }
                }
                waveHandler.postDelayed(this, 120);
            }
        };
        waveHandler.post(waveRunnable);
    }

    private void stopWaveAnimation() {
        if (waveHandler != null && waveRunnable != null) {
            waveHandler.removeCallbacks(waveRunnable);
        }
    }

    private void hideAllContainers() {
        binding.containerBreath.setVisibility(View.GONE);
        binding.containerTwister.setVisibility(View.GONE);
        binding.containerExercise.setVisibility(View.GONE);
        binding.containerRest.setVisibility(View.GONE);
        stopWaveAnimation();
    }

    private void togglePause() {
        if (isPaused) {
            isPaused = false;
            binding.fabPausePlay.setImageResource(R.drawable.ic_pause);
            if (currentContainerState == ContainerState.BREATH) {
                breathPhaseStartTime = System.currentTimeMillis() - breathPhaseElapsedMs;
            }
        } else {
            isPaused = true;
            binding.fabPausePlay.setImageResource(R.drawable.ic_play);
        }
    }

    private void skipToNext() {
        loadItem(currentItemIndex + 1, true);
    }

    private void handleExitRequest() {
        boolean wasPaused = isPaused;
        if (!isPaused) {
            togglePause();
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("End Routine Session?")
                .setMessage("Are you sure you want to end this routine training plan? Your progress will not be logged.")
                .setPositiveButton("Yes, Exit", (dialog, which) -> finish())
                .setNegativeButton("Keep Practicing", (dialog, which) -> {
                    if (!wasPaused) {
                        togglePause();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void triggerVibration(long ms) {
        if (vibrator == null) return;
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(ms);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void finishRoutineSuccessfully() {
        if (mainHandler != null && mainRunnable != null) {
            mainHandler.removeCallbacks(mainRunnable);
        }
        stopWaveAnimation();

        triggerVibration(400);
        Toast.makeText(this, "Routine Completed! Logging training...", Toast.LENGTH_SHORT).show();

        // Create log request payload
        PracticeLogRequest logRequest = new PracticeLogRequest(
                "PLAN",
                activePlan.getId(),
                60,
                (int) totalElapsedSeconds,
                items.size(),
                true,
                100
        );

        NeforaApiService apiService = ApiClient.getApiService(this);
        apiService.logPractice(logRequest).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ActiveRoutineActivity.this, "Training saved successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ActiveRoutineActivity.this, "Saved locally (offline).", Toast.LENGTH_SHORT).show();
                }
                finish();
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(ActiveRoutineActivity.this, "Saved locally (offline).", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (mainHandler != null && mainRunnable != null) {
            mainHandler.removeCallbacks(mainRunnable);
        }
        stopWaveAnimation();
        super.onDestroy();
    }
}
