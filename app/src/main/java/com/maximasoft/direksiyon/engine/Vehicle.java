package com.maximasoft.direksiyon.engine;

/** Any car on the road network (AI traffic or the player). s = centre of the car along its path. */
public class Vehicle {
    public static final int SIG_NONE = 0, SIG_LEFT = 1, SIG_RIGHT = 2, SIG_HAZARD = 3;

    public Path path, next;
    public float s, v;              // m/s
    public float lat;               // lateral offset (+ = right of lane centre), used for lane change / curb
    public float latTarget;
    public float len = 4.3f, width = 1.8f;
    public int model;               // CarModels id
    public float[] color = {0.8f, 0.1f, 0.1f};
    public boolean emergency, isPlayer, isBus;
    public int signal;
    public boolean braking;

    // world pose (computed by place())
    public float x, y, hx = 1, hy, heading;
    public float wheelSpin;
    /** Render-only: height above the road and nose-up pitch in degrees (tow truck scene). */
    public float lift, pitch;

    // AI state
    public float desired;           // personal speed factor
    public float waitTime;
    public boolean stoppedAtLine;
    public boolean dead;
    public float life;

    private final float[] tmp = new float[4];
    private final float[] tmp2 = new float[4];

    public void place() {
        path.sample(s, tmp);
        float back = Math.min(1.5f, len * 0.35f);
        // heading from a point ahead and behind for smooth turns
        float sa = s + back, sb = s - back;
        sampleChain(sa, tmp2);
        float ax = tmp2[0], ay = tmp2[1];
        sampleChain(sb, tmp2);
        float bx = tmp2[0], by = tmp2[1];
        float dx = ax - bx, dy = ay - by;
        float l = (float) Math.hypot(dx, dy);
        if (l > 1e-3f) { hx = dx / l; hy = dy / l; } else { hx = tmp[2]; hy = tmp[3]; }
        float rx = tmp[3], ry = -tmp[2];     // right normal of the path tangent
        x = tmp[0] + rx * lat;
        y = tmp[1] + ry * lat;
        heading = (float) Math.atan2(hy, hx);
    }

    /** Samples s on the current path, continuing onto next/previous path when out of range. */
    private void sampleChain(float q, float[] out) {
        if (q > path.length && next != null) {
            next.sample(q - path.length, out);
        } else if (q < 0 && path.kind == Path.CONNECTOR && path.from != null) {
            path.from.sample(path.from.length + q, out);
        } else if (q < 0 && path.kind == Path.LANE && prevConnector != null) {
            prevConnector.sample(prevConnector.length + q, out);
        } else {
            path.sample(q, out);
        }
        // apply lateral offset to keep heading consistent during lane changes
        float rx = out[3], ry = -out[2];
        out[0] += rx * lat;
        out[1] += ry * lat;
    }

    public Path prevConnector;

    public float front() { return s + len / 2; }
    public float kmh() { return v * 3.6f; }

    /** Moves to the next path when s passes the end. Returns true if path changed. */
    public boolean advancePath() {
        if (s <= path.length) return false;
        if (next == null) return false;
        float over = s - path.length;
        path.vehicles.remove(this);
        if (path.kind == Path.CONNECTOR) prevConnector = path;
        path = next;
        path.vehicles.add(this);
        next = null;
        s = over;
        return true;
    }

    public void setPath(Path p, float s0) {
        if (path != null) path.vehicles.remove(this);
        path = p;
        s = s0;
        next = null;
        prevConnector = null;
        p.vehicles.add(this);
    }

    public void remove() {
        if (path != null) path.vehicles.remove(this);
        dead = true;
    }
}
