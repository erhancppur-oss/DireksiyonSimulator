package com.maximasoft.direksiyon.audio;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import com.maximasoft.direksiyon.engine.Rule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The spoken instructor / examiner (Turkish text-to-speech).
 * Personality (tone of voice and wording), regional flavour (ağız), voice, pitch and speed are selectable.
 */
public final class Instructor {
    public static final Locale TR = new Locale("tr", "TR");

    public static final String[] PERSONAS = {"Sakin Eğitmen", "Sert Sınav Görevlisi", "Samimi Hoca"};
    public static final String[] PERSONA_DESC = {
            "Yumuşak ve sabırlı anlatım, açıklamalı hatalar.",
            "Gerçek sınav havası: kısa, net ve resmi.",
            "Esprili, cesaret veren arkadaş canlısı hoca."};
    public static final String[] DIALECTS = {"Standart (İstanbul Türkçesi)", "Ege ağzı", "Karadeniz ağzı", "İç Anadolu ağzı", "Doğu ağzı"};
    public static final String[] SPEEDS = {"Yavaş", "Normal", "Hızlı"};
    private static final float[] RATES = {0.82f, 1.0f, 1.18f};
    private static final float[] PERSONA_PITCH = {1.0f, 0.88f, 1.08f};
    private static final float[] PERSONA_RATE = {0.95f, 1.06f, 1.0f};
    private static final String[][] PRAISE_TAIL = {
            {"", " Aferin.", " Çok iyi.", ""},
            {" Aferin gari!", " Eyi yaptın gari.", " Güzel gari."},
            {" Aferin sana uşağum!", " Ula ne güzel yaptun!", " Helal olsun uşağum."},
            {" Aferin, eyi ettin!", " Maşallah, eyi gidiyon.", " Hah şöyle!"},
            {" Aferin kardeşim!", " Çok güzel yaptın kardaş.", " Helal olsun!"}};

    public interface Ready { void onReady(Instructor i); }

    private TextToSpeech tts;
    private volatile boolean ready, missing;
    public int persona, dialect, speed = 1;
    public float pitchShift = 1f;
    public boolean detailed = true;
    public boolean enabled = true;
    private String voiceName = "";
    private int praiseIdx;

    public Instructor(Context c, int persona, int dialect, int speed, String voiceName, float pitchShift, Ready r) {
        this.persona = persona;
        this.dialect = dialect;
        this.speed = speed;
        this.voiceName = voiceName == null ? "" : voiceName;
        this.pitchShift = pitchShift;
        try {
            tts = new TextToSpeech(c.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS && tts != null) {
                    int res = tts.setLanguage(TR);
                    missing = res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED;
                    applyVoice();
                    ready = true;
                    if (r != null) r.onReady(this);
                }
            });
        } catch (Exception e) {
            tts = null;
        }
    }

    private void applyVoice() {
        if (tts == null || voiceName.isEmpty()) return;
        try {
            for (Voice v : tts.getVoices()) if (v.getName().equals(voiceName)) { tts.setVoice(v); break; }
        } catch (Exception ignored) {}
    }

    public boolean isReady() { return ready; }
    public boolean turkishMissing() { return missing; }

    public List<Voice> turkishVoices() {
        ArrayList<Voice> out = new ArrayList<>();
        if (!ready || tts == null) return out;
        try {
            for (Voice v : tts.getVoices()) {
                Locale l = v.getLocale();
                if (l == null || !"tr".equals(l.getLanguage())) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                out.add(v);
            }
        } catch (Exception ignored) {}
        Collections.sort(out, (a, b) -> a.getName().compareTo(b.getName()));
        return out;
    }

    public void setVoice(String name) {
        voiceName = name == null ? "" : name;
        if (ready) {
            if (voiceName.isEmpty()) tts.setLanguage(TR); else applyVoice();
        }
    }

    // ---------------------------------------------------------------- phrasing
    public String errorText(Rule r, String detail) {
        String prefix;
        switch (persona) {
            case 1: prefix = r.sev == Rule.Sev.RED ? "Kırmızı hata. " : r.sev == Rule.Sev.YELLOW ? "Sarı hata. " : "Not alındı. "; break;
            case 2: prefix = r.sev == Rule.Sev.RED ? "Eyvah, bu ciddi bir hata! " : "Dur bakalım, ufak bir hata. "; break;
            default: prefix = r.sev == Rule.Sev.RED ? "Dikkat, ciddi hata. " : "Dikkat. "; break;
        }
        String s = prefix + r.title + ".";
        if (detailed) {
            s += " " + r.explain;
            if (detail != null && !detail.isEmpty()) s += " " + detail;
        }
        if (persona == 2 && r.sev != Rule.Sev.RED) s += " Bir dahakine olacak.";
        return s;
    }

    public String praiseText(String base) {
        if (persona == 1) return "Doğru.";
        String[] tails = PRAISE_TAIL[Math.max(0, Math.min(PRAISE_TAIL.length - 1, dialect))];
        String tail = tails[praiseIdx++ % tails.length];
        if (persona == 2) return "Süper! " + base + tail;
        return base + tail;
    }

    public String greeting(String lessonTitle, boolean exam) {
        String hi;
        switch (dialect) {
            case 1: hi = "Hoş geldin gari. "; break;
            case 2: hi = "Hoş geldun uşağum. "; break;
            case 3: hi = "Hoş geldin bakalım. "; break;
            case 4: hi = "Hoş geldin kardeşim. "; break;
            default: hi = "Hoş geldiniz. "; break;
        }
        if (persona == 1) hi = "İyi günler. ";
        if (exam) return hi + "Ben sınav görevlinizim. Araca hazırlığınızı yapın, talimatlarımı takip edin.";
        return hi + "Bugünkü dersimiz: " + lessonTitle + ".";
    }

    // ---------------------------------------------------------------- speech
    public void say(String text, boolean flush) {
        if (!enabled || !ready || tts == null) return;
        String clean = text.replaceAll("[◄►←→↑↓⟳🔑🚦🚶🛑🔻➡️🔄↔️↩️🚑🚂🌙🅿️🏫📝🚗]", "").trim();
        if (clean.isEmpty()) return;
        tts.setPitch(PERSONA_PITCH[persona] * pitchShift);
        tts.setSpeechRate(PERSONA_RATE[persona] * RATES[Math.max(0, Math.min(2, speed))]);
        tts.speak(clean, flush ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "i" + System.nanoTime());
    }

    public boolean speaking() { return tts != null && tts.isSpeaking(); }

    public void stop() { if (tts != null) tts.stop(); }

    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }
}
