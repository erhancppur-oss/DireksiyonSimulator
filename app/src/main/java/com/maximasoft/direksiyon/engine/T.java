package com.maximasoft.direksiyon.engine;

import java.util.Locale;

/**
 * Language state. Menus and subtitles follow {@link #en}; the spoken instructor follows {@link #voiceEn}.
 * Only Turkish and English are supported; the rules themselves are always the Turkish traffic rules.
 */
public final class T {
    public static final Locale TR = new Locale("tr", "TR");

    /** Menus, HUD and subtitles in English. */
    public static volatile boolean en;
    /** The instructor speaks English. */
    public static volatile boolean voiceEn;

    private T() {}

    /** Picks the UI-language text. */
    public static String t(String tr, String en) { return T.en ? en : tr; }

    /** Picks the instructor-language text. */
    public static String v(String tr, String en) { return voiceEn ? en : tr; }

    public static String pick(boolean english, String tr, String en) { return english ? en : tr; }

    public static Locale locale() { return en ? Locale.US : TR; }

    public static String upper(String s) { return s.toUpperCase(locale()); }
}
