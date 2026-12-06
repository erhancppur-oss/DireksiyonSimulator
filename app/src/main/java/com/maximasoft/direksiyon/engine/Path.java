package com.maximasoft.direksiyon.engine;

import java.util.ArrayList;

/**
 * A drivable polyline: either a lane on a road segment or a connector through an intersection.
 * Vehicles store a path plus a distance {@code s} along it.
 */
public final class Path {
    public static final int LANE = 0, CONNECTOR = 1;
    public static final int STRAIGHT = 0, LEFT = 1, RIGHT = 2, UTURN = 3;

    public final int kind;
    public final float[] px, py, cum;
    public final float length;
    public int id;

    // lane data
    public RoadNetwork.Segment seg;
    public boolean forward;          // lane runs from seg.a to seg.b
    public int laneIdx, laneCount;   // 0 = inner (next to centre line), laneCount-1 = curb side
    public RoadNetwork.Arm toArm;    // arm of the destination node this lane arrives on
    public RoadNetwork.Arm fromArm;  // arm of the origin node this lane leaves from
    public float stopS;              // stop line position (front bumper must stay behind)
    public float railS = -1;         // where the lane crosses the railway (-1 = none)
    public RoadNetwork.LevelCrossing rail;
    public final ArrayList<CwRef> crosswalks = new ArrayList<>();
    public final ArrayList<Path> nexts = new ArrayList<>();

    // connector data
    public RoadNetwork.Node node;
    public Path from, to;
    public int turn = STRAIGHT;
    public int exitNo;               // roundabout exit number (1 = first exit)
    public boolean legal = true;     // lane-discipline legal (right turn from right lane etc.)
    public float ringStart = -1, ringEnd = -1, ringEntryAngle;

    public float limit = 50f;        // km/h
    public final ArrayList<Vehicle> vehicles = new ArrayList<>();

    public static final class CwRef {
        public final RoadNetwork.Crosswalk cw;
        public final float s;
        CwRef(RoadNetwork.Crosswalk cw, float s) { this.cw = cw; this.s = s; }
    }

    public Path(int kind, float[] xs, float[] ys) {
        this.kind = kind;
        px = xs;
        py = ys;
        cum = new float[xs.length];
        float acc = 0;
        for (int i = 1; i < xs.length; i++) {
            acc += (float) Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
            cum[i] = acc;
        }
        length = acc;
    }

    /** out = {x, y, tx, ty} at distance s (clamped, extrapolated linearly beyond the ends). */
    public void sample(float s, float[] out) {
        int n = px.length;
        int i;
        if (s <= 0) i = 0;
        else if (s >= length) i = n - 2;
        else {
            int lo = 0, hi = n - 1;
            while (hi - lo > 1) {
                int mid = (lo + hi) >>> 1;
                if (cum[mid] <= s) lo = mid; else hi = mid;
            }
            i = lo;
        }
        float seglen = cum[i + 1] - cum[i];
        float dx = px[i + 1] - px[i], dy = py[i + 1] - py[i];
        float tx = seglen > 1e-4f ? dx / seglen : 1, ty = seglen > 1e-4f ? dy / seglen : 0;
        float t = s - cum[i];
        out[0] = px[i] + tx * t;
        out[1] = py[i] + ty * t;
        out[2] = tx;
        out[3] = ty;
    }

    public boolean isLane() { return kind == LANE; }

    /** Next connector from this lane for a wanted turn; legal ones preferred. */
    public Path findNext(int wantTurn, boolean legalOnly) {
        Path best = null;
        for (Path c : nexts) {
            if (c.turn != wantTurn) continue;
            if (c.legal) return c;
            if (!legalOnly && best == null) best = c;
        }
        return best;
    }

    /** For roundabouts: connector to a given outgoing segment. */
    public Path nextTo(RoadNetwork.Arm out, boolean legalOnly) {
        Path best = null;
        for (Path c : nexts) {
            if (c.to.fromArm != out) continue;
            if (c.legal) return c;
            if (!legalOnly && best == null) best = c;
        }
        return best;
    }

    public static String turnName(int t, boolean en) {
        if (!en) return turnName(t);
        switch (t) {
            case LEFT: return "left";
            case RIGHT: return "right";
            case UTURN: return "back";
            default: return "straight";
        }
    }

    public static String turnName(int t) {
        switch (t) {
            case LEFT: return "sola";
            case RIGHT: return "sağa";
            case UTURN: return "geri";
            default: return "düz";
        }
    }
}
