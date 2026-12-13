package com.maximasoft.direksiyon.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;

/**
 * Rides the A2 course with a simple pure-pursuit autopilot to prove every manoeuvre can be passed
 * with the bike's physics, and checks that typical mistakes are caught.
 */
public class MotoTrackTest {

    /** Autopilot: follows a polyline (local x relative to the stage, y) at a target speed. */
    static final class Pilot {
        final MotoTrack t;
        float[][] path;
        float target;
        int idx;
        Pilot(MotoTrack t) { this.t = t; }

        void set(float[][] p, float speed) { path = p; target = speed; idx = 0; }

        void step(float dt) {
            float ox = MotoTrack.STAGE_X[t.stage];
            float lx = t.x - ox, ly = t.y;
            // closest point index (monotonic)
            float best = Float.MAX_VALUE;
            int bi = idx;
            for (int i = idx; i < Math.min(path.length, idx + 40); i++) {
                float d = (float) Math.hypot(path[i][0] - lx, path[i][1] - ly);
                if (d < best) { best = d; bi = i; }
            }
            idx = bi;
            float look = Math.max(1.0f, t.v * 0.45f);
            int li = idx;
            while (li < path.length - 1 && Math.hypot(path[li][0] - lx, path[li][1] - ly) < look) li++;
            float tx = path[li][0], ty = path[li][1];
            float ang = (float) Math.atan2(tx - lx, ty - ly);
            float alpha = wrap(ang - t.heading);
            float ld = (float) Math.max(0.5, Math.hypot(tx - lx, ty - ly));
            float delta = (float) Math.atan(2 * MotoTrack.WHEELBASE * Math.sin(alpha) / ld);
            float lock = (float) Math.toRadians(36 - Math.min(30, t.v * 2.2f));
            t.steer = Math.max(-1, Math.min(1, delta / lock));
            float err = target - t.v;
            t.throttle = Math.max(0, Math.min(1, err * 0.8f + 0.15f));
            float br = Math.max(0, Math.min(1, -err * 0.5f));
            t.frontBrake = br;
            t.rearBrake = br * 0.5f;
            // gears: up near the top of the gear, down when slow
            if (t.auto) return;
            if (t.gear >= 1 && t.gear < 6 && t.v > MotoTrack.GEAR_MAX[t.gear] * 0.85f && target > MotoTrack.GEAR_MAX[t.gear] * 0.85f) t.cmdShift(true);
            if (t.gear >= 2 && t.v < MotoTrack.GEAR_MAX[t.gear - 1] * 0.5f) {
                if (t.gear == 2) { t.clutch = true; t.cmdShift(false); t.cmdShift(false); }
                else t.cmdShift(false);
            }
        }

        boolean finishedPath() { return idx >= path.length - 2; }
    }

    static float wrap(float a) {
        while (a > Math.PI) a -= 2 * Math.PI;
        while (a < -Math.PI) a += 2 * Math.PI;
        return a;
    }

    static float[][] line(float... xy) {
        ArrayList<float[]> out = new ArrayList<>();
        for (int i = 0; i + 3 < xy.length; i += 2) {
            float x0 = xy[i], y0 = xy[i + 1], x1 = xy[i + 2], y1 = xy[i + 3];
            int n = (int) Math.max(2, Math.hypot(x1 - x0, y1 - y0) / 0.25f);
            for (int k = 0; k < n; k++) out.add(new float[]{x0 + (x1 - x0) * k / n, y0 + (y1 - y0) * k / n});
        }
        out.add(new float[]{xy[xy.length - 2], xy[xy.length - 1]});
        return out.toArray(new float[0][]);
    }

    static float[][] concat(float[][]... parts) {
        ArrayList<float[]> out = new ArrayList<>();
        for (float[][] p : parts) for (float[] q : p) out.add(q);
        return out.toArray(new float[0][]);
    }

    /** Arc around (cx, cy) with radius r from angle a0 to a1 (radians, math convention). */
    static float[][] arc(float cx, float cy, float r, float a0, float a1) {
        int n = (int) Math.max(8, Math.abs(a1 - a0) * r / 0.2f);
        float[][] out = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float a = a0 + (a1 - a0) * i / n;
            out[i] = new float[]{cx + r * (float) Math.cos(a), cy + r * (float) Math.sin(a)};
        }
        return out;
    }

    static float[][] pathFor(int stage) {
        switch (stage) {
            case MotoTrack.SLALOM: {
                ArrayList<Float> p = new ArrayList<>();
                p.add(0f); p.add(-6f); p.add(0f); p.add(2f);
                for (int i = 0; i < 9; i++) { p.add(i % 2 == 0 ? 1.3f : -1.3f); p.add(8 + i * 6.5f); }
                p.add(0f); p.add(66f); p.add(0f); p.add(75f);
                float[] a = new float[p.size()];
                for (int i = 0; i < a.length; i++) a[i] = p.get(i);
                return line(a);
            }
            case MotoTrack.EIGHT:
                return concat(line(0.6f, -6, 0.6f, 4),
                        arc(3.5f, 6, 2.9f, (float) Math.PI, (float) (Math.PI - 2 * Math.PI - 0.4)),
                        arc(-3.5f, 6, 2.9f, 0.4f, (float) (2 * Math.PI + 0.8)),
                        arc(3.5f, 6, 2.9f, (float) Math.PI, (float) (Math.PI - 2 * Math.PI)));
            case MotoTrack.BALANCE:
                return line(0, -5, 0, 30);
            case MotoTrack.UTURN:
                return concat(line(1.6f, -5, 2.2f, 1.5f, 2.2f, 4.6f), arc(0, 4.6f, 2.2f, 0, (float) Math.PI), line(-2.2f, 4.6f, -2.2f, -6f));
            case MotoTrack.ACCEL:
                return line(0, -2, 0, 90);
            case MotoTrack.OBSTACLE:
                return line(0, -4, 0.55f, 4, 0.55f, 26, 1.0f, 28.8f, 1.0f, 31.2f, 0.3f, 34.5f, 0f, 36f, 0f, 60f);
            default:
                return line(0, -2, 0, 80);
        }
    }

    static float speedFor(int stage, MotoTrack t) {
        switch (stage) {
            case MotoTrack.SLALOM: return 3.6f;
            case MotoTrack.EIGHT: return 2.3f;
            case MotoTrack.BALANCE: return 1.6f;
            case MotoTrack.UTURN: return 1.5f;
            case MotoTrack.ACCEL: return t.speedAt30 < 0 ? 13f : 0f;
            case MotoTrack.OBSTACLE: return 5.6f;
            default: return t.brakeLight ? 0f : 6f;
        }
    }

    /** Runs the course (or one stage) with the autopilot; returns the finished track. */
    static MotoTrack ride(int only) { return ride(only, false); }

    static MotoTrack ride(int only, boolean auto) {
        MotoTrack t = new MotoTrack(only < 0, only);
        t.auto = auto;
        t.helmet = true;
        t.gearOn = true;
        t.start();
        t.cmdEngine();
        t.cmdStand();
        t.update(0.02f);
        t.clutch = !auto;
        t.cmdShift(auto);           // manual: N -> 1 (down); automatic: N -> D (up)
        t.update(0.02f);
        assertEquals(1, t.gear);
        t.clutch = false;
        Pilot p = new Pilot(t);
        int stage = -1;
        float dt = 1 / 60f;
        for (int i = 0; i < 60 * 600 && !t.done; i++) {
            if (t.stage != stage) {
                stage = t.stage;
                p.set(pathFor(stage), 0);
                if (t.gear == 0) { t.clutch = !auto; t.cmdShift(auto); t.update(dt); }
            }
            t.clutch = false;
            p.target = speedFor(stage, t);
            if (stage == MotoTrack.ACCEL && t.speedAt30 >= 0 || stage == MotoTrack.BRAKE && t.brakeLight) {
                t.throttle = 0; t.frontBrake = 1; t.rearBrake = 0.8f; t.clutch = true;
                t.steer = 0;
            } else p.step(dt);
            if (!t.engineOn) { t.clutch = true; t.cmdEngine(); }
            if (auto && t.clutch) t.clutch = false;
            t.update(dt);
        }
        return t;
    }

    static String faults(MotoTrack t) {
        StringBuilder sb = new StringBuilder();
        for (MotoTrack.Fault f : t.faults) sb.append('[').append(f.stage).append(f.fail ? " FAIL " : " minor ").append(f.en).append("] ");
        return sb.toString();
    }

    @Test
    public void everyStageCanBePassed() {
        for (int s = 0; s < MotoTrack.STAGES; s++) {
            int passes = 0;
            String last = "";
            for (int run = 0; run < 5; run++) {
                MotoTrack t = ride(s);
                if (t.done && t.passed) passes++;
                else last = "done=" + t.done + " " + faults(t);
            }
            assertTrue("stage " + MotoTrack.name(s, true) + " passed only " + passes + "/5 " + last, passes >= 4);
        }
    }

    @Test
    public void fullCourseCanBePassed() {
        MotoTrack t = ride(-1);
        assertTrue("not finished " + faults(t), t.done);
        assertTrue(faults(t), t.passed);
        for (int s = 0; s < MotoTrack.STAGES; s++) assertTrue(t.stageDone[s]);
    }

    @Test
    public void automaticCourseCanBePassed() {
        int passes = 0;
        String last = "";
        for (int run = 0; run < 3; run++) {
            MotoTrack t = ride(-1, true);
            if (t.done && t.passed) passes++; else last = faults(t);
        }
        assertTrue("automatic passed " + passes + "/3 " + last, passes >= 2);
    }

    @Test
    public void automaticNeedsNoClutchAndCannotStall() {
        MotoTrack t = new MotoTrack(false, MotoTrack.BALANCE);
        t.auto = true;
        t.helmet = true;
        t.start();
        t.cmdEngine();
        t.cmdStand();
        t.update(0.02f);
        t.cmdShift(true);
        t.update(0.02f);
        assertEquals(1, t.gear);
        t.frontBrake = 1;
        for (int i = 0; i < 120; i++) t.update(1 / 60f);
        assertTrue(t.engineOn);
    }

    @Test
    public void standDownCutsEngineInGear() {
        MotoTrack t = new MotoTrack(false, MotoTrack.SLALOM);
        t.helmet = true;
        t.start();
        t.cmdEngine();
        t.update(0.02f);
        t.clutch = true;
        t.cmdShift(false);
        t.update(0.02f);
        t.clutch = false;
        t.update(0.02f);
        assertFalse(t.engineOn);
    }

    @Test
    public void shiftingWithoutClutchIsRefused() {
        MotoTrack t = new MotoTrack(false, MotoTrack.SLALOM);
        t.start();
        t.cmdEngine();
        t.update(0.02f);
        t.cmdShift(false);
        t.update(0.02f);
        assertEquals(0, t.gear);
    }

    @Test
    public void stoppingInSlalomIsFootDown() {
        MotoTrack t = new MotoTrack(false, MotoTrack.SLALOM);
        t.helmet = true;
        t.start();
        t.x = 1.3f;
        t.y = 10;
        t.stageTime = 2;
        for (int i = 0; i < 60; i++) t.update(1 / 60f);
        assertTrue(t.stageFailed[MotoTrack.SLALOM]);
    }

    @Test
    public void hittingAConeFails() {
        MotoTrack t = new MotoTrack(false, MotoTrack.SLALOM);
        t.helmet = true;
        t.start();
        t.x = 0;
        t.y = 7.5f;
        t.v = 3;
        t.update(1 / 60f);
        assertTrue(t.stageFailed[MotoTrack.SLALOM]);
        assertTrue(t.cones.get(0).down);
    }
}
