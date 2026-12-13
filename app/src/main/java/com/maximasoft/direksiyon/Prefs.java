package com.maximasoft.direksiyon;

import android.content.Context;
import android.content.SharedPreferences;

import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.T;

/** Settings and progress. */
public final class Prefs {
    private static SharedPreferences sp;

    public static void init(Context c) {
        if (sp == null) sp = c.getApplicationContext().getSharedPreferences("direksiyon", Context.MODE_PRIVATE);
        if (!sp.getBoolean("cam_v2", false)) sp.edit().putInt("cam", 1).putBoolean("cam_v2", true).apply();   // 1.1: cockpit is the default view
        applyLanguage();
    }

    // ---- language ----
    /** 0 = phone language, 1 = Türkçe, 2 = English. */
    public static int uiLang() { return i("ui_lang", 0); }
    public static void setUiLang(int v) { pi("ui_lang", v); applyLanguage(); }
    /** 0 = same as the menus, 1 = Türkçe, 2 = English. */
    public static int voiceLang() { return i("voice_lang", 0); }
    public static void setVoiceLang(int v) { pi("voice_lang", v); applyLanguage(); }

    /** Menus/subtitles follow the phone language (Turkish, otherwise English) unless chosen. */
    public static void applyLanguage() {
        int ui = sp == null ? 0 : uiLang();
        boolean en = ui == 2 || (ui == 0 && !"tr".equals(java.util.Locale.getDefault().getLanguage()));
        T.en = en;
        int v = sp == null ? 0 : voiceLang();
        T.voiceEn = v == 2 || (v == 0 && en);
    }

    // ---- learner ----
    public static String name() { return sp.getString("name", "").trim(); }
    public static void setName(String v) { sp.edit().putString("name", v == null ? "" : v.trim()).putBoolean("name_asked", true).apply(); }
    public static boolean nameAsked() { return b("name_asked", false); }
    public static void setNameAsked() { pb("name_asked", true); }

    private static boolean b(String k, boolean d) { return sp.getBoolean(k, d); }
    private static void pb(String k, boolean v) { sp.edit().putBoolean(k, v).apply(); }
    private static int i(String k, int d) { return sp.getInt(k, d); }
    private static void pi(String k, int v) { sp.edit().putInt(k, v).apply(); }

    // ---- vehicle ----
    public static int car() { int c = i("car", CarSpec.HATCH); return CarSpec.playable(c) ? c : CarSpec.HATCH; }
    public static void setCar(int v) { pi("car", v); }
    public static int color() { return i("color", 0); }
    public static void setColor(int v) { pi("color", v); }
    /** Main-menu licence class: 0 = B (car), 1 = A2 (motorcycle). */
    public static int license() { return i("license", 0); }
    public static void setLicense(int v) { pi("license", v); }
    public static int motoCamera() { return i("moto_cam", 1); }
    public static void setMotoCamera(int v) { pi("moto_cam", v); }
    public static int motoModel() { int c = i("moto_model", CarSpec.MOTO); return CarSpec.isMoto(c) && c < CarSpec.ALL.length ? c : CarSpec.MOTO; }
    public static void setMotoModel(int v) { pi("moto_model", v); }
    /** Motorcycle gearbox: true = manual (clutch + sequential shifter), false = automatic. */
    public static boolean motoManual() { return !CarSpec.autoOnly(motoModel()) && b("moto_manual", true); }
    public static void setMotoManual(boolean v) { pb("moto_manual", v); }
    public static int motoColor() { int c = i("moto_color", 0); return colorUnlocked(c) ? c : 0; }
    public static void setMotoColor(int v) { pi("moto_color", v); }
    public static boolean manual() { return b("manual", false); }
    public static void setManual(boolean v) { pb("manual", v); }
    /** SUV and EV and the last four colours are unlocked with a rewarded ad. */
    public static boolean carUnlocked(int car) { return car == CarSpec.HATCH || car == CarSpec.SEDAN || car == CarSpec.CITY || car == CarSpec.WAGON
            || car == CarSpec.MOTO || car == CarSpec.MOTO_SCOOTER || b("car_un_" + car, false); }
    public static void unlockCar(int car) { pb("car_un_" + car, true); }
    public static boolean colorUnlocked(int c) { return c < 4 || b("col_un", false); }
    public static void unlockColors() { pb("col_un", true); }

    // ---- instructor voice ----
    public static boolean voice() { return b("voice", true); }
    public static void setVoice(boolean v) { pb("voice", v); }
    public static int persona() { return i("persona", 0); }
    public static void setPersona(int v) { pi("persona", v); }
    public static int dialect() { return i("dialect", 0); }
    public static void setDialect(int v) { pi("dialect", v); }
    public static int speechSpeed() { return i("speed", 1); }
    public static void setSpeechSpeed(int v) { pi("speed", v); }
    public static String voiceName() { return sp.getString("voice_name", ""); }
    public static void setVoiceName(String v) { sp.edit().putString("voice_name", v).apply(); }
    /** 0 = ince, 1 = normal, 2 = kalın */
    public static int tone() { return i("tone", 1); }
    public static void setTone(int v) { pi("tone", v); }
    public static float toneFactor() { int t = tone(); return t == 0 ? 1.08f : t == 2 ? 0.92f : 1f; }
    public static boolean detailed() { return b("detailed", true); }
    public static void setDetailed(boolean v) { pb("detailed", v); }
    public static boolean praise() { return b("praise", true); }
    public static void setPraise(boolean v) { pb("praise", v); }

    // ---- game ----
    public static boolean sfx() { return b("sfx", true); }
    public static void setSfx(boolean v) { pb("sfx", v); }
    public static boolean vibration() { return b("vibe", true); }
    public static void setVibration(boolean v) { pb("vibe", v); }
    /** Default view: from the driver's seat (cockpit). */
    public static int camera() { return i("cam", 1); }
    public static void setCamera(int v) { pi("cam", v); }
    public static boolean mirror() { return b("mirror", true); }
    public static void setMirror(boolean v) { pb("mirror", v); }
    public static boolean stopOnRed() { return b("stop_red", true); }
    public static void setStopOnRed(boolean v) { pb("stop_red", v); }

    // ---- progress ----
    public static int bestScore(String lesson) { return i("best_" + lesson, -1); }
    public static boolean passed(String lesson) { return b("pass_" + lesson, false); }
    public static void saveResult(String lesson, int score, boolean passed) {
        SharedPreferences.Editor e = sp.edit();
        if (score > bestScore(lesson)) e.putInt("best_" + lesson, score);
        if (passed) e.putBoolean("pass_" + lesson, true);
        e.putInt("drives", drives() + 1);
        e.apply();
    }
    public static int drives() { return i("drives", 0); }
    public static int quizBest() { return i("quiz_best", 0); }
    public static void setQuizBest(int v) { if (v > quizBest()) pi("quiz_best", v); }
    public static int quizBestA2() { return i("quiz_best_a2", 0); }
    public static void setQuizBestA2(int v) { if (v > quizBestA2()) pi("quiz_best_a2", v); }
    public static boolean introSeen() { return b("intro", false); }
    public static void setIntroSeen() { pb("intro", true); }
}
