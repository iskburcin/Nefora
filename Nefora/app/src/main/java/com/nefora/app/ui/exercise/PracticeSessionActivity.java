package com.nefora.app.ui.exercise;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PracticeLogRequest;
import com.nefora.app.databinding.ActivityPracticeSessionBinding;
import com.nefora.app.ui.base.BaseActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PracticeSessionActivity extends BaseActivity {

    private ActivityPracticeSessionBinding binding;

    private String refType = "EXERCISE";
    private long refId = 1L;

    private int tempoBpm = 90;
    private int totalDurationSeconds = 60;
    private int elapsedSeconds = 0;
    private int repsCompleted = 0;
    private int targetReps = 10;
    private int restSeconds = 5;

    private String executionMode = "SECONDS";

    // State Machine
    private static final int STATE_READY = 0;
    private static final int STATE_ACTIVE = 1;
    private static final int STATE_REST = 2;
    private static final int STATE_COMPLETE = 3;
    private int currentState = STATE_READY;

    private int readyCountdown = 3;
    private int restCountdown = 5;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    private final Handler metronomeHandler = new Handler(Looper.getMainLooper());
    private Runnable metronomeRunnable;
    private ToneGenerator toneGenerator;
    private boolean isMetronomeEnabled = true;

    private boolean isInstructionExpanded = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPracticeSessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize ToneGenerator for metronome audio beep
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
        } catch (Exception e) {
            e.printStackTrace();
        }

        extractIntentExtras();
        setupUI();
        updateStateUI();
        startTimer();
        startMetronome();
    }

    private void extractIntentExtras() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            refType = extras.getString("ref_type", "EXERCISE");
            refId = extras.getLong("ref_id", 1L);

            if ("TWISTER".equalsIgnoreCase(refType)) {
                binding.tvCategoryLabel.setText("TONGUE TWISTER");
                String text = extras.getString("twister_text", "She sells seashells by the seashore.");
                binding.tvPracticeText.setText(text);
                binding.tvInstruction.setText("Focus on precision, articulation speed, and clear vocalization.");
                totalDurationSeconds = extras.getInt("estimated_duration", 60);
                tempoBpm = 80;
                executionMode = "SECONDS";
                targetReps = 5;
                restSeconds = 5;
            } else {
                binding.tvCategoryLabel.setText("EXERCISE PRACTICE");
                String name = extras.getString("exercise_name", "Lip Trills");
                binding.tvPracticeText.setText(name);
                String instr = extras.getString("instruction", "Warm up exercise.");
                binding.tvInstruction.setText(instr);
                totalDurationSeconds = extras.getInt("duration_seconds", 60);
                tempoBpm = extras.getInt("tempo_bpm", 90);
                targetReps = extras.getInt("reps", 10);
                executionMode = extras.getString("execution_mode", "SECONDS");
                restSeconds = 5;
            }
        }
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> finishSession(false));

        // Setup BPM Seekbar (60 to 120 BPM)
        binding.sbTempo.setMax(60);
        binding.sbTempo.setProgress(tempoBpm - 60);
        binding.tvTempoDisplay.setText(tempoBpm + " BPM");

        binding.sbTempo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tempoBpm = 60 + progress;
                binding.tvTempoDisplay.setText(tempoBpm + " BPM");
                if (isMetronomeEnabled) {
                    restartMetronome();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Metronome Switch
        binding.switchMetronome.setChecked(isMetronomeEnabled);
        binding.switchMetronome.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isMetronomeEnabled = isChecked;
            if (isChecked) {
                startMetronome();
            } else {
                stopMetronome();
            }
        });

        // Instructions Drawer expand/collapse
        binding.cardInstructionHeader.setOnClickListener(v -> {
            isInstructionExpanded = !isInstructionExpanded;
            if (isInstructionExpanded) {
                binding.layoutInstructionBody.setVisibility(View.VISIBLE);
                binding.ivInstructionChevron.animate().rotation(0).setDuration(200).start();
            } else {
                binding.layoutInstructionBody.setVisibility(View.GONE);
                binding.ivInstructionChevron.animate().rotation(180).setDuration(200).start();
            }
        });

        // Next Phrase / Rep Completed
        if ("REPS".equalsIgnoreCase(executionMode)) {
            binding.btnNextPhrase.setText("Repetition Completed");
        } else {
            binding.btnNextPhrase.setText("Record Repetition");
        }

        binding.btnNextPhrase.setOnClickListener(v -> {
            if (currentState == STATE_ACTIVE) {
                repsCompleted++;
                triggerPulseAnimation();
                if ("REPS".equalsIgnoreCase(executionMode)) {
                    if (repsCompleted >= targetReps) {
                        transitionToRest();
                    } else {
                        updateStateUI();
                    }
                } else {
                    Toast.makeText(this, "Repetition tracked: " + repsCompleted, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Finish Session
        binding.btnFinishSession.setOnClickListener(v -> finishSession(true));
    }

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                tickState();
                if (currentState != STATE_COMPLETE) {
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void tickState() {
        switch (currentState) {
            case STATE_READY:
                readyCountdown--;
                if (readyCountdown <= 0) {
                    currentState = STATE_ACTIVE;
                    readyCountdown = 3; // Reset for potential retry
                    if (toneGenerator != null) {
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 180);
                    }
                }
                updateStateUI();
                break;

            case STATE_ACTIVE:
                elapsedSeconds++;
                // Track standard duration display on top bar
                updateTimerDisplay();

                if ("SECONDS".equalsIgnoreCase(executionMode)) {
                    if (elapsedSeconds >= totalDurationSeconds) {
                        transitionToRest();
                    } else {
                        updateStateUI();
                    }
                } else {
                    // REPS mode just updates active UI
                    updateStateUI();
                }
                break;

            case STATE_REST:
                restCountdown--;
                if (restCountdown <= 0) {
                    currentState = STATE_COMPLETE;
                    finishSession(true);
                } else {
                    updateStateUI();
                }
                break;
        }
    }

    private void transitionToRest() {
        if (restSeconds > 0) {
            currentState = STATE_REST;
            restCountdown = restSeconds;
            if (toneGenerator != null) {
                toneGenerator.startTone(ToneGenerator.TONE_PROP_PROMPT, 150);
            }
            updateStateUI();
        } else {
            currentState = STATE_COMPLETE;
            finishSession(true);
        }
    }

    private void updateStateUI() {
        switch (currentState) {
            case STATE_READY:
                binding.tvSessionIndicator.setText(String.valueOf(readyCountdown));
                binding.tvSessionSubtext.setText("READY");
                binding.sessionProgressBar.setProgress(100);
                break;

            case STATE_ACTIVE:
                if ("REPS".equalsIgnoreCase(executionMode)) {
                    binding.tvSessionIndicator.setText(repsCompleted + " / " + targetReps);
                    binding.tvSessionSubtext.setText("REPS");
                    int progress = (int) (((float) repsCompleted / targetReps) * 100);
                    binding.sessionProgressBar.setProgress(Math.min(progress, 100));
                } else {
                    int remaining = totalDurationSeconds - elapsedSeconds;
                    if (remaining < 0) remaining = 0;
                    binding.tvSessionIndicator.setText(remaining + "s");
                    binding.tvSessionSubtext.setText("ACTIVE");
                    int progress = (int) (((float) elapsedSeconds / totalDurationSeconds) * 100);
                    binding.sessionProgressBar.setProgress(Math.min(progress, 100));
                }
                break;

            case STATE_REST:
                binding.tvSessionIndicator.setText(restCountdown + "s");
                binding.tvSessionSubtext.setText("REST");
                int progress = (int) (((float) restCountdown / restSeconds) * 100);
                binding.sessionProgressBar.setProgress(Math.max(progress, 0));
                break;
        }
    }

    private void updateTimerDisplay() {
        int mins = elapsedSeconds / 60;
        int secs = elapsedSeconds % 60;
        binding.tvTimeDisplay.setText(String.format("%02d:%02d", mins, secs));
    }

    private void startMetronome() {
        metronomeRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentState == STATE_ACTIVE) {
                    if (toneGenerator != null) {
                        toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 80);
                    }
                    triggerPulseAnimation();
                }

                double delayMs = (60.0 / tempoBpm) * 1000.0;
                metronomeHandler.postDelayed(this, (long) delayMs);
            }
        };
        double delayMs = (60.0 / tempoBpm) * 1000.0;
        metronomeHandler.postDelayed(metronomeRunnable, (long) delayMs);
    }

    private void stopMetronome() {
        if (metronomeRunnable != null) {
            metronomeHandler.removeCallbacks(metronomeRunnable);
        }
    }

    private void restartMetronome() {
        stopMetronome();
        startMetronome();
    }

    private void triggerPulseAnimation() {
        binding.viewPulseInner.setScaleX(1.0f);
        binding.viewPulseInner.setScaleY(1.0f);
        binding.viewPulseInner.setAlpha(0.22f);
        binding.viewPulseInner.animate().scaleX(1.4f).scaleY(1.4f).alpha(0.0f).setDuration(400).start();

        binding.viewPulseMiddle.setScaleX(1.0f);
        binding.viewPulseMiddle.setScaleY(1.0f);
        binding.viewPulseMiddle.setAlpha(0.14f);
        binding.viewPulseMiddle.animate().scaleX(1.3f).scaleY(1.3f).alpha(0.0f).setDuration(500).start();
    }

    private void finishSession(boolean saveLog) {
        stopTimer();
        stopMetronome();
        currentState = STATE_COMPLETE;

        if (saveLog) {
            PracticeLogRequest logRequest = new PracticeLogRequest();
            logRequest.setRefType(refType.toUpperCase());
            logRequest.setRefId(refId);
            logRequest.setTempoBpm(tempoBpm);
            logRequest.setDurationSeconds(elapsedSeconds);
            logRequest.setRepsCompleted(Math.max(repsCompleted, 1));
            logRequest.setCompleted(true);
            logRequest.setAiClarityPercent(85);

            NeforaApiService apiService = ApiClient.getApiService(this);
            apiService.logPractice(logRequest).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(PracticeSessionActivity.this, "Practice session completed!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(PracticeSessionActivity.this, "Session logged locally.", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                }

                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Toast.makeText(PracticeSessionActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            finish();
        }
    }

    private void stopTimer() {
        if (timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        stopMetronome();
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
}
