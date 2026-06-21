package com.nefora.app.ui.exercise;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PracticeLogRequest;
import com.nefora.app.databinding.ActivityTwisterSessionBinding;
import com.nefora.app.ui.base.BaseActivity;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Immersive tongue-twister session screen.
 *
 * Session phases:
 *   INTRO      → user reads at slow pace (60% of selected BPM), 3 reps
 *   MODERATE   → practice pace (100% BPM), up to targetReps/2 reps
 *   RAMP       → tempo rises to 130% of selected BPM
 *   PEAK       → maximum speed, support cues fade to encourage memorisation
 *
 * Interaction modes:
 *   MANUAL     → user taps "+" to increment reps; "-" to correct.
 *   TIMED      → reps auto-increment each N seconds based on BPM.
 *   CHALLENGE  → timed, but BPM accelerates 5 BPM per rep automatically.
 */
public class TwisterSessionActivity extends BaseActivity {

    // ── Modes ────────────────────────────────────────────────────────────────
    private static final int MODE_MANUAL    = 0;
    private static final int MODE_TIMED     = 1;
    private static final int MODE_CHALLENGE = 2;

    // ── Phases ───────────────────────────────────────────────────────────────
    private static final int PHASE_INTRO    = 0;
    private static final int PHASE_MODERATE = 1;
    private static final int PHASE_RAMP     = 2;
    private static final int PHASE_PEAK     = 3;
    private static final int PHASE_DONE     = 4;

    private static final String[] PHASE_LABELS = {
        "COMPREHENSION PHASE", "PRACTICE PHASE", "SPEED-UP PHASE", "PEAK PHASE", "COMPLETE"
    };

    // ── State ────────────────────────────────────────────────────────────────
    private ActivityTwisterSessionBinding binding;
    private int currentMode  = MODE_MANUAL;
    private int currentPhase = PHASE_INTRO;
    private boolean isPaused = false;

    private long refId            = -1;
    private String twisterText    = "";
    private int targetReps        = 10;
    private int repsCompleted     = 0;
    private int baseBpm           = 80;
    private int currentBpm        = 80;
    private int elapsedSeconds    = 0;

    // ── Handlers ─────────────────────────────────────────────────────────────
    private final Handler timerHandler    = new Handler(Looper.getMainLooper());
    private final Handler metronomeHandler= new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Runnable metronomeRunnable;

    private ToneGenerator toneGenerator;
    private boolean metronomeEnabled = true;

    // ── Tempo bar ─────────────────────────────────────────────────────────────
    private View[] tempoDots;
    private int activeTempoDot = 0;
    private ValueAnimator tempoAnimator;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTwisterSessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 65);
        } catch (Exception ignored) {}

        extractExtras();
        setupTempoBar();
        setupUI();
        startTimer();
        startMetronome();
        applyPhase(PHASE_INTRO);
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    private void extractExtras() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            refId       = b.getLong("ref_id", -1);
            twisterText = b.getString("twister_text", "She sells seashells by the seashore.");
            baseBpm     = 80;
            currentBpm  = baseBpm;
            targetReps  = 10;
        }
        binding.tvTwisterText.setText(twisterText);
    }

    private int accentColor  = 0xFFE8720C;
    private int passiveColor = 0xFF2A2E37;

    private void setupTempoBar() {
        tempoDots = new View[] {
            binding.tempoDot1, binding.tempoDot2, binding.tempoDot3, binding.tempoDot4,
            binding.tempoDot5, binding.tempoDot6, binding.tempoDot7, binding.tempoDot8
        };
        android.util.TypedValue tv = new android.util.TypedValue();
        if (getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, tv, true)) {
            accentColor = tv.data;
        }
        if (getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurfaceVariant, tv, true)) {
            passiveColor = tv.data;
        }
    }

    private void setupUI() {
        // Back
        binding.btnBack.setOnClickListener(v -> finishWithConfirm());

        // Speed seekbar (40–200 BPM, stored as 0–160 offset)
        binding.sbSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    baseBpm    = 40 + progress;
                    currentBpm = baseBpm;
                    updateBpmDisplay();
                    restartMetronome();
                    restartTempoAnimator();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        // Metronome switch
        binding.switchMetronome.setOnCheckedChangeListener((btn, checked) -> {
            metronomeEnabled = checked;
            if (checked) startMetronome(); else stopMetronome();
        });

        // Mode chips
        binding.chipGroupMode.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if (id == R.id.chip_mode_manual)    setMode(MODE_MANUAL);
            else if (id == R.id.chip_mode_timed)     setMode(MODE_TIMED);
            else if (id == R.id.chip_mode_challenge) setMode(MODE_CHALLENGE);
        });

        // ± Rep buttons
        binding.btnRepPlus.setOnClickListener(v  -> incrementRep());
        binding.btnRepMinus.setOnClickListener(v -> decrementRep());

        // Pause / Resume
        binding.btnPauseResume.setOnClickListener(v -> togglePause());

        // Finish
        binding.btnFinish.setOnClickListener(v -> finishSession(true));

        updateRepDisplay();
        updateBpmDisplay();
    }

    // ── Timer ─────────────────────────────────────────────────────────────────

    private void startTimer() {
        timerRunnable = new Runnable() {
            @Override public void run() {
                if (!isPaused) {
                    elapsedSeconds++;
                    updateElapsedDisplay();

                    // Timed / Challenge: auto-increment rep each N seconds
                    if ((currentMode == MODE_TIMED || currentMode == MODE_CHALLENGE)) {
                        int interval = bpmToSeconds(currentBpm);
                        if (interval > 0 && elapsedSeconds % interval == 0) {
                            incrementRep();
                        }
                    }
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private int bpmToSeconds(int bpm) {
        // rough: BPM→ reps per minute → seconds per rep
        return Math.max(2, 60 / Math.max(1, bpm / 10));
    }

    private void updateElapsedDisplay() {
        int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        binding.tvElapsed.setText(String.format(Locale.getDefault(), "%02d:%02d", m, s));
    }

    // ── Rep tracking ──────────────────────────────────────────────────────────

    private void incrementRep() {
        if (currentPhase == PHASE_DONE) return;
        repsCompleted = Math.min(repsCompleted + 1, targetReps + 10);
        updateRepDisplay();

        // Challenge: accelerate BPM each rep
        if (currentMode == MODE_CHALLENGE) {
            currentBpm = Math.min(currentBpm + 5, 200);
            updateBpmDisplay();
            restartMetronome();
            restartTempoAnimator();
        }

        // Phase transitions based on reps
        advancePhaseIfNeeded();

        // Pulse animation on text
        binding.tvTwisterText.animate().scaleX(1.04f).scaleY(1.04f).setDuration(80)
                .withEndAction(() -> binding.tvTwisterText.animate().scaleX(1f).scaleY(1f).setDuration(120).start())
                .start();
    }

    private void decrementRep() {
        repsCompleted = Math.max(0, repsCompleted - 1);
        updateRepDisplay();
    }

    private void updateRepDisplay() {
        binding.tvRepCounter.setText(repsCompleted + " / " + targetReps);
    }

    // ── Phase management ──────────────────────────────────────────────────────

    private void advancePhaseIfNeeded() {
        int phase = currentPhase;
        if (repsCompleted >= targetReps * 0.7 && currentPhase < PHASE_PEAK) {
            phase = PHASE_PEAK;
        } else if (repsCompleted >= targetReps * 0.4 && currentPhase < PHASE_RAMP) {
            phase = PHASE_RAMP;
        } else if (repsCompleted >= targetReps * 0.2 && currentPhase < PHASE_MODERATE) {
            phase = PHASE_MODERATE;
        }
        if (repsCompleted >= targetReps) {
            phase = PHASE_DONE;
        }
        if (phase != currentPhase) {
            applyPhase(phase);
        }
    }

    private void applyPhase(int phase) {
        currentPhase = phase;
        binding.tvPhaseBanner.setText(PHASE_LABELS[phase]);

        // Adjust effective BPM per phase
        if (currentMode != MODE_CHALLENGE) {
            switch (phase) {
                case PHASE_INTRO:
                    currentBpm = (int) (baseBpm * 0.6f);
                    break;
                case PHASE_MODERATE:
                    currentBpm = baseBpm;
                    break;
                case PHASE_RAMP:
                    currentBpm = (int) (baseBpm * 1.3f);
                    break;
                case PHASE_PEAK:
                    currentBpm = (int) (baseBpm * 1.6f);
                    // Fade support cues to encourage memorisation
                    binding.tvPhaseBanner.animate().alpha(0.3f).setDuration(800).start();
                    break;
                case PHASE_DONE:
                    finishSession(true);
                    return;
            }
            updateBpmDisplay();
            restartMetronome();
            restartTempoAnimator();
        }
    }

    // ── Metronome ─────────────────────────────────────────────────────────────

    private void startMetronome() {
        stopMetronome();
        long interval = 60_000L / Math.max(1, currentBpm);
        metronomeRunnable = new Runnable() {
            @Override public void run() {
                if (metronomeEnabled && !isPaused && toneGenerator != null) {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 40);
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
        if (metronomeEnabled) startMetronome();
    }

    // ── Tempo bar ─────────────────────────────────────────────────────────────

    private void restartTempoAnimator() {
        if (tempoAnimator != null) tempoAnimator.cancel();
        long interval = 60_000L / Math.max(1, currentBpm);
        tempoAnimator = ValueAnimator.ofInt(0, 7);
        tempoAnimator.setDuration(interval * 8);
        tempoAnimator.setRepeatCount(ValueAnimator.INFINITE);
        tempoAnimator.addUpdateListener(anim -> {
            int dot = (int) anim.getAnimatedValue();
            for (int i = 0; i < 8; i++) {
                tempoDots[i].setBackgroundColor(i == dot ? accentColor : passiveColor);
            }
        });
        tempoAnimator.start();
    }

    private void updateBpmDisplay() {
        binding.tvBpm.setText(currentBpm + " BPM");
    }

    // ── Mode switching ────────────────────────────────────────────────────────

    private void setMode(int mode) {
        currentMode = mode;
        String label;
        switch (mode) {
            case MODE_TIMED:     label = "Timed Mode"; break;
            case MODE_CHALLENGE: label = "Challenge Mode ↑"; break;
            default:             label = "Manual Mode"; break;
        }
        binding.tvSessionMode.setText(label);
    }

    // ── Pause / Resume ────────────────────────────────────────────────────────

    private void togglePause() {
        isPaused = !isPaused;
        binding.btnPauseResume.setText(isPaused ? "Resume" : "Pause");
        binding.tvTwisterText.setAlpha(isPaused ? 0.35f : 1.0f);
        if (!isPaused && metronomeEnabled) startMetronome();
        else stopMetronome();
    }

    // ── Finish ────────────────────────────────────────────────────────────────

    private void finishWithConfirm() {
        if (elapsedSeconds < 5) {
            finish();
            return;
        }
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("End Session?")
                .setMessage("Your progress will be saved.")
                .setPositiveButton("End", (d, w) -> finishSession(true))
                .setNegativeButton("Continue", null)
                .show();
    }

    private void finishSession(boolean save) {
        stopMetronome();
        timerHandler.removeCallbacks(timerRunnable);
        if (tempoAnimator != null) tempoAnimator.cancel();

        if (save && refId > 0) {
            PracticeLogRequest req = new PracticeLogRequest();
            req.setRefType("TWISTER");
            req.setRefId(refId);
            req.setDurationSeconds(elapsedSeconds);
            req.setRepsCompleted(repsCompleted);
            req.setTempoBpm(currentBpm);
            req.setCompleted(repsCompleted >= targetReps);

            ApiClient.getApiService(this).logPractice(req).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override public void onResponse(Call<okhttp3.ResponseBody> c, Response<okhttp3.ResponseBody> r) {}
                @Override public void onFailure(Call<okhttp3.ResponseBody> c, Throwable t) {}
            });
        }

        // Session summary snackbar then finish
        String summary = "Session complete! " + repsCompleted + " reps in "
                + elapsedSeconds + "s at " + currentBpm + " BPM";
        Snackbar.make(binding.getRoot(), summary, Snackbar.LENGTH_LONG)
                .addCallback(new com.google.android.material.snackbar.Snackbar.Callback() {
                    @Override public void onDismissed(com.google.android.material.snackbar.Snackbar sb, int event) {
                        finish();
                    }
                }).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopMetronome();
        timerHandler.removeCallbacks(timerRunnable);
        if (tempoAnimator != null) tempoAnimator.cancel();
        if (toneGenerator != null) toneGenerator.release();
    }
}
