package com.maximasoft.direksiyon.engine;

import java.util.ArrayList;

/** Right-of-way logic (Türkiye) shared by AI traffic and the rule checker. */
public final class Priority {
    private Priority() {}

    /**
     * Returns a vehicle that has priority over {@code me} when {@code me} enters {@code conn}, or null.
     * strict = AI decisions (cautious); !strict = rule check for the learner (only clear conflicts).
     */
    public static Vehicle conflict(Vehicle me, Path conn, boolean strict) {
        RoadNetwork.Node nd = conn.node;
        RoadNetwork.Arm myArm = conn.from.toArm;
        float near = strict ? 40f : 22f;
        float minV = strict ? 1.0f : 2.5f;
        switch (nd.control) {
            case ROUNDABOUT:
                return ringConflict(me, conn, strict);
            case SIGNAL: {
                if (conn.turn == Path.LEFT) return oncoming(me, nd, myArm, near, minV, strict);
                return null;
            }
            case STOP:
            case YIELD: {
                if (myArm.major) {
                    if (conn.turn == Path.LEFT) return oncoming(me, nd, myArm, near, minV, strict);
                    return null;
                }
                for (RoadNetwork.Arm a : nd.arms) {
                    if (a == myArm || !a.major) continue;
                    Vehicle v = approaching(me, a, near + 10, minV, strict ? 6f : 0f, strict ? 7f : 3.2f);
                    if (v != null) return v;
                }
                return inside(me, nd, myArm, strict ? 30f : 12f);
            }
            case UNCONTROLLED: {
                float d0x = -myArm.ux, d0y = -myArm.uy;
                float rx = d0y, ry = -d0x;   // right of my travel direction
                for (RoadNetwork.Arm a : nd.arms) {
                    if (a == myArm) continue;
                    if (a.ux * rx + a.uy * ry > 0.7f) {
                        Vehicle v = approaching(me, a, near - 6, strict ? 0.0f : minV, strict ? 14f : 0f, strict ? 7f : 3.2f);
                        if (v != null) return v;
                    }
                }
                if (conn.turn == Path.LEFT) {
                    Vehicle v = oncoming(me, nd, myArm, near - 6, minV, strict);
                    if (v != null) return v;
                }
                return inside(me, nd, myArm, strict ? 30f : 10f);
            }
            default:
                return null;
        }
    }

    /** Vehicle on an arm heading into the node within maxDist (moving faster than minV, or waiting close to the line). */
    static Vehicle approaching(Vehicle me, RoadNetwork.Arm a, float maxDist, float minV, float waitingDist, float maxTta) {
        for (Path lane : a.in) {
            ArrayList<Vehicle> vs = lane.vehicles;
            for (int i = 0; i < vs.size(); i++) {
                Vehicle o = vs.get(i);
                if (o == me) continue;
                float d = lane.length - o.front();
                if (d < 0) d = 0;
                if (d < maxDist && (o.v > minV || d < waitingDist)) {
                    // time-to-arrival check: far, slow cars do not block
                    if (o.v > 0.5f && d / o.v > maxTta) continue;
                    return o;
                }
            }
        }
        return null;
    }

    private static Vehicle oncoming(Vehicle me, RoadNetwork.Node nd, RoadNetwork.Arm myArm, float near, float minV, boolean strict) {
        for (RoadNetwork.Arm a : nd.arms) {
            if (a.ux * myArm.ux + a.uy * myArm.uy < -0.7f) {
                // opposite arm: is anyone coming or already crossing straight?
                for (Path lane : a.in) {
                    for (Vehicle o : lane.vehicles) {
                        if (o == me) continue;
                        float d = lane.length - o.front();
                        boolean goingLeft = o.next != null && o.next.turn == Path.LEFT;
                        if (goingLeft) continue;
                        if (d < near && o.v > minV) {
                            if (d / Math.max(0.5f, o.v) > (strict ? 5f : 2.2f)) continue;
                            // red light for them? then they are not coming
                            if (nd.signal != null) {
                                int st = nd.signal.state(a.group);
                                if (st == Signal.RED || st == Signal.RED_AMBER) continue;
                            }
                            return o;
                        }
                    }
                }
                for (Path c : nd.connectors) {
                    if (c.from.toArm != a || c.turn == Path.LEFT) continue;
                    for (Vehicle o : c.vehicles) if (o != me && o.s < c.length * 0.6f) return o;
                }
            }
        }
        return null;
    }

    private static Vehicle inside(Vehicle me, RoadNetwork.Node nd, RoadNetwork.Arm myArm, float radius) {
        for (Path c : nd.connectors) {
            if (c.from.toArm == myArm) continue;
            for (Vehicle o : c.vehicles) {
                if (o == me) continue;
                if (o.s > c.length - 2f) continue;
                float dx = o.x - me.x, dy = o.y - me.y;
                if (dx * dx + dy * dy < radius * radius) return o;
            }
        }
        return null;
    }

    private static Vehicle ringConflict(Vehicle me, Path conn, boolean strict) {
        return ringConflict(me, conn, strict, strict ? 2.1f : 0.95f);
    }

    /** Vehicle circulating in the roundabout that would reach my entry point (angle window upstream). */
    static Vehicle ringConflict(Vehicle me, Path conn, boolean strict, float window) {
        RoadNetwork.Node nd = conn.node;
        float entry = conn.ringEntryAngle;
        for (Path c : nd.connectors) {
            for (Vehicle o : c.vehicles) {
                if (o == me) continue;
                if (o.s < c.ringStart - 2f || o.s > c.ringEnd) continue;
                float ang = (float) Math.atan2(o.y - nd.y, o.x - nd.x);
                float diff = RoadNetwork.norm(entry - ang);
                if (diff > 0.05f && diff < window) return o;
                if (strict && (diff <= 0.05f || diff > 2 * Math.PI - 0.45f)) return o;   // just passing the entry: let it clear
                if (!strict && (diff < 0.12f || diff > 2 * Math.PI - 0.15f)) return o;
            }
        }
        return null;
    }
}
