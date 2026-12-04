package com.maximasoft.direksiyon.engine;

import java.util.ArrayList;

/**
 * The exam course: a 5x5 grid town with two divided avenues (2+2 lanes with a median),
 * a modern roundabout, signalised junctions, STOP / YIELD junctions, uncontrolled junctions
 * (right-hand priority), a guarded level crossing, a school zone, a hospital zone, a bus stop and
 * parking bays. World coordinates: x = east, y = north, metres. Traffic drives on the right.
 */
public final class RoadNetwork {
    public static final float B = 150f;          // block pitch
    public static final float W = 3.5f;          // lane width
    public static final float MEDIAN = 2.4f;     // avenue median width
    public static final float SIDEWALK = 4f;
    public static final int N = 5;
    public static final float RAIL_Y = 75f;

    public enum Control { NONE, SIGNAL, STOP, YIELD, UNCONTROLLED, ROUNDABOUT }

    public static final int SIGN_NONE = 0, SIGN_STOP = 1, SIGN_YIELD = 2, SIGN_MAJOR = 3;

    public static final class Node {
        public int id, gi, gj;
        public float x, y, r;
        public Control control = Control.NONE;
        public boolean majorHorizontal;
        public final ArrayList<Arm> arms = new ArrayList<>();
        public final ArrayList<Path> connectors = new ArrayList<>();
        public Signal signal;
        public final float ringR = 14.5f, islandR = 9f;

        public Arm armOf(Segment s) {
            for (Arm a : arms) if (a.seg == s) return a;
            return null;
        }

        public String typeName() {
            switch (control) {
                case SIGNAL: return "ışıklı kavşak";
                case STOP: return "DUR levhalı kavşak";
                case YIELD: return "YOL VER levhalı kavşak";
                case UNCONTROLLED: return "kontrolsüz kavşak";
                case ROUNDABOUT: return "dönel kavşak";
                default: return "yol kıvrımı";
            }
        }
    }

    public static final class Arm {
        public Node node, other;
        public Segment seg;
        public float ux, uy, angle;      // unit vector from node towards the arm's far end
        public Path[] in, out;           // lanes arriving at / leaving the node on this arm
        public int sign = SIGN_NONE;
        public boolean major;
        public int group;                // signal group (0 = east-west, 1 = north-south)
        public Crosswalk cw;
    }

    public static final class Segment {
        public int id;
        public Node a, b;
        public int lanes;
        public float limit;
        public boolean avenue, school, hospital, busStop;
        public float hw, len, ux, uy, nx, ny;
        public Path[] ab, ba;
        public float parkFrom = -1, parkTo = -1;   // parking bays on the A->B side (s along the lane)
        public float busFrom = -1, busTo = -1;     // bus stop on the A->B side
        public final ArrayList<Crosswalk> crosswalks = new ArrayList<>();
        public LevelCrossing rail;
        public String name = "";

        public float laneOff(int k) { return (avenue ? MEDIAN / 2 : 0) + (k + 0.5f) * W; }
        public boolean vertical() { return Math.abs(uy) > Math.abs(ux); }
    }

    public static final class Crosswalk {
        public int id;
        public float cx, cy, ax, ay, half;   // a = unit along the road; across = (ay, -ax)
        public boolean signalized, school, midblock;
        public Arm arm;
        public Segment seg;
        public final ArrayList<Pedestrian> peds = new ArrayList<>();
        public float spawnTimer = 3f;
        public float along(float x, float y) { return (x - cx) * ax + (y - cy) * ay; }
        public float across(float x, float y) { return (x - cx) * ay - (y - cy) * ax; }
    }

    public static final class LevelCrossing {
        public Segment seg;
        public float x, y;
        public float barrier;      // 0 open .. 1 closed
        public boolean warning;    // lights flashing
    }

    public final ArrayList<Node> nodes = new ArrayList<>();
    public final ArrayList<Segment> segments = new ArrayList<>();
    public final ArrayList<Path> lanes = new ArrayList<>();
    public final ArrayList<Path> connectors = new ArrayList<>();
    public final ArrayList<Crosswalk> crosswalks = new ArrayList<>();
    public final ArrayList<LevelCrossing> rails = new ArrayList<>();
    private int pathIds;

    public Node node(int i, int j) { return nodes.get(j * N + i); }

    public Segment segment(int i0, int j0, int i1, int j1) {
        Node a = node(i0, j0), b = node(i1, j1);
        for (Segment s : segments) if ((s.a == a && s.b == b) || (s.a == b && s.b == a)) return s;
        return null;
    }

    /** Lanes of a segment in the direction that leaves node (i0,j0). */
    public Path[] lanesFrom(int i0, int j0, int i1, int j1) {
        Segment s = segment(i0, j0, i1, j1);
        return s.a == node(i0, j0) ? s.ab : s.ba;
    }

    public static RoadNetwork build() {
        RoadNetwork n = new RoadNetwork();
        n.make();
        return n;
    }

    private void make() {
        for (int j = 0; j < N; j++)
            for (int i = 0; i < N; i++) {
                Node nd = new Node();
                nd.id = nodes.size();
                nd.gi = i;
                nd.gj = j;
                nd.x = i * B;
                nd.y = j * B;
                nodes.add(nd);
            }
        for (int j = 0; j < N; j++)
            for (int i = 0; i < N - 1; i++) addSegment(node(i, j), node(i + 1, j), j == 2);
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N - 1; j++) addSegment(node(i, j), node(i, j + 1), i == 2);

        // ---- speed limits and special zones ----
        for (Segment s : segments) {
            s.limit = s.avenue ? 70 : 50;
            if (!s.vertical() && s.a.gj == 4) s.limit = 30;   // residential street
        }
        Segment railAve = segment(2, 0, 2, 1);
        railAve.limit = 50;
        Segment school = segment(0, 3, 1, 3);
        school.school = true; school.limit = 30; school.name = "Okul bölgesi";
        Segment hosp = segment(3, 3, 4, 3);
        hosp.hospital = true; hosp.limit = 30; hosp.name = "Hastane bölgesi";
        Segment park = segment(3, 4, 4, 4);
        park.name = "Park alanı";

        // ---- junction controls ----
        node(2, 2).control = Control.ROUNDABOUT;
        int[][] sig = {{1, 2}, {3, 2}, {2, 1}, {2, 3}};
        for (int[] p : sig) node(p[0], p[1]).control = Control.SIGNAL;
        setCtl(0, 2, Control.STOP, true);
        setCtl(4, 2, Control.YIELD, true);
        setCtl(2, 0, Control.YIELD, false);
        setCtl(2, 4, Control.STOP, false);
        setCtl(1, 1, Control.UNCONTROLLED, true);
        setCtl(3, 3, Control.UNCONTROLLED, true);
        setCtl(1, 3, Control.STOP, true);
        setCtl(3, 1, Control.YIELD, true);
        setCtl(0, 1, Control.YIELD, false);
        setCtl(0, 3, Control.UNCONTROLLED, false);
        setCtl(4, 1, Control.STOP, false);
        setCtl(4, 3, Control.YIELD, false);
        setCtl(1, 0, Control.YIELD, true);
        setCtl(3, 0, Control.STOP, true);
        setCtl(1, 4, Control.UNCONTROLLED, true);
        setCtl(3, 4, Control.YIELD, true);

        // ---- node radius and arms ----
        for (Node nd : nodes) {
            float maxHw = 0;
            for (Arm a : nd.arms) maxHw = Math.max(maxHw, a.seg.hw);
            nd.r = nd.control == Control.ROUNDABOUT ? 25f : maxHw + (nd.arms.size() <= 2 ? 2.5f : 3.5f);
            for (Arm a : nd.arms) {
                a.angle = (float) Math.atan2(a.uy, a.ux);
                a.group = Math.abs(a.ux) > Math.abs(a.uy) ? 0 : 1;
                boolean horiz = Math.abs(a.ux) > Math.abs(a.uy);
                a.major = horiz == nd.majorHorizontal;
                if (nd.control == Control.STOP || nd.control == Control.YIELD) {
                    a.sign = a.major ? SIGN_MAJOR : (nd.control == Control.STOP ? SIGN_STOP : SIGN_YIELD);
                }
            }
            if (nd.control == Control.SIGNAL) nd.signal = new Signal(nd.id * 7.3f);
        }

        // ---- lanes ----
        for (Segment s : segments) buildLanes(s);

        // ---- crosswalks ----
        for (Node nd : nodes) {
            if (nd.control != Control.SIGNAL && nd.control != Control.ROUNDABOUT) continue;
            for (Arm a : nd.arms) {
                Crosswalk c = new Crosswalk();
                c.cx = nd.x + a.ux * (nd.r + 4);
                c.cy = nd.y + a.uy * (nd.r + 4);
                c.ax = a.ux;
                c.ay = a.uy;
                c.half = a.seg.hw + 1.2f;
                c.signalized = nd.control == Control.SIGNAL;
                c.arm = a;
                c.seg = a.seg;
                a.cw = c;
                addCrosswalk(c);
            }
        }
        midblock(school, true);
        midblock(segment(0, 2, 1, 2), false);
        midblock(segment(2, 3, 2, 4), false);
        midblock(segment(3, 1, 4, 1), false);
        midblock(segment(1, 1, 1, 2), false);
        midblock(hosp, false);

        // ---- parking + bus stop on the A->B side of the park street (heading east) ----
        Path pl = park.ab[0];
        park.parkFrom = pl.length * 0.30f;
        park.parkTo = pl.length * 0.58f;
        park.busStop = true;
        park.busFrom = pl.length * 0.72f;
        park.busTo = pl.length * 0.86f;

        // ---- railway ----
        for (int i = 0; i < N; i++) {
            Segment s = segment(i, 0, i, 1);
            LevelCrossing lc = new LevelCrossing();
            lc.seg = s;
            lc.x = s.a.x;
            lc.y = RAIL_Y;
            s.rail = lc;
            rails.add(lc);
            for (Path p : s.ab) { p.railS = RAIL_Y - p.py[0]; p.rail = lc; }
            for (Path p : s.ba) { p.railS = p.py[0] - RAIL_Y; p.rail = lc; }
        }

        // ---- crosswalk refs on lanes ----
        for (Path p : lanes) {
            float dx = p.px[1] - p.px[0], dy = p.py[1] - p.py[0];
            float l = p.length;
            for (Crosswalk c : p.seg.crosswalks) {
                float s = ((c.cx - p.px[0]) * dx + (c.cy - p.py[0]) * dy) / l;
                if (s > -3 && s < l + 3) p.crosswalks.add(new Path.CwRef(c, s));
            }
        }

        // ---- connectors ----
        for (Node nd : nodes) buildConnectors(nd);
    }

    private void setCtl(int i, int j, Control c, boolean majorH) {
        Node n = node(i, j);
        n.control = c;
        n.majorHorizontal = majorH;
    }

    private void addSegment(Node a, Node b, boolean avenue) {
        Segment s = new Segment();
        s.id = segments.size();
        s.a = a;
        s.b = b;
        s.avenue = avenue;
        s.lanes = avenue ? 2 : 1;
        s.hw = (avenue ? MEDIAN / 2 : 0) + s.lanes * W;
        s.len = (float) Math.hypot(b.x - a.x, b.y - a.y);
        s.ux = (b.x - a.x) / s.len;
        s.uy = (b.y - a.y) / s.len;
        s.nx = s.uy;      // right-hand normal of A->B
        s.ny = -s.ux;
        segments.add(s);
        Arm aa = new Arm();
        aa.node = a; aa.other = b; aa.seg = s; aa.ux = s.ux; aa.uy = s.uy;
        a.arms.add(aa);
        Arm ab = new Arm();
        ab.node = b; ab.other = a; ab.seg = s; ab.ux = -s.ux; ab.uy = -s.uy;
        b.arms.add(ab);
    }

    private void buildLanes(Segment s) {
        Arm armA = s.a.armOf(s), armB = s.b.armOf(s);
        s.ab = new Path[s.lanes];
        s.ba = new Path[s.lanes];
        for (int k = 0; k < s.lanes; k++) {
            float off = s.laneOff(k);
            float x0 = s.a.x + s.ux * s.a.r + s.nx * off, y0 = s.a.y + s.uy * s.a.r + s.ny * off;
            float x1 = s.b.x - s.ux * s.b.r + s.nx * off, y1 = s.b.y - s.uy * s.b.r + s.ny * off;
            Path p = new Path(Path.LANE, new float[]{x0, x1}, new float[]{y0, y1});
            initLane(p, s, true, k, armB, armA);
            s.ab[k] = p;
            float bx0 = s.b.x - s.ux * s.b.r - s.nx * off, by0 = s.b.y - s.uy * s.b.r - s.ny * off;
            float bx1 = s.a.x + s.ux * s.a.r - s.nx * off, by1 = s.a.y + s.uy * s.a.r - s.ny * off;
            Path q = new Path(Path.LANE, new float[]{bx0, bx1}, new float[]{by0, by1});
            initLane(q, s, false, k, armA, armB);
            s.ba[k] = q;
        }
        armA.out = s.ab; armA.in = s.ba;
        armB.out = s.ba; armB.in = s.ab;
    }

    private void initLane(Path p, Segment s, boolean fwd, int k, Arm toArm, Arm fromArm) {
        p.id = pathIds++;
        p.seg = s;
        p.forward = fwd;
        p.laneIdx = k;
        p.laneCount = s.lanes;
        p.toArm = toArm;
        p.fromArm = fromArm;
        p.limit = s.limit;
        boolean needsStop = toArm.node.control != Control.NONE && !(toArm.major && toArm.node.control != Control.SIGNAL && toArm.node.control != Control.ROUNDABOUT);
        p.stopS = needsStop ? p.length - 7.5f : p.length;
        lanes.add(p);
    }

    private void midblock(Segment s, boolean school) {
        Crosswalk c = new Crosswalk();
        c.cx = (s.a.x + s.b.x) / 2;
        c.cy = (s.a.y + s.b.y) / 2;
        c.ax = s.ux;
        c.ay = s.uy;
        c.half = s.hw + 1.2f;
        c.seg = s;
        c.midblock = true;
        c.school = school;
        addCrosswalk(c);
    }

    private void addCrosswalk(Crosswalk c) {
        c.id = crosswalks.size();
        crosswalks.add(c);
        c.seg.crosswalks.add(c);
    }

    private void buildConnectors(Node nd) {
        boolean ring = nd.control == Control.ROUNDABOUT;
        for (Arm ai : nd.arms) {
            for (Path in : ai.in) {
                for (Arm ao : nd.arms) {
                    if (ao == ai && !ring) continue;
                    float d0x = -ai.ux, d0y = -ai.uy, d1x = ao.ux, d1y = ao.uy;
                    float cross = d0x * d1y - d0y * d1x, dot = d0x * d1x + d0y * d1y;
                    int turn;
                    if (ao == ai) turn = Path.UTURN;
                    else if (dot > 0.7f) turn = Path.STRAIGHT;
                    else turn = cross > 0 ? Path.LEFT : Path.RIGHT;
                    int inCount = ai.in.length, outCount = ao.out.length, k = in.laneIdx;
                    int m;
                    boolean legal;
                    if (ring) {
                        m = outCount - 1;
                        legal = true;
                    } else if (turn == Path.RIGHT) {
                        m = outCount - 1;
                        legal = k == inCount - 1;
                    } else if (turn == Path.LEFT) {
                        m = 0;
                        legal = k == 0;
                    } else {
                        m = Math.min(k, outCount - 1);
                        legal = true;
                    }
                    Path out = ao.out[m];
                    Path c = ring ? ringPath(nd, ai, ao, in, out) : bezierPath(in, out);
                    c.id = pathIds++;
                    c.node = nd;
                    c.from = in;
                    c.to = out;
                    c.turn = turn;
                    c.legal = legal;
                    c.limit = in.limit;
                    if (ring) {
                        c.exitNo = exitNumber(nd, ai, ao);
                        c.turn = turn;
                    }
                    in.nexts.add(c);
                    nd.connectors.add(c);
                    connectors.add(c);
                }
            }
        }
    }

    private static int exitNumber(Node nd, Arm ai, Arm ao) {
        float base = ai.angle;
        float target = norm(ao.angle - base);
        if (target <= 0.01f) target += (float) (2 * Math.PI);
        int n = 0;
        for (Arm a : nd.arms) {
            if (a == ai) continue;
            float d = norm(a.angle - base);
            if (d <= target + 0.01f) n++;
        }
        return ao == ai ? nd.arms.size() : n;
    }

    static float norm(float a) {
        float tp = (float) (2 * Math.PI);
        a %= tp;
        if (a < 0) a += tp;
        return a;
    }

    private static Path bezierPath(Path in, Path out) {
        float p0x = in.px[1], p0y = in.py[1];
        float d0x = (in.px[1] - in.px[0]) / in.length, d0y = (in.py[1] - in.py[0]) / in.length;
        float p1x = out.px[0], p1y = out.py[0];
        float d1x = (out.px[1] - out.px[0]) / out.length, d1y = (out.py[1] - out.py[0]) / out.length;
        float cross = d0x * d1y - d0y * d1x;
        int n = 14;
        float[] xs = new float[n + 1], ys = new float[n + 1];
        if (Math.abs(cross) < 0.2f) {
            for (int i = 0; i <= n; i++) {
                float t = i / (float) n;
                // smooth lateral blend for lane shifts while going straight
                float e = t * t * (3 - 2 * t);
                float lx = p0x + d0x * t * dist(p0x, p0y, p1x, p1y);
                float ly = p0y + d0y * t * dist(p0x, p0y, p1x, p1y);
                float tx = p1x - d0x * (1 - t) * dist(p0x, p0y, p1x, p1y);
                float ty = p1y - d0y * (1 - t) * dist(p0x, p0y, p1x, p1y);
                xs[i] = lx + (tx - lx) * e;
                ys[i] = ly + (ty - ly) * e;
            }
        } else {
            // control point = intersection of the two tangent rays
            float rx = p1x - p0x, ry = p1y - p0y;
            float t = (rx * d1y - ry * d1x) / cross;
            float cx = p0x + d0x * t, cy = p0y + d0y * t;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, iu = 1 - u;
                xs[i] = iu * iu * p0x + 2 * iu * u * cx + u * u * p1x;
                ys[i] = iu * iu * p0y + 2 * iu * u * cy + u * u * p1y;
            }
        }
        return new Path(Path.CONNECTOR, xs, ys);
    }

    private static float dist(float ax, float ay, float bx, float by) { return (float) Math.hypot(bx - ax, by - ay); }

    /** Counter-clockwise path around the roundabout island (right-hand traffic). */
    private static Path ringPath(Node nd, Arm ai, Arm ao, Path in, Path out) {
        float R = nd.ringR;
        float aIn = (float) Math.atan2(in.py[1] - nd.y, in.px[1] - nd.x);
        float aOut = (float) Math.atan2(out.py[0] - nd.y, out.px[0] - nd.x);
        float a0 = ai.angle + 0.42f;
        float a1 = ao.angle - 0.42f;
        while (a1 <= a0 + 0.2f) a1 += (float) (2 * Math.PI);
        ArrayList<float[]> pts = new ArrayList<>();
        pts.add(new float[]{in.px[1], in.py[1]});
        // entry curve: from lane end into the ring
        float ex = nd.x + (float) Math.cos(a0) * R, ey = nd.y + (float) Math.sin(a0) * R;
        float mx = (in.px[1] + ex) / 2 + (float) Math.cos(aIn) * 1.5f, my = (in.py[1] + ey) / 2 + (float) Math.sin(aIn) * 1.5f;
        pts.add(new float[]{mx, my});
        int ringFirst = pts.size();
        int steps = Math.max(3, (int) ((a1 - a0) / 0.14f));
        for (int i = 0; i <= steps; i++) {
            float a = a0 + (a1 - a0) * i / steps;
            pts.add(new float[]{nd.x + (float) Math.cos(a) * R, nd.y + (float) Math.sin(a) * R});
        }
        int ringLast = pts.size() - 1;
        float qx = nd.x + (float) Math.cos(a1) * R, qy = nd.y + (float) Math.sin(a1) * R;
        float nx = (qx + out.px[0]) / 2 + (float) Math.cos(aOut) * 1.5f, ny = (qy + out.py[0]) / 2 + (float) Math.sin(aOut) * 1.5f;
        pts.add(new float[]{nx, ny});
        pts.add(new float[]{out.px[0], out.py[0]});
        float[] xs = new float[pts.size()], ys = new float[pts.size()];
        for (int i = 0; i < xs.length; i++) { xs[i] = pts.get(i)[0]; ys[i] = pts.get(i)[1]; }
        Path p = new Path(Path.CONNECTOR, xs, ys);
        p.ringStart = p.cum[ringFirst];
        p.ringEnd = p.cum[ringLast];
        p.ringEntryAngle = a0;
        return p;
    }
}
