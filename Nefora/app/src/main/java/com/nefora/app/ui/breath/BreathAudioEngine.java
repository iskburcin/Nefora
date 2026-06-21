package com.nefora.app.ui.breath;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.media.ToneGenerator;

public class BreathAudioEngine {

    private static BreathAudioEngine instance;

    private ToneGenerator toneGenerator;
    private AudioTrack ambientTrack;
    private Thread ambientThread;
    private boolean isPlayingAmbient = false;
    private String selectedAmbient = "NONE"; // "NONE", "OCEAN", "DRONE"

    private boolean metronomeEnabled = false;

    private BreathAudioEngine() {
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 60);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized BreathAudioEngine getInstance() {
        if (instance == null) {
            instance = new BreathAudioEngine();
        }
        return instance;
    }

    public void setMetronomeEnabled(boolean enabled) {
        this.metronomeEnabled = enabled;
    }

    public void playTick() {
        if (!metronomeEnabled || toneGenerator == null) return;
        try {
            // Play a short, clean beep for the metronome click
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 50);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startAmbient(String soundType) {
        stopAmbient();
        this.selectedAmbient = soundType;

        if (soundType.equals("NONE")) return;

        isPlayingAmbient = true;
        ambientThread = new Thread(this::generateAmbientAudio);
        ambientThread.start();
    }

    public void stopAmbient() {
        isPlayingAmbient = false;
        if (ambientThread != null) {
            try {
                ambientThread.join(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            ambientThread = null;
        }

        if (ambientTrack != null) {
            try {
                ambientTrack.stop();
                ambientTrack.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            ambientTrack = null;
        }
    }

    private void generateAmbientAudio() {
        int sampleRate = 22050;
        int minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
        );

        int bufferSize = Math.max(minBufferSize, 4096);
        ambientTrack = new AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
                AudioTrack.MODE_STREAM
        );

        ambientTrack.play();

        short[] buffer = new short[1024];
        double phase1 = 0;
        double phase2 = 0;
        double phase3 = 0;
        double time = 0;

        // IIR low-pass filter memory for ocean noise
        float y1 = 0;

        while (isPlayingAmbient) {
            for (int i = 0; i < buffer.length; i++) {
                double sample = 0;
                time += 1.0 / sampleRate;

                if (selectedAmbient.equals("OCEAN")) {
                    // Generate white noise
                    float noise = (float) (Math.random() * 2.0 - 1.0);

                    // LFO for wave swelling (8 seconds period: 4s swell, 4s fall)
                    double lfo = 0.5 + 0.5 * Math.sin(2.0 * Math.PI * time / 8.0);

                    // Dynamic low-pass filter coefficient based on wave state
                    float alpha = (float) (0.01 + 0.15 * lfo);
                    y1 = y1 + alpha * (noise - y1);

                    // Modulate volume by LFO
                    sample = y1 * lfo * 0.4;

                } else if (selectedAmbient.equals("DRONE")) {
                    // Deep meditative chord: overlay low sine waves (110Hz, 165Hz, 220Hz)
                    phase1 += 2.0 * Math.PI * 110.0 / sampleRate;
                    phase2 += 2.0 * Math.PI * 165.0 / sampleRate;
                    phase3 += 2.0 * Math.PI * 220.0 / sampleRate;

                    // Slow amplitude modulations
                    double amp1 = 0.3 + 0.1 * Math.sin(2.0 * Math.PI * time / 12.0);
                    double amp2 = 0.2 + 0.1 * Math.sin(2.0 * Math.PI * time / 15.0);
                    double amp3 = 0.15 + 0.05 * Math.sin(2.0 * Math.PI * time / 9.0);

                    sample = (Math.sin(phase1) * amp1 + Math.sin(phase2) * amp2 + Math.sin(phase3) * amp3) * 0.5;
                }

                // Clamp to prevent clipping
                sample = Math.max(-1.0, Math.min(1.0, sample));
                buffer[i] = (short) (sample * Short.MAX_VALUE);
            }

            if (isPlayingAmbient && ambientTrack != null) {
                ambientTrack.write(buffer, 0, buffer.length);
            }
        }
    }
}
