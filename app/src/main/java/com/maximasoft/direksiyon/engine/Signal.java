package com.maximasoft.direksiyon.engine;

/**
 * Two-phase traffic light controller as used in Türkiye:
 * green -> yellow -> red, and red+yellow together just before green ("hazırlan").
 * Group 0 = east-west arms, group 1 = north-south arms.
 */
public final class Signal {
    public static final int RED = 0, RED_AMBER = 1, GREEN = 2, YELLOW = 3;
    static final float G = 15f, Y = 3f, AR = 2.5f, CYCLE = 2 * (G + Y + AR);

    public float t;
    public boolean frozen;   // lesson helper

    public Signal(float offset) { t = offset % CYCLE; }

    public void update(float dt) {
        if (!frozen) t = (t + dt) % CYCLE;
    }

    public int state(int group) {
        float x = group == 0 ? t : (t + G + Y + AR) % CYCLE;
        if (x < G) return GREEN;
        if (x < G + Y) return YELLOW;
        float redStart = G + Y;
        float nextGreen = CYCLE;           // own green starts again at CYCLE
        if (x > nextGreen - 1.6f) return RED_AMBER;
        if (x >= redStart) return RED;
        return RED;
    }

    /** Seconds until the given group turns green (0 if green now). */
    public float untilGreen(int group) {
        float x = group == 0 ? t : (t + G + Y + AR) % CYCLE;
        if (x < G) return 0;
        return CYCLE - x;
    }

    /** Make the group go yellow now (if it is green). */
    public void forceYellow(int group) {
        float x = group == 0 ? t : (t + G + Y + AR) % CYCLE;
        if (x >= G) return;
        float shift = G - x;
        t = (t + shift) % CYCLE;
    }

    /** Make the group turn green soon (used when a lesson wants the player to wait briefly). */
    public void setRedFor(int group, float secondsUntilGreen) {
        float x = CYCLE - secondsUntilGreen;
        t = group == 0 ? x % CYCLE : ((x - (G + Y + AR)) % CYCLE + CYCLE) % CYCLE;
    }

    public static String name(int s) {
        switch (s) {
            case GREEN: return "yeşil";
            case YELLOW: return "sarı";
            case RED_AMBER: return "kırmızı-sarı";
            default: return "kırmızı";
        }
    }
}
