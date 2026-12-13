package com.maximasoft.direksiyon.engine;

/**
 * The learner's car. Steering is assisted (the car follows its lane), so the learner concentrates on
 * the rules: speed, signals, lane choice, mirrors, lights, gears and yielding.
 */
public final class Player extends Vehicle {
    // ---- inputs (written by the UI thread) ----
    public volatile float throttle, brake;
    public volatile boolean clutch;
    public volatile int pendingSteer;       // -1 left tap, +1 right tap
    public volatile boolean hornDown;

    // ---- car state ----
    public boolean engineOn, belt, handbrake = true, seatSet, mirrorsSet;
    public boolean manual;
    /** A2 motorcycle: belt = helmet, seatSet = protective gear, handbrake = side stand. */
    public boolean moto;
    public float frontBrake;               // moto: front brake lever (0..1); brake = rear brake pedal
    public int gear;                        // automatic: 0=P 1=R 2=N 3=D ; manual: -1=R 0=N 1..5
    public boolean lowBeam, highBeam;
    public int turnChoice = Path.STRAIGHT;  // chosen at the next junction
    public float rpm = 0;
    public float signalOnTime, signalOnDist;  // how long / how far the current signal has been on
    public float sinceMirror = 999f;
    public float laneChangeT;               // >0 while a lane change is in progress
    public float sinceLaneChange = 999f;
    public boolean atCurb;                  // parked at the curb
    public float accel = 2.6f, topSpeed = 46f;  // car spec (m/s², m/s)
    public float odometer;
    public float stillTime;

    public static final String[] AUTO_GEARS = {"P", "R", "N", "D"};
    private static final float[] GEAR_MAX = {0, 7, 13, 19, 26, 40};   // m/s per manual gear
    private static final float[] MOTO_GEAR_MAX = {0, 8, 13, 18, 24, 31, 45};
    public int maxGear() { return moto ? 6 : 5; }

    public Player() {
        isPlayer = true;
    }

    public boolean inDrive() { return manual ? gear >= 1 : gear == 3; }
    public boolean inReverse() { return manual ? gear == -1 : gear == 1; }
    public boolean inPark() { return !manual && !moto && gear == 0; }
    public boolean inNeutral() { return manual ? gear == 0 : gear == 2 || (moto && gear == 0); }

    public String gearLabel() {
        if (!manual) return AUTO_GEARS[gear];
        if (gear == -1) return "R";
        if (gear == 0) return "N";
        return String.valueOf(gear);
    }

    /**
     * Longitudinal physics. Returns a stall flag when a manual car stalls.
     */
    public boolean physics(float dt) {
        boolean stalled = false;
        float a = 0;
        float drag = 0.12f + 0.0009f * v * v;
        if (engineOn) {
            if (inDrive()) {
                float max = topSpeed;
                float acc = accel * (1f - Math.min(1f, v / max));
                if (manual) {
                    float[] gm = moto ? MOTO_GEAR_MAX : GEAR_MAX;
                    float gmax = gm[gear];
                    float lo = gear == 1 ? 0 : gm[gear - 1] * 0.45f;
                    if (clutch) acc = 0;
                    else if (v > gmax) acc = 0;
                    else if (v < lo) acc *= 0.25f;
                    rpm = (moto ? 1300 : 850) + Math.min(1f, v / gmax) * (moto ? 9000 : 5200);
                    if (!clutch) {
                        // stall: braking to a stop in gear, or pulling away in a high gear
                        if ((v < 1.0f && Math.max(brake, frontBrake) > 0.2f && gear >= 1) || (v < 2.0f && gear >= 3 && throttle > 0.1f)
                                || (moto && handbrake && gear >= 1)) {   // side-stand switch kills the engine in gear
                            stalled = true;
                        }
                    } else rpm = 900 + throttle * 2500;
                } else if (moto) {
                    // CVT scooter / automatic bike: engine revs with the throttle, centrifugal clutch
                    rpm = 1600 + throttle * 6500 + Math.min(1f, v / max) * 1500;
                    if (handbrake) stalled = true;      // side-stand switch
                } else {
                    rpm = 800 + (v / max) * 4000 + throttle * 1200;
                }
                a += throttle * acc;
                // automatic (and 1st gear) creep
                if (!clutch && (!manual && !moto || manual && gear == 1) && throttle < 0.05f && v < 1.7f && brake < 0.05f) a += 0.6f;
            } else if (inReverse()) {
                if (!(manual && clutch)) {
                    a -= throttle * 1.6f;
                    if (throttle < 0.05f && v > -1.0f && brake < 0.05f) a -= 0.4f;
                }
                rpm = 900 + throttle * 1800;
            } else {
                rpm = 850 + throttle * 4500;
            }
        } else {
            rpm = 0;
        }
        float stopForce = moto ? brake * 4.0f + frontBrake * 7.5f : brake * 8.5f + (handbrake ? 3.5f : 0f) + (inPark() ? 6f : 0f);
        if (v > 0) {
            v += (a - drag) * dt;
            v -= stopForce * dt;
            if (v < 0 && !inReverse()) v = 0;
        } else if (v < 0) {
            v += (a + drag) * dt;
            v += stopForce * dt;
            if (v > 0 && !inDrive()) v = 0;
        } else {
            // standing still: only move if drive force beats the brakes
            if (a > stopForce + 0.05f) v += (a - stopForce) * dt;
            else if (a < -(stopForce + 0.05f)) v += (a + stopForce) * dt;
        }
        if (v < -3f) v = -3f;
        braking = brake > 0.05f || frontBrake > 0.05f;
        if (stalled) {
            engineOn = false;
            v = 0;
        }
        return stalled;
    }

    /** Called with the lane-change progress; returns lateral offset target handling. */
    public void updateLateral(float dt) {
        float rate = atCurb || Math.abs(latTarget - lat) > 2f ? 1.6f : 1.6f;
        float d = latTarget - lat;
        float step = rate * dt * Math.max(0.3f, Math.min(1f, Math.abs(v) / 4f));
        if (Math.abs(v) < 0.2f) step = 0;
        if (Math.abs(d) <= step) lat = latTarget; else lat += Math.signum(d) * step;
        if (laneChangeT > 0) {
            laneChangeT -= dt;
            if (Math.abs(lat) < 0.05f) laneChangeT = 0;
        }
    }
}
