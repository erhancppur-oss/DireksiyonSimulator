package com.maximasoft.direksiyon.audio;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/**
 * Real-time synthesiser (no sound files): engine, indicator relay, horn, siren, level-crossing bell,
 * error buzzer and praise chime.
 */
public final class SoundEngine {
    private static final int RATE = 22050;
    private AudioTrack track;
    private Thread thread;
    private volatile boolean running;

    // parameters written by the game
    public volatile float rpm;            // 0 = engine off
    public volatile float load;           // throttle 0..1
    public volatile boolean electric, moto;
    public volatile boolean indicator;    // relay active
    public volatile boolean horn;
    public volatile float siren;          // 0..1 volume (distance based)
    public volatile float bell;           // 0..1
    public volatile float master = 0.9f;
    public volatile boolean enabled = true;

    private volatile int pendingBuzz, pendingChime, pendingClick;

    public void buzz() { pendingBuzz++; }
    public void chime() { pendingChime++; }
    public void click() { pendingClick++; }

    public void start() {
        if (running) return;
        running = true;
        int min = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(Math.max(min, 4096))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();
            track.play();
        } catch (Exception e) {
            running = false;
            return;
        }
        thread = new Thread(this::loop, "synth");
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) try { thread.join(300); } catch (InterruptedException ignored) {}
        if (track != null) { try { track.stop(); track.release(); } catch (Exception ignored) {} track = null; }
    }

    private void loop() {
        short[] buf = new short[512];
        double ph1 = 0, ph2 = 0, ph3 = 0, hornPh = 0, hornPh2 = 0, sirenPh = 0, sirenT = 0, bellPh = 0, bellT = 0;
        float curRpm = 0, lp = 0;
        float relayT = 0;
        boolean relayState = false;
        float buzzT = 0, chimeT = 0, clickT = 0;
        java.util.Random rnd = new java.util.Random();
        while (running) {
            float target = rpm;
            if (pendingBuzz > 0) { pendingBuzz = 0; buzzT = 0.45f; }
            if (pendingChime > 0) { pendingChime = 0; chimeT = 0.6f; }
            if (pendingClick > 0) { pendingClick = 0; clickT = 0.03f; }
            for (int i = 0; i < buf.length; i++) {
                float dt = 1f / RATE;
                curRpm += (target - curRpm) * 0.0006f;
                float s = 0;
                if (enabled && curRpm > 50) {
                    if (electric) {
                        double f = 120 + curRpm * 0.25;
                        ph1 += 2 * Math.PI * f * dt;
                        s += (float) Math.sin(ph1) * 0.05f * (0.3f + load);
                    } else {
                        // 4-cylinder firing frequency = rpm/60*2
                        double f = moto ? curRpm / 60.0 * 0.9 : curRpm / 60.0 * 2.0;
                        ph1 += 2 * Math.PI * f * dt;
                        ph2 += 2 * Math.PI * f * 0.5 * dt;
                        ph3 += 2 * Math.PI * f * 2.0 * dt;
                        float saw = (float) ((ph1 / (2 * Math.PI)) % 1.0) * 2 - 1;
                        float raw = saw * 0.5f + (float) Math.sin(ph2) * 0.6f + (float) Math.sin(ph3) * 0.15f;
                        raw += (rnd.nextFloat() - 0.5f) * 0.25f * (0.3f + load);
                        lp += (raw - lp) * 0.12f;
                        s += lp * (0.10f + load * 0.10f);
                    }
                }
                // indicator relay: tick-tock 1.6 Hz
                if (indicator) {
                    relayT += dt;
                    if (relayT > 0.3125f) { relayT = 0; relayState = !relayState; clickT = 0.012f; }
                } else relayT = 0;
                if (clickT > 0) {
                    clickT -= dt;
                    s += (rnd.nextFloat() - 0.5f) * (relayState ? 0.5f : 0.35f) * (clickT / 0.012f);
                }
                if (horn && enabled) {
                    hornPh += 2 * Math.PI * 410 * dt;
                    hornPh2 += 2 * Math.PI * 510 * dt;
                    s += (Math.sin(hornPh) > 0 ? 0.12f : -0.12f) + (Math.sin(hornPh2) > 0 ? 0.1f : -0.1f);
                }
                if (siren > 0.01f && enabled) {
                    sirenT += dt;
                    double f = 650 + 350 * Math.sin(sirenT * 2 * Math.PI * 0.4);   // wail
                    sirenPh += 2 * Math.PI * f * dt;
                    s += (float) Math.sin(sirenPh) * 0.16f * siren;
                }
                if (bell > 0.01f && enabled) {
                    bellT += dt;
                    float env = (float) Math.exp(-((bellT % 0.5f) * 9));
                    bellPh += 2 * Math.PI * 1250 * dt;
                    s += (float) Math.sin(bellPh) * env * 0.18f * bell;
                }
                if (buzzT > 0) {
                    buzzT -= dt;
                    double f = 180;
                    s += (Math.sin(2 * Math.PI * f * buzzT) > 0 ? 0.13f : -0.13f) * Math.min(1, buzzT * 8);
                }
                if (chimeT > 0) {
                    chimeT -= dt;
                    float t = 0.6f - chimeT;
                    double f = t < 0.18f ? 880 : 1318.5;
                    s += (float) Math.sin(2 * Math.PI * f * t) * 0.14f * (float) Math.exp(-((t % 0.18f) * 5));
                }
                s *= master;
                if (s > 1) s = 1;
                if (s < -1) s = -1;
                buf[i] = (short) (s * 32000);
            }
            AudioTrack t = track;
            if (t != null) t.write(buf, 0, buf.length);
        }
    }
}
