package com.nefora.app.ui.articulation;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;

import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PracticeLogRequest;
import com.nefora.app.databinding.ActivityArticulationPracticeBinding;
import com.nefora.app.ui.base.BaseActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArticulationPracticeActivity extends BaseActivity {

    private ActivityArticulationPracticeBinding binding;

    // Intent extras
    private long exerciseId = 0L;
    private String exerciseName = "Articulation";
    private String phonemePattern = "sa · se · sı · si";
    private String instructionText = "";
    private int targetReps = 10;
    private int durationSeconds = 60;
    private int tempoBpm = 80;

    // Session state machine
    private static final int STATE_READY    = 0;
    private static final int STATE_ACTIVE   = 1;
    private static final int STATE_PAUSED   = 2;
    private static final int STATE_COMPLETE = 3;
    private int state = STATE_READY;

    // Timers
    private int readyCountdown = 3;
    private int elapsedSeconds = 0;
    private int repsCompleted  = 0;

    private final Handler timerHandler     = new Handler(Looper.getMainLooper());
    private final Handler metronomeHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Runnable metronomeRunnable;

    private ToneGenerator toneGenerator;
    private boolean metronomeEnabled = true;
    private boolean instructionExpanded = true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityArticulationPracticeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        try { toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 60); }
        catch (Exception ignored) {}

        extractExtras();
        setupUI();
        updateStateUI();
        startTimer();
        startMetronome();
    }

    // ── Intent extraction ──────────────────────────────────────────────────

    private void extractExtras() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            exerciseId      = b.getLong("exercise_id", 0L);
            exerciseName    = b.getString("exercise_name", "Articulation");
            phonemePattern  = b.getString("phoneme_pattern", "sa · se · sı · si");
            instructionText = b.getString("instruction", "");
            targetReps      = b.getInt("reps", 10);
            durationSeconds = b.getInt("duration_sec", 60);
            tempoBpm        = b.getInt("tempo_bpm", 80);
        }
    }

    // ── UI Setup ───────────────────────────────────────────────────────────

    private void setupUI() {
        binding.tvArticExerciseTitle.setText(exerciseName);
        binding.tvArticPhonemeSequence.setText(phonemePattern);
        binding.tvArticInstruction.setText(instructionText.isEmpty()
                ? "Focus on clarity and consistent rhythm. Match each syllable to a metronome beat."
                : instructionText);

        // BPM label + speed slider (40–200 BPM, default tempoBpm)
        binding.tvArticBpmLabel.setText(tempoBpm + " BPM");
        binding.sbArticSpeed.setMax(160); // 40..200
        binding.sbArticSpeed.setProgress(tempoBpm - 40);
        binding.viewTempoBar.setBpm(tempoBpm);

        binding.sbArticSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                tempoBpm = 40 + progress;
                binding.tvArticBpmLabel.setText(tempoBpm + " BPM");
                binding.viewTempoBar.setBpm(tempoBpm);
                if (metronomeEnabled) restartMetronome();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        // Metronome switch
        binding.switchArticMetronome.setChecked(true);
        binding.switchArticMetronome.setOnCheckedChangeListener((btn, checked) -> {
            metronomeEnabled = checked;
            if (checked) startMetronome(); else stopMetronome();
        });

        // Instruction collapse
        binding.headerArticInstruction.setOnClickListener(v -> {
            instructionExpanded = !instructionExpanded;
            binding.bodyArticInstruction.setVisibility(instructionExpanded ? View.VISIBLE : View.GONE);
            binding.ivArticInstrChevron.setRotation(instructionExpanded ? 0f : 180f);
        });

        // Back button
        binding.btnArticBack.setOnClickListener(v -> confirmExit());

        // Pause / Resume
        binding.fabArticPause.setOnClickListener(v -> {
            if (state == STATE_ACTIVE) pauseSession();
            else if (state == STATE_PAUSED) resumeSession();
        });

        // Finish
        binding.btnArticFinish.setOnClickListener(v -> finishSession());
    }

    // ── State machine ──────────────────────────────────────────────────────

    private void updateStateUI() {
        switch (state) {
            case STATE_READY:
                binding.cardStateOverlay.setVisibility(View.VISIBLE);
                binding.tvArticStateCounter.setText(String.valueOf(readyCountdown));
                binding.tvArticStateLabel.setText("GET READY");
                binding.fabArticPause.setIconResource(R.drawable.ic_pause);
                binding.fabArticPause.setText("Pause");
                break;
            case STATE_ACTIVE:
                binding.cardStateOverlay.setVisibility(View.GONE);
                binding.fabArticPause.setIconResource(R.drawable.ic_pause);
                binding.fabArticPause.setText("Pause");
                updateRepUI();
                break;
            case STATE_PAUSED:
                binding.cardStateOverlay.setVisibility(View.VISIBLE);
                binding.tvArticStateCounter.setText("⏸");
                binding.tvArticStateLabel.setText("PAUSED");
                binding.fabArticPause.setIconResource(R.drawable.ic_play);
                binding.fabArticPause.setText("Resume");
                break;
            case STATE_COMPLETE:
                binding.cardStateOverlay.setVisibility(View.VISIBLE);
                binding.tvArticStateCounter.setText("✓");
                binding.tvArticStateLabel.setText("COMPLETE");
                break;
        }
    }

    private void updateRepUI() {
        binding.tvArticRepLabel.setText("Rep " + repsCompleted + " / " + targetReps);
        int pct = targetReps > 0 ? (repsCompleted * 100 / targetReps) : 0;
        binding.progressArticReps.setProgress(pct);
    }

    // ── Timer ──────────────────────────────────────────────────────────────

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (state == STATE_READY) {
                    readyCountdown--;
                    if (readyCountdown < 0) {
                        state = STATE_ACTIVE;
                        updateStateUI();
                    } else {
                        binding.tvArticStateCounter.setText(String.valueOf(readyCountdown + 1));
                    }
                } else if (state == STATE_ACTIVE) {
                    elapsedSeconds++;
                    updateElapsed();

                    // Advance rep every (durationSeconds / targetReps) seconds
                    int secPerRep = targetReps > 0 ? Math.max(1, durationSeconds / targetReps) : durationSeconds;
                    if (elapsedSeconds % secPerRep == 0 && repsCompleted < targetReps) {
                        repsCompleted++;
                        updateRepUI();
                        if (repsCompleted >= targetReps) {
                            state = STATE_COMPLETE;
                            updateStateUI();
                            stopMetronome();
                            showCompletionSheet();
                            return;
                        }
                    }
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void updateElapsed() {
        int m = elapsedSeconds / 60;
        int s = elapsedSeconds % 60;
        binding.tvArticElapsed.setText(String.format("%02d:%02d", m, s));
    }

    private void pauseSession() {
        state = STATE_PAUSED;
        stopMetronome();
        binding.viewTempoBar.stopAnimation();
        updateStateUI();
    }

    private void resumeSession() {
        state = STATE_ACTIVE;
        if (metronomeEnabled) startMetronome();
        binding.viewTempoBar.startAnimation();
        updateStateUI();
    }

    // ── Metronome ──────────────────────────────────────────────────────────

    private void startMetronome() {
        stopMetronome();
        long interval = 60_000L / tempoBpm;
        metronomeRunnable = new Runnable() {
            @Override public void run() {
                if (state == STATE_ACTIVE && toneGenerator != null) {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 60);
                }
                metronomeHandler.postDelayed(this, interval);
            }
        };
        metronomeHandler.postDelayed(metronomeRunnable, interval);
    }

    private void stopMetronome() {
        if (metronomeRunnable != null) metronomeHandler.removeCallbacks(metronomeRunnable);
    }

    private void restartMetronome() {
        stopMetronome();
        startMetronome();
    }

    // ── Session end ────────────────────────────────────────────────────────

    private void finishSession() {
        state = STATE_COMPLETE;
        stopMetronome();
        binding.viewTempoBar.stopAnimation();
        logPractice();
        showCompletionSheet();
    }

    private void showCompletionSheet() {
        int m = elapsedSeconds / 60;
        int s = elapsedSeconds % 60;
        String time = String.format("%02d:%02d", m, s);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Session Complete 🎉")
                .setMessage("Duration: " + time + "\nReps completed: " + repsCompleted + " / " + targetReps
                        + "\n\nWell done! Your phonetic precision is improving.")
                .setPositiveButton("Back to Exercises", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void logPractice() {
        try {
            PracticeLogRequest req = new PracticeLogRequest();
            req.setRefType("EXERCISE");
            req.setRefId(exerciseId);
            req.setDurationSeconds(elapsedSeconds);
            req.setRepsCompleted(repsCompleted);
            NeforaApiService api = ApiClient.getApiService(this);
            api.logPractice(req).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override public void onResponse(Call<okhttp3.ResponseBody> c, Response<okhttp3.ResponseBody> r) {}
                @Override public void onFailure(Call<okhttp3.ResponseBody> c, Throwable t) {}
            });
        } catch (Exception ignored) {}
    }

    // ── Navigation ─────────────────────────────────────────────────────────

    private void confirmExit() {
        if (state == STATE_ACTIVE || state == STATE_PAUSED) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("End session?")
                    .setMessage("Your current progress will be lost.")
                    .setPositiveButton("End", (d, w) -> finishWithTransition())
                    .setNegativeButton("Continue", null)
                    .show();
        } else {
            finishWithTransition();
        }
    }

    private void finishWithTransition() {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.slide_out_right);
    }

    @Override
    public void onBackPressed() {
        confirmExit();
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────

    @Override
    protected void onDestroy() {
        stopMetronome();
        timerHandler.removeCallbacksAndMessages(null);
        if (toneGenerator != null) { toneGenerator.release(); toneGenerator = null; }
        binding.viewTempoBar.stopAnimation();
        super.onDestroy();
    }
}
