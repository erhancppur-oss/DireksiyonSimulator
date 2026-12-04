package com.maximasoft.direksiyon.engine;

/** A pedestrian waiting at / walking over a crosswalk, or strolling on the sidewalk. */
public final class Pedestrian {
    public static final int WAIT = 0, CROSS = 1, DONE = 2, STROLL = 3;

    public RoadNetwork.Crosswalk cw;
    public int state;
    public float t;            // 0..1 across the crosswalk (or along a sidewalk for STROLL)
    public float dir = 1;      // +1 = from t=0 to t=1
    public float speed = 1.3f;
    public float offset;       // along-road offset on the crosswalk
    public float wait;
    public boolean child, forced;
    public float x, y, heading, phase;
    public float[] shirt = {0.2f, 0.4f, 0.8f}, pants = {0.2f, 0.2f, 0.25f};
    public int skin;

    // stroll data
    public float sx0, sy0, sx1, sy1;

    public void place() {
        if (state == STROLL) {
            x = sx0 + (sx1 - sx0) * t;
            y = sy0 + (sy1 - sy0) * t;
            float dx = (sx1 - sx0) * dir, dy = (sy1 - sy0) * dir;
            heading = (float) Math.atan2(dy, dx);
            return;
        }
        float px = cw.ay, py = -cw.ax;        // across direction
        float a = (t - 0.5f) * 2 * cw.half;
        x = cw.cx + px * a + cw.ax * offset;
        y = cw.cy + py * a + cw.ay * offset;
        heading = (float) Math.atan2(py * dir, px * dir);
    }

    /** Signed across-position in metres (same frame as Crosswalk.across). */
    public float acrossPos() { return (t - 0.5f) * 2 * cw.half; }

    public boolean onRoad() {
        if (state != CROSS) return false;
        float a = Math.abs(acrossPos());
        return a < cw.half - 1.0f;
    }
}
