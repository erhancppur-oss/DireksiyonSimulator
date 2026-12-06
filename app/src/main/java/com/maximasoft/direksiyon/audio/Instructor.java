package com.maximasoft.direksiyon.audio;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import com.maximasoft.direksiyon.engine.Rule;
import com.maximasoft.direksiyon.engine.T;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The spoken instructor / examiner (text-to-speech, Turkish or English).
 * Personality, regional flavour (Turkish only), voice, pitch and speed are selectable.
 * To sound natural it prefers the best-quality (neural / network) voice installed for the language,
 * keeps pitch and rate close to neutral and speaks whole sentences in one utterance.
 */
public final class Instructor {
    public static final Locale TR = T.TR;
    public static final Locale EN = Locale.US;

    public static String[] personas() {
        return T.en ? new String[]{"Calm Instructor", "Strict Examiner", "Friendly Coach"}
                : new String[]{"Sakin Eğitmen", "Sert Sınav Görevlisi", "Samimi Hoca"};
    }

    public static String[] personaDesc() {
        return T.en ? new String[]{"Gentle and patient, explains every fault.", "Real exam mood: short, clear and formal.", "Cheerful and encouraging, like a friend."}
                : new String[]{"Yumuşak ve sabırlı anlatım, açıklamalı hatalar.", "Gerçek sınav havası: kısa, net ve resmi.", "Esprili, cesaret veren arkadaş canlısı hoca."};
    }

    public static String[] dialects() {
        return T.en ? new String[]{"Standard (Istanbul Turkish)", "Aegean", "Black Sea", "Central Anatolian", "Eastern"}
                : new String[]{"Standart (İstanbul Türkçesi)", "Ege ağzı", "Karadeniz ağzı", "İç Anadolu ağzı", "Doğu ağzı"};
    }

    public static String[] speeds() { return T.en ? new String[]{"Slow", "Normal", "Fast"} : new String[]{"Yavaş", "Normal", "Hızlı"}; }

    private static final float[] RATES = {0.88f, 1.0f, 1.12f};
    private static final float[] PERSONA_PITCH = {1.0f, 0.96f, 1.03f};
    private static final float[] PERSONA_RATE = {0.97f, 1.03f, 1.0f};
    private static final String[][] PRAISE_TAIL = {
            {"", " Aferin.", " Çok iyi.", ""},
            {" Aferin gari!", " Eyi yaptın gari.", " Güzel gari."},
            {" Aferin sana uşağum!", " Ula ne güzel yaptun!", " Helal olsun uşağum."},
            {" Aferin, eyi ettin!", " Maşallah, eyi gidiyon.", " Hah şöyle!"},
            {" Aferin kardeşim!", " Çok güzel yaptın kardaş.", " Helal olsun!"}};
    private static final String[] PRAISE_TAIL_EN = {"", " Well done.", " Very good.", " Nice work."};

    public interface Ready { void onReady(Instructor i); }

    private TextToSpeech tts;
    private volatile boolean ready, missing;
    public int persona, dialect, speed = 1;
    public float pitchShift = 1f;
    public boolean detailed = true;
    public boolean enabled = true;
    /** Speak English instead of Turkish. */
    public boolean english;
    /** The learner's first name ("" = none). */
    public String name = "";
    private String voiceName = "";
    private int praiseIdx, errorIdx;

    public Instructor(Context c, int persona, int dialect, int speed, String voiceName, float pitchShift, Ready r) {
        this.persona = persona;
        this.dialect = dialect;
        this.speed = speed;
        this.voiceName = voiceName == null ? "" : voiceName;
        this.pitchShift = pitchShift;
        this.english = T.voiceEn;
        try {
            tts = new TextToSpeech(c.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS && tts != null) {
                    applyLanguage();
                    ready = true;
                    if (r != null) r.onReady(this);
                }
            });
        } catch (Exception e) {
            tts = null;
        }
    }

    private Locale lang() { return english ? EN : TR; }

    private void applyLanguage() {
        if (tts == null) return;
        int res = tts.setLanguage(lang());
        missing = res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED;
        Voice v = null;
        if (!voiceName.isEmpty()) {
            try {
                for (Voice x : tts.getVoices()) if (x.getName().equals(voiceName) && sameLanguage(x)) { v = x; break; }
            } catch (Exception ignored) {}
        }
        if (v == null) v = bestVoice();
        if (v != null) try { tts.setVoice(v); } catch (Exception ignored) {}
    }

    private boolean sameLanguage(Voice v) {
        Locale l = v.getLocale();
        return l != null && lang().getLanguage().equals(l.getLanguage());
    }

    /** The most natural installed voice: highest quality, low latency, prefers the country variant. */
    private Voice bestVoice() {
        Voice best = null;
        int bestScore = Integer.MIN_VALUE;
        try {
            for (Voice v : tts.getVoices()) {
                if (!sameLanguage(v)) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                int sc = v.getQuality() * 10;
                if (v.getLatency() <= Voice.LATENCY_NORMAL) sc += 5;
                if (lang().getCountry().equals(v.getLocale().getCountry())) sc += 30;
                if (v.isNetworkConnectionRequired()) sc -= 25;   // offline voices never stall mid-sentence
                String n = v.getName().toLowerCase(Locale.US);
                if (n.contains("neural") || n.contains("wavenet") || n.contains("studio")) sc += 20;
                if (sc > bestScore) { bestScore = sc; best = v; }
            }
        } catch (Exception ignored) {}
        return best;
    }

    public void setEnglish(boolean en) {
        if (english == en) return;
        english = en;
        if (ready) applyLanguage();
    }

    public boolean isReady() { return ready; }
    public boolean voiceMissing() { return missing; }

    /** Installed voices for the instructor's language. */
    public List<Voice> voices() {
        ArrayList<Voice> out = new ArrayList<>();
        if (!ready || tts == null) return out;
        try {
            for (Voice v : tts.getVoices()) {
                if (!sameLanguage(v)) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                out.add(v);
            }
        } catch (Exception ignored) {}
        Collections.sort(out, (a, b) -> {
            int q = b.getQuality() - a.getQuality();
            return q != 0 ? q : a.getName().compareTo(b.getName());
        });
        return out;
    }

    public void setVoice(String name) {
        voiceName = name == null ? "" : name;
        if (ready) applyLanguage();
    }

    // ---------------------------------------------------------------- phrasing
    private String hi() { return name.isEmpty() ? "" : name; }

    /** Pick the text for the instructor's language. */
    public String pick(String tr, String en) { return english ? en : tr; }

    public String errorText(Rule r, String detailTr, String detailEn) {
        String detail = english ? detailEn : detailTr;
        boolean callName = !name.isEmpty() && (r.sev == Rule.Sev.RED || (errorIdx++ % 3 == 0));
        String prefix;
        if (english) {
            switch (persona) {
                case 1: prefix = r.sev == Rule.Sev.RED ? "Red fault. " : r.sev == Rule.Sev.YELLOW ? "Yellow fault. " : "Noted. "; break;
                case 2: prefix = r.sev == Rule.Sev.RED ? "Oh no, that's a serious one! " : "Hold on, a small mistake. "; break;
                default: prefix = r.sev == Rule.Sev.RED ? "Careful, that's a serious fault. " : "Careful. "; break;
            }
            if (callName && persona != 1) prefix = hi() + ", " + prefix.substring(0, 1).toLowerCase(Locale.US) + prefix.substring(1);
        } else {
            switch (persona) {
                case 1: prefix = r.sev == Rule.Sev.RED ? "Kırmızı hata. " : r.sev == Rule.Sev.YELLOW ? "Sarı hata. " : "Not alındı. "; break;
                case 2: prefix = r.sev == Rule.Sev.RED ? "Eyvah, bu ciddi bir hata! " : "Dur bakalım, ufak bir hata. "; break;
                default: prefix = r.sev == Rule.Sev.RED ? "Dikkat, ciddi bir hata. " : "Dikkat. "; break;
            }
            if (callName && persona != 1) prefix = hi() + ", " + prefix.substring(0, 1).toLowerCase(TR) + prefix.substring(1);
        }
        String s = prefix + r.title(english) + ".";
        if (detailed) {
            s += " " + r.explain(english);
            if (detail != null && !detail.isEmpty()) s += " " + detail;
        }
        if (persona == 2 && r.sev != Rule.Sev.RED) s += english ? " You'll get it next time." : " Bir dahakine olacak.";
        return s;
    }

    public String praiseText(String base) {
        if (persona == 1) return english ? "Correct." : "Doğru.";
        String tail;
        if (english) tail = PRAISE_TAIL_EN[praiseIdx++ % PRAISE_TAIL_EN.length];
        else {
            String[] tails = PRAISE_TAIL[Math.max(0, Math.min(PRAISE_TAIL.length - 1, dialect))];
            tail = tails[praiseIdx++ % tails.length];
        }
        boolean withName = !name.isEmpty() && praiseIdx % 2 == 0;
        String start = withName ? (english ? "Good, " + hi() + ". " : "Güzel " + hi() + ". ") : "";
        if (persona == 2) return (english ? "Great! " : "Süper! ") + start + base + tail;
        return start + base + tail;
    }

    public String greeting(String lessonTitle, boolean exam) {
        String n = hi();
        if (english) {
            String hello = n.isEmpty() ? "Hello and welcome. " : "Hello " + n + ", welcome. ";
            if (persona == 1) hello = n.isEmpty() ? "Good day. " : "Good day, " + n + ". ";
            if (exam) return hello + "I am your examiner today. Do your cockpit checks and follow my instructions. The rules are the Turkish traffic rules.";
            return hello + "Today's lesson: " + lessonTitle + ".";
        }
        String hi;
        switch (dialect) {
            case 1: hi = "Hoş geldin gari"; break;
            case 2: hi = "Hoş geldun uşağum"; break;
            case 3: hi = "Hoş geldin bakalım"; break;
            case 4: hi = "Hoş geldin kardeşim"; break;
            default: hi = "Hoş geldiniz"; break;
        }
        hi = n.isEmpty() ? hi + ". " : (dialect == 0 ? "Merhaba " + n + ", hoş geldiniz. " : hi + " " + n + ". ");
        if (persona == 1) hi = n.isEmpty() ? "İyi günler. " : "İyi günler " + n + ". ";
        if (exam) return hi + "Ben sınav görevlinizim. Araca hazırlığınızı yapın, talimatlarımı takip edin.";
        return hi + "Bugünkü dersimiz: " + lessonTitle + ".";
    }

    public String resultText(boolean pass, boolean exam, int score) {
        String n = hi();
        if (english) {
            if (pass) return (exam ? "Congratulations" + (n.isEmpty() ? "" : ", " + n) + ", you passed the exam! " : "Well done" + (n.isEmpty() ? "" : ", " + n) + ", you completed the lesson. ") + "Your score is " + score + ".";
            return exam ? (n.isEmpty() ? "" : n + ", ") + "unfortunately you did not pass this time. Look at your faults and try again."
                    : (n.isEmpty() ? "" : n + ", ") + "you finished the lesson, but with some faults. Have a look at the list.";
        }
        if (pass) return (exam ? "Tebrikler" + (n.isEmpty() ? "" : " " + n) + ", sınavı geçtiniz! " : "Aferin" + (n.isEmpty() ? "" : " " + n) + ", dersi başarıyla tamamladınız. ") + "Puanınız " + score + ".";
        return exam ? (n.isEmpty() ? "Maalesef" : n + ", maalesef") + " bu sınavda başarısız oldunuz. Hatalarınızı inceleyip tekrar deneyin."
                : (n.isEmpty() ? "Dersi" : n + ", dersi") + " tamamladınız ama hatalarınız var. Hata listesini inceleyin.";
    }

    // ---------------------------------------------------------------- speech
    public void say(String text, boolean flush) {
        if (!enabled || !ready || tts == null) return;
        String clean = text.replaceAll("[◄►←→↑↓⟳🔑🚦🚶🛑🔻➡️🔄↔️↩️🚑🚂🌙🅿️🏫📝🚗✓✔✘]", "")
                .replace(" – ", ", ").replace("km/s", english ? "kilometres per hour" : "kilometre")
                .replace("km/h", "kilometres per hour").replaceAll("\\s+", " ").trim();
        if (clean.isEmpty()) return;
        tts.setPitch(PERSONA_PITCH[Math.max(0, Math.min(2, persona))] * pitchShift);
        tts.setSpeechRate(PERSONA_RATE[Math.max(0, Math.min(2, persona))] * RATES[Math.max(0, Math.min(2, speed))]);
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1f);
        tts.speak(clean, flush ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, params, "i" + System.nanoTime());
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
