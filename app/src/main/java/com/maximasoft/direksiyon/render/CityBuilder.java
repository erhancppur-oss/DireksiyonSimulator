package com.maximasoft.direksiyon.render;

import com.maximasoft.direksiyon.engine.Path;
import com.maximasoft.direksiyon.engine.RoadNetwork;
import com.maximasoft.direksiyon.engine.RoadNetwork.Arm;
import com.maximasoft.direksiyon.engine.RoadNetwork.Node;
import com.maximasoft.direksiyon.engine.RoadNetwork.Segment;

import java.util.ArrayList;
import java.util.Random;

/**
 * Builds the static town geometry from the road network: roads, markings, sidewalks, buildings,
 * trees, street lights, signs, traffic-light poles, the railway and landmarks.
 * All inputs are world coordinates (x = east, n = north); output is GL space (z = -n).
 */
public final class CityBuilder {
    public final MeshBuilder asphalt = new MeshBuilder(), sidewalk = new MeshBuilder(), grass = new MeshBuilder(),
            plain = new MeshBuilder(), signs = new MeshBuilder(), roof = new MeshBuilder(), shops = new MeshBuilder(),
            concrete = new MeshBuilder(), glow = new MeshBuilder(), pools = new MeshBuilder();
    public final MeshBuilder[] facades = new MeshBuilder[5];

    /** Traffic light lamps: node, group, GL position, facing (world fx, fn). */
    public static final class Lamp {
        public Node node;
        public int group;
        public float x, y, z, fx, fn;
    }

    public static final class Barrier {
        public RoadNetwork.LevelCrossing lc;
        public float px, pn, dx, dn, len;   // pivot (world), horizontal direction when closed, length
    }

    public final ArrayList<Lamp> lamps = new ArrayList<>();
    public final ArrayList<Barrier> barriers = new ArrayList<>();
    public final ArrayList<float[]> railLights = new ArrayList<>();   // {x, y, z, fx, fn, lcIndex}

    private final RoadNetwork net;
    private final Random rnd = new Random(11);
    static final float CURB_H = 0.15f;

    public CityBuilder(RoadNetwork net) {
        this.net = net;
        for (int i = 0; i < facades.length; i++) facades[i] = new MeshBuilder();
        Models.white(signs);
        Models.white(glow);
        Models.white(pools);
    }

    public void build() {
        terrain();
        roads();
        markings();
        blocks();
        medians();
        roundabout();
        railway();
        junctionFurniture();
        segmentSigns();
        outskirts();
    }

    // ------------------------------------------------------------------ terrain & roads
    private void terrain() {
        float c = 300, R = 2200;
        grass.ground(c - R, c - R, c + R, c - R, c + R, c + R, c - R, c + R, -0.3f, 0, 0, R / 6, R / 6);
        // distant hills
        int n = 36;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            float h0 = 70 + rnd.nextFloat() * 150, r0 = 950 + rnd.nextFloat() * 200, r1 = 1500;
            float x0 = c + (float) Math.cos(a0) * r1, y0 = c + (float) Math.sin(a0) * r1;
            float x1 = c + (float) Math.cos(a1) * r1, y1 = c + (float) Math.sin(a1) * r1;
            float am = (float) ((a0 + a1) / 2);
            float px = c + (float) Math.cos(am) * r0, py = c + (float) Math.sin(am) * r0;
            float g = 0.32f + rnd.nextFloat() * 0.1f;
            plain.color(0.25f, g, 0.2f);
            plain.tri(x0, -0.1f, -y0, x1, -0.1f, -y1, (x0 + x1) / 2 * 0.3f + (c + (float) Math.cos(am) * 1300) * 0.7f, h0, -((y0 + y1) / 2 * 0.3f + (c + (float) Math.sin(am) * 1300) * 0.7f), 0, 0, 0, 0, 0, 0);
            plain.color(0.3f, g + 0.05f, 0.22f);
            plain.tri(px, -0.1f, -py, x0, -0.1f, -y0, (x0 + x1) / 2 * 0.3f + (c + (float) Math.cos(am) * 1300) * 0.7f, h0, -((y0 + y1) / 2 * 0.3f + (c + (float) Math.sin(am) * 1300) * 0.7f), 0, 0, 0, 0, 0, 0);
            plain.tri(px, -0.1f, -py, x1, -0.1f, -y1, (x0 + x1) / 2 * 0.3f + (c + (float) Math.cos(am) * 1300) * 0.7f, h0, -((y0 + y1) / 2 * 0.3f + (c + (float) Math.sin(am) * 1300) * 0.7f), 0, 0, 0, 0, 0, 0);
        }
    }

    private float nodeHalf(Node n) {
        float m = 0;
        for (Arm a : n.arms) m = Math.max(m, a.seg.hw);
        return m;
    }

    private void roads() {
        for (Segment s : net.segments) {
            float ha = s.a.control == RoadNetwork.Control.ROUNDABOUT ? (float) Math.sqrt(s.a.r * s.a.r - s.hw * s.hw) - 0.5f : nodeHalf(s.a);
            float hb = s.b.control == RoadNetwork.Control.ROUNDABOUT ? (float) Math.sqrt(s.b.r * s.b.r - s.hw * s.hw) - 0.5f : nodeHalf(s.b);
            float x0 = s.a.x + s.ux * ha, y0 = s.a.y + s.uy * ha, x1 = s.b.x - s.ux * hb, y1 = s.b.y - s.uy * hb;
            asphalt.strip(x0, y0, x1, y1, s.hw + 0.3f, 0, 8);
        }
        for (Node n : net.nodes) {
            if (n.control == RoadNetwork.Control.ROUNDABOUT) {
                int seg = 40;
                for (int i = 0; i < seg; i++) {
                    double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
                    float r = n.r + 0.5f;
                    asphalt.ground(n.x, n.y, n.x + (float) Math.cos(a0) * r, n.y + (float) Math.sin(a0) * r,
                            n.x + (float) Math.cos(a1) * r, n.y + (float) Math.sin(a1) * r, n.x, n.y, 0.012f, 0, 0, 3, 3);
                }
            } else {
                float h = nodeHalf(n) + 0.3f;
                asphalt.ground(n.x - h, n.y - h, n.x + h, n.y - h, n.x + h, n.y + h, n.x - h, n.y + h, 0.012f, 0, 0, h / 4, h / 4);
            }
        }
    }

    // ------------------------------------------------------------------ markings
    private static final float MY = 0.035f;

    private void line(float x0, float y0, float x1, float y1, float w) {
        signs.strip(x0, y0, x1, y1, w / 2, MY, 1000);
    }

    private void dashed(float x0, float y0, float x1, float y1, float w, float dash, float gap) {
        float dx = x1 - x0, dy = y1 - y0, l = (float) Math.hypot(dx, dy);
        if (l < 0.1f) return;
        dx /= l; dy /= l;
        for (float t = 0; t < l; t += dash + gap) {
            float e = Math.min(l, t + dash);
            line(x0 + dx * t, y0 + dy * t, x0 + dx * e, y0 + dy * e, w);
        }
    }

    private void markings() {
        signs.color(0.95f, 0.95f, 0.93f);
        for (Segment s : net.segments) {
            float a = s.a.r, b = s.len - s.b.r;
            float ax = s.a.x, ay = s.a.y;
            if (!s.avenue) {
                // centre line: dashed, solid near junctions
                float solidA = a + (s.a.arms.size() > 2 ? 28 : 0), solidB = b - (s.b.arms.size() > 2 ? 28 : 0);
                if (solidA > a) line(ax + s.ux * a, ay + s.uy * a, ax + s.ux * solidA, ay + s.uy * solidA, 0.15f);
                dashed(ax + s.ux * solidA, ay + s.uy * solidA, ax + s.ux * solidB, ay + s.uy * solidB, 0.15f, 3, 5);
                if (solidB < b) line(ax + s.ux * solidB, ay + s.uy * solidB, ax + s.ux * b, ay + s.uy * b, 0.15f);
            } else {
                // lane dividers per direction
                for (int side = -1; side <= 1; side += 2) {
                    float off = RoadNetwork.MEDIAN / 2 + RoadNetwork.W;
                    float ox = s.nx * off * side, oy = s.ny * off * side;
                    float sa = a + 30, sb = b - 30;
                    line(ax + s.ux * a + ox, ay + s.uy * a + oy, ax + s.ux * sa + ox, ay + s.uy * sa + oy, 0.15f);
                    dashed(ax + s.ux * sa + ox, ay + s.uy * sa + oy, ax + s.ux * sb + ox, ay + s.uy * sb + oy, 0.15f, 3, 6);
                    line(ax + s.ux * sb + ox, ay + s.uy * sb + oy, ax + s.ux * b + ox, ay + s.uy * b + oy, 0.15f);
                }
            }
            // curb gutters and edge lines
            for (int side = -1; side <= 1; side += 2) {
                float ox = s.nx * (s.hw - 0.18f) * side, oy = s.ny * (s.hw - 0.18f) * side;
                signs.color(0.22f, 0.22f, 0.24f);
                line(ax + s.ux * a + ox, ay + s.uy * a + oy, ax + s.ux * b + ox, ay + s.uy * b + oy, 0.35f);
                if (s.avenue) {
                    float ex = s.nx * (RoadNetwork.MEDIAN / 2 + 0.3f) * side, ey = s.ny * (RoadNetwork.MEDIAN / 2 + 0.3f) * side;
                    signs.color(0.95f, 0.95f, 0.93f);
                    line(ax + s.ux * a + ex, ay + s.uy * a + ey, ax + s.ux * b + ex, ay + s.uy * b + ey, 0.12f);
                }
            }
            signs.color(0.95f, 0.95f, 0.93f);
            // stop / yield lines and lane arrows
            for (int dir = 0; dir < 2; dir++) {
                Path[] ls = dir == 0 ? s.ab : s.ba;
                Path outer = ls[ls.length - 1];
                Path inner = ls[0];
                if (outer.stopS < outer.length) {
                    float[] p0 = new float[4], p1 = new float[4];
                    inner.sample(inner.stopS + 0.3f, p0);
                    outer.sample(outer.stopS + 0.3f, p1);
                    float rx = p0[3], ry = -p0[2];
                    float i0x = p0[0] - rx * (RoadNetwork.W / 2 - 0.1f), i0y = p0[1] - ry * (RoadNetwork.W / 2 - 0.1f);
                    float i1x = p1[0] + rx * (RoadNetwork.W / 2 - 0.1f), i1y = p1[1] + ry * (RoadNetwork.W / 2 - 0.1f);
                    RoadNetwork.Control c = outer.toArm.node.control;
                    if (c == RoadNetwork.Control.YIELD || c == RoadNetwork.Control.ROUNDABOUT || c == RoadNetwork.Control.UNCONTROLLED)
                        dashed(i0x, i0y, i1x, i1y, 0.4f, 0.6f, 0.4f);
                    else line(i0x, i0y, i1x, i1y, 0.45f);
                }
                if (s.avenue && outer.toArm.node.control == RoadNetwork.Control.SIGNAL) {
                    roadSign(inner, inner.stopS - 14, SignArt.ARROW_LEFT_STRAIGHT, 1.3f, 5f);
                    roadSign(outer, outer.stopS - 14, SignArt.ARROW_STRAIGHT_RIGHT, 1.3f, 5f);
                }
                if (s.school) for (Path l : ls) roadSign(l, l.length * 0.25f, SignArt.ROAD_OKUL, 2.6f, 3.0f);
                for (Path.CwRef r : outer.crosswalks) {
                    if (r.cw.midblock && r.s > 25) for (Path l : ls) roadSign(l, r.s - 18, SignArt.YAVAS, 2.6f, 3.0f);
                }
            }
            // parking bays & bus stop (A->B side)
            if (s.parkFrom >= 0) {
                Path l = s.ab[s.lanes - 1];
                float[] p = new float[4];
                for (float t = s.parkFrom; t <= s.parkTo + 0.1f; t += 6f) {
                    l.sample(t, p);
                    float rx = p[3], ry = -p[2];
                    line(p[0] + rx * 0.2f, p[1] + ry * 0.2f, p[0] + rx * 1.75f, p[1] + ry * 1.75f, 0.12f);
                }
                l.sample(s.parkFrom, p);
                float[] q = new float[4];
                l.sample(s.parkTo, q);
                line(p[0] + p[3] * 0.2f, p[1] - p[2] * 0.2f, q[0] + q[3] * 0.2f, q[1] - q[2] * 0.2f, 0.12f);
            }
            if (s.busStop) {
                Path l = s.ab[s.lanes - 1];
                float[] p = new float[4], q = new float[4];
                l.sample(s.busFrom, p);
                l.sample(s.busTo, q);
                signs.color(1f, 0.8f, 0.1f);
                float rx = p[3], ry = -p[2];
                line(p[0] + rx * 0.3f, p[1] + ry * 0.3f, q[0] + rx * 0.3f, q[1] + ry * 0.3f, 0.15f);
                line(p[0] + rx * 0.3f, p[1] + ry * 0.3f, p[0] + rx * 1.7f, p[1] + ry * 1.7f, 0.15f);
                line(q[0] + rx * 0.3f, q[1] + ry * 0.3f, q[0] + rx * 1.7f, q[1] + ry * 1.7f, 0.15f);
                signs.color(0.95f, 0.95f, 0.93f);
                roadSign(l, (s.busFrom + s.busTo) / 2, SignArt.ROAD_DURAK, 2.6f, 3.0f);
            }
        }
        // zebra crossings
        for (RoadNetwork.Crosswalk cw : net.crosswalks) {
            float px = cw.ay, py = -cw.ax;
            for (float a = -cw.half + 1.3f; a < cw.half - 1.1f; a += 1.0f) {
                float cx = cw.cx + px * a, cy = cw.cy + py * a;
                if (cw.seg.avenue && Math.abs(a) < RoadNetwork.MEDIAN / 2 + 0.2f) continue;
                line(cx - cw.ax * 2, cy - cw.ay * 2, cx + cw.ax * 2, cy + cw.ay * 2, 0.5f);
            }
        }
    }

    /** Painted symbol on a lane: atlas cell, width w, length l (the top of the cell points forward). */
    private void roadSign(Path lane, float s, int id, float w, float l) {
        if (s < 1 || s > lane.length - 1) return;
        float[] p = new float[4];
        lane.sample(s, p);
        float fx = p[2], fy = p[3], rx = fy, ry = -fx;
        float[] uv = Textures.signUV(id);
        signs.uvRect(uv[0], uv[3], uv[2], uv[1]);
        float bx = p[0] - fx * l / 2, by = p[1] - fy * l / 2, tx = p[0] + fx * l / 2, ty = p[1] + fy * l / 2;
        signs.ground(bx - rx * w / 2, by - ry * w / 2, bx + rx * w / 2, by + ry * w / 2, tx + rx * w / 2, ty + ry * w / 2, tx - rx * w / 2, ty - ry * w / 2, MY + 0.002f, 0, 0, 1, 1);
        Models.white(signs);
    }

    // ------------------------------------------------------------------ blocks, sidewalks, buildings
    private float vHw(int i, int j) { Segment s = net.segment(i, j, i, j + 1); return s.hw; }
    private float hHw(int i, int j) { Segment s = net.segment(i, j, i + 1, j); return s.hw; }

    private void blocks() {
        int N = RoadNetwork.N;
        Node ring = null;
        for (Node n : net.nodes) if (n.control == RoadNetwork.Control.ROUNDABOUT) ring = n;
        for (int j = 0; j < N - 1; j++)
            for (int i = 0; i < N - 1; i++) {
                float x0 = i * RoadNetwork.B + Math.max(vHw(i, j), 0) + 0.3f;
                float x1 = (i + 1) * RoadNetwork.B - vHw(i + 1, j) - 0.3f;
                float y0 = j * RoadNetwork.B + hHw(i, j) + 0.3f;
                float y1 = (j + 1) * RoadNetwork.B - hHw(i, j + 1) - 0.3f;
                if (j == 0) {
                    // the railway splits the bottom row
                    block(x0, y0, x1, RoadNetwork.RAIL_Y - 4.5f, ring, i, j, true);
                    block(x0, RoadNetwork.RAIL_Y + 4.5f, x1, y1, ring, i, j, false);
                } else block(x0, y0, x1, y1, ring, i, j, false);
            }
    }

    private ArrayList<float[]> rectPoly(float x0, float y0, float x1, float y1, Node ring, float rr) {
        ArrayList<float[]> poly = new ArrayList<>();
        float[][] corners = {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
        for (int k = 0; k < 4; k++) {
            float[] c = corners[k];
            if (ring != null && Math.hypot(c[0] - ring.x, c[1] - ring.y) < rr) {
                // replace corner by an arc around the roundabout
                float[] prev = corners[(k + 3) % 4], next = corners[(k + 1) % 4];
                float[] e1 = circleHit(prev, c, ring, rr), e2 = circleHit(next, c, ring, rr);
                double a1 = Math.atan2(e1[1] - ring.y, e1[0] - ring.x), a2 = Math.atan2(e2[1] - ring.y, e2[0] - ring.x);
                double d = a2 - a1;
                while (d > Math.PI) d -= 2 * Math.PI;
                while (d < -Math.PI) d += 2 * Math.PI;
                int steps = 8;
                for (int s = 0; s <= steps; s++) {
                    double a = a1 + d * s / steps;
                    poly.add(new float[]{ring.x + (float) Math.cos(a) * rr, ring.y + (float) Math.sin(a) * rr});
                }
            } else poly.add(c);
        }
        return poly;
    }

    /** Point on segment from p (outside circle) to c (inside) where it crosses the circle. */
    private static float[] circleHit(float[] p, float[] c, Node n, float r) {
        float lo = 0, hi = 1;
        for (int i = 0; i < 30; i++) {
            float m = (lo + hi) / 2;
            float x = p[0] + (c[0] - p[0]) * m, y = p[1] + (c[1] - p[1]) * m;
            if (Math.hypot(x - n.x, y - n.y) < r) hi = m; else lo = m;
        }
        return new float[]{p[0] + (c[0] - p[0]) * lo, p[1] + (c[1] - p[1]) * lo};
    }

    private void fan(MeshBuilder m, ArrayList<float[]> poly, float y, float tile, float cx, float cy) {
        // fan from the centroid (polygons here are star-shaped around it)
        for (int k = 0; k < poly.size(); k++) {
            float[] a = poly.get(k), b = poly.get((k + 1) % poly.size());
            m.tri(cx, y, -cy, a[0], y, -a[1], b[0], y, -b[1], cx / tile, cy / tile, a[0] / tile, a[1] / tile, b[0] / tile, b[1] / tile);
        }
    }

    private void block(float x0, float y0, float x1, float y1, Node ring, int bi, int bj, boolean railSouth) {
        float rr = ring != null ? ring.r + 0.6f : 0;
        ArrayList<float[]> poly = rectPoly(x0, y0, x1, y1, ring, rr);
        float cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
        fan(sidewalk, poly, CURB_H, 3f, cx, cy);
        // curb sides
        plain.color(0.72f, 0.72f, 0.7f);
        for (int k = 0; k < poly.size(); k++) {
            float[] a = poly.get(k), b = poly.get((k + 1) % poly.size());
            plain.quad(a[0], 0, -a[1], b[0], 0, -b[1], b[0], CURB_H, -b[1], a[0], CURB_H, -a[1], 0, 0, 1, 1);
        }
        float sw = RoadNetwork.SIDEWALK;
        float lx0 = x0 + sw, lx1 = x1 - sw, ly0 = y0 + sw, ly1 = y1 - sw;
        if (lx1 - lx0 < 8 || ly1 - ly0 < 8) return;
        ArrayList<float[]> lot = rectPoly(lx0, ly0, lx1, ly1, ring, rr + sw);
        // street trees and lights on the sidewalk ring
        sidewalkFurniture(x0, y0, x1, y1, ring, rr);

        int kind = lotKind(bi, bj, railSouth);
        float lcx = (lx0 + lx1) / 2, lcy = (ly0 + ly1) / 2;
        fan(kind == 1 ? grass : concrete, lot, CURB_H + 0.05f, kind == 1 ? 6f : 4f, lcx, lcy);
        switch (kind) {
            case 1: park(lx0, ly0, lx1, ly1); break;
            case 2: school(lx0, ly0, lx1, ly1); break;
            case 3: hospital(lx0, ly0, lx1, ly1); break;
            case 4: mosque(lx0, ly0, lx1, ly1); apartments(lx0, ly0, lx1, ly1, ring, true); break;
            default: apartments(lx0, ly0, lx1, ly1, ring, false); break;
        }
    }

    /** 0 apartments, 1 park, 2 school, 3 hospital, 4 mosque. */
    private int lotKind(int i, int j, boolean railSouth) {
        if (i == 0 && j == 3) return 2;
        if (i == 3 && j == 3) return 3;
        if (i == 0 && j == 1) return 1;
        if (i == 3 && j == 1) return 4;
        if (i == 1 && j == 0 && !railSouth) return 1;
        return 0;
    }

    private void sidewalkFurniture(float x0, float y0, float x1, float y1, Node ring, float rr) {
        float in = 1.1f;
        float[][] sides = {{x0 + in, y0 + in, x1 - in, y0 + in}, {x1 - in, y0 + in, x1 - in, y1 - in},
                {x1 - in, y1 - in, x0 + in, y1 - in}, {x0 + in, y1 - in, x0 + in, y0 + in}};
        for (int k = 0; k < 4; k++) {
            float[] sd = sides[k];
            float dx = sd[2] - sd[0], dy = sd[3] - sd[1], l = (float) Math.hypot(dx, dy);
            if (l < 20) continue;
            dx /= l; dy /= l;
            int count = 0;
            for (float t = 14; t < l - 14; t += 17 + rnd.nextFloat() * 4) {
                float x = sd[0] + dx * t, y = sd[1] + dy * t;
                if (ring != null && Math.hypot(x - ring.x, y - ring.y) < rr + 4) continue;
                if (nearCrosswalk(x, y, 6)) continue;
                int kind = count++;
                if (kind % 3 == 1) streetLight(x, y, -dy, dx);
                else if (kind % 7 == 3) simitCart(x, y, -dy, dx);
                else if (kind % 11 == 5) kiosk(x, y, -dy, dx);
                else if (kind % 7 == 6) teaTable(x, y);
                else tree(x, y, CURB_H, 0.8f + rnd.nextFloat() * 0.4f);
            }
        }
    }

    /** Red-and-white simit cart with a glass case (fx, fy towards the road). */
    private void simitCart(float x, float y, float fx, float fy) {
        boolean alongX = Math.abs(fy) > 0.5f;   // cart long side parallel to the kerb
        float sx = alongX ? 1.4f : 0.8f, sz = alongX ? 0.8f : 1.4f;
        plain.color(0.78f, 0.1f, 0.1f);
        plain.box(x, CURB_H + 0.55f, -y, sx, 0.5f, sz, false);
        plain.color(0.95f, 0.95f, 0.93f);
        plain.box(x, CURB_H + 1.05f, -y, sx * 0.95f, 0.08f, sz * 0.95f, false);
        plain.color(0.75f, 0.85f, 0.9f);
        plain.box(x, CURB_H + 1.13f, -y, sx * 0.9f, 0.45f, sz * 0.9f, false);
        plain.color(0.82f, 0.55f, 0.22f);   // simit rings stacked inside
        for (int i = -1; i <= 1; i++) {
            float ox = alongX ? i * 0.4f : 0, oz = alongX ? 0 : i * 0.4f;
            plain.cylinder(x + ox, CURB_H + 1.15f, -y + oz, 0.17f, 0.17f, 0.08f, 8, true);
            plain.cylinder(x + ox, CURB_H + 1.25f, -y + oz, 0.17f, 0.17f, 0.08f, 8, true);
        }
        plain.color(0.95f, 0.95f, 0.93f);
        plain.box(x, CURB_H + 1.58f, -y, sx, 0.06f, sz, false);
        plain.color(0.1f, 0.1f, 0.1f);
        plain.cylinder(x + (alongX ? 0.5f : 0.35f), CURB_H, -y + (alongX ? 0.35f : 0.5f), 0.22f, 0.22f, 0.05f, 8, true);
        plain.cylinder(x - (alongX ? 0.5f : 0.35f), CURB_H, -y - (alongX ? 0.35f : 0.5f), 0.22f, 0.22f, 0.05f, 8, true);
        plain.color(0.3f, 0.3f, 0.32f);
        plain.cylinder(x, CURB_H, -y, 0.04f, 0.04f, 0.55f, 5, false);
    }

    /** Small newspaper / büfe kiosk with a blue-white band. */
    private void kiosk(float x, float y, float fx, float fy) {
        plain.color(0.93f, 0.92f, 0.88f);
        plain.box(x, CURB_H, -y, 2.0f, 2.4f, 2.0f, false);
        plain.color(0.1f, 0.35f, 0.7f);
        plain.box(x, CURB_H + 2.0f, -y, 2.06f, 0.4f, 2.06f, false);
        plain.color(0.6f, 0.75f, 0.85f);
        plain.box(x + fx * 1.0f, CURB_H + 0.9f, -(y + fy * 1.0f), Math.abs(fy) > 0.5f ? 1.6f : 0.04f, 0.9f, Math.abs(fy) > 0.5f ? 0.04f : 1.6f, false);
        plain.color(0.75f, 0.12f, 0.12f);
        plain.box(x, CURB_H + 2.4f, -y, 2.3f, 0.12f, 2.3f, false);
    }

    /** Low tea table with tiny stools, as outside every çay ocağı. */
    private void teaTable(float x, float y) {
        plain.color(0.55f, 0.36f, 0.2f);
        plain.box(x, CURB_H + 0.55f, -y, 0.7f, 0.05f, 0.7f, false);
        plain.cylinder(x, CURB_H, -y, 0.05f, 0.05f, 0.55f, 5, false);
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 2 * i;
            float sx = x + (float) Math.cos(a) * 0.65f, sy = y + (float) Math.sin(a) * 0.65f;
            plain.color(0.2f, 0.4f, 0.75f);
            plain.box(sx, CURB_H + 0.32f, -sy, 0.32f, 0.04f, 0.32f, false);
            plain.color(0.15f, 0.15f, 0.17f);
            plain.cylinder(sx, CURB_H, -sy, 0.03f, 0.03f, 0.32f, 4, false);
        }
        plain.color(0.85f, 0.4f, 0.15f);   // tea glasses
        plain.cylinder(x + 0.12f, CURB_H + 0.6f, -y, 0.03f, 0.04f, 0.08f, 6, true);
        plain.cylinder(x - 0.12f, CURB_H + 0.6f, -y - 0.1f, 0.03f, 0.04f, 0.08f, 6, true);
    }

    private boolean nearCrosswalk(float x, float y, float d) {
        for (RoadNetwork.Crosswalk c : net.crosswalks) if (Math.hypot(c.cx - x, c.cy - y) < c.half + d) return true;
        for (RoadNetwork.LevelCrossing c : net.rails) if (Math.hypot(c.x - x, c.y - y) < 12) return true;
        return false;
    }

    void tree(float x, float y, float base, float k) {
        plain.color(0.36f, 0.25f, 0.16f);
        plain.cylinder(x, base, -y, 0.16f * k, 0.12f * k, 2.4f * k, 5, false);
        float g = 0.3f + rnd.nextFloat() * 0.15f;
        plain.color(0.16f, g, 0.12f);
        plain.sphere(x, base + 3.4f * k, -y, 1.9f * k, 1.7f * k, 1.9f * k, 6, 3);
        plain.color(0.2f, g + 0.08f, 0.14f);
        plain.sphere(x + 0.5f * k, base + 4.3f * k, -y - 0.3f * k, 1.3f * k, 1.2f * k, 1.3f * k, 5, 2);
    }

    /** Street light on the sidewalk; (fx, fy) = direction towards the road. */
    private void streetLight(float x, float y, float fx, float fy) {
        plain.color(0.35f, 0.37f, 0.4f);
        plain.cylinder(x, CURB_H, -y, 0.09f, 0.07f, 7.5f, 6, false);
        float hx = x + fx * 1.6f, hy = y + fy * 1.6f;
        plain.quad(x, 7.6f, -y, hx, 7.6f, -hy, hx, 7.5f, -hy, x, 7.5f, -y, 0, 0, 1, 1);
        plain.color(0.25f, 0.26f, 0.28f);
        plain.box(hx, 7.35f, -hy, 0.7f, 0.18f, 0.35f, true);
        glow.color(1f, 0.92f, 0.7f);
        glow.quad(hx - 0.3f, 7.33f, -hy - 0.14f, hx + 0.3f, 7.33f, -hy - 0.14f, hx + 0.3f, 7.33f, -hy + 0.14f, hx - 0.3f, 7.33f, -hy + 0.14f, 0, 0, 1, 1);
        // light pool on the road (night only)
        float px = hx + fx * 2.5f, py = hy + fy * 2.5f;
        int seg = 10;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            pools.color(1f, 0.85f, 0.55f, 0.22f);
            pools.v(px, 0.03f, -py, 0, 1, 0, 0, 0);
            pools.color(1f, 0.85f, 0.55f, 0.0f);
            pools.v(px + (float) Math.cos(a0) * 9, 0.03f, -(py + (float) Math.sin(a0) * 9), 0, 1, 0, 0, 0);
            pools.v(px + (float) Math.cos(a1) * 9, 0.03f, -(py + (float) Math.sin(a1) * 9), 0, 1, 0, 0, 0);
        }
    }

    private void apartments(float x0, float y0, float x1, float y1, Node ring, boolean onlyNorth) {
        // rows of buildings along each street side, fronts facing the street
        float[][] sides = {{x0, y0, x1, y0, 0, 1}, {x1, y1, x0, y1, 0, -1}, {x0, y1, x0, y0, 1, 0}, {x1, y0, x1, y1, -1, 0}};
        for (int k = 0; k < 4; k++) {
            if (onlyNorth && k != 1) continue;
            float[] sd = sides[k];
            float dx = sd[2] - sd[0], dy = sd[3] - sd[1], l = (float) Math.hypot(dx, dy);
            dx /= l; dy /= l;
            float inx = sd[4], iny = sd[5];
            float startPad = k >= 2 ? 17f : 1f, endPad = k >= 2 ? 17f : 1f;
            float t = startPad;
            while (t < l - endPad - 8) {
                float w = 12 + rnd.nextFloat() * 8;
                if (t + w > l - endPad) w = l - endPad - t;
                if (w < 8) break;
                float depth = 11 + rnd.nextFloat() * 5;
                float cx = sd[0] + dx * (t + w / 2) + inx * (1.5f + depth / 2);
                float cy = sd[1] + dy * (t + w / 2) + iny * (1.5f + depth / 2);
                boolean skip = ring != null && Math.hypot(cx - ring.x, cy - ring.y) < ring.r + 22;
                if (!skip) building(cx, cy, w, depth, -inx, -iny, 2 + rnd.nextInt(5));
                t += w + 1.5f + rnd.nextFloat() * 3;
            }
        }
    }

    /** Box building centred at (cx,cy); (fx,fy) = facing direction (front towards the street). */
    void building(float cx, float cy, float w, float d, float fx, float fy, int floors) {
        float H = floors * 3f;
        int style = rnd.nextInt(5);
        boolean shop = rnd.nextInt(10) < 6;
        float rx = fy, ry = -fx;   // right of the facing direction
        // corners
        float[] fl = {cx + fx * d / 2 - rx * w / 2, cy + fy * d / 2 - ry * w / 2};
        float[] fr = {cx + fx * d / 2 + rx * w / 2, cy + fy * d / 2 + ry * w / 2};
        float[] br = {cx - fx * d / 2 + rx * w / 2, cy - fy * d / 2 + ry * w / 2};
        float[] bl = {cx - fx * d / 2 - rx * w / 2, cy - fy * d / 2 - ry * w / 2};
        float[][] ring = {fl, fr, br, bl};
        float base = CURB_H;
        MeshBuilder fm = facades[style];
        float shade = 0.85f + rnd.nextFloat() * 0.15f;
        for (int k = 0; k < 4; k++) {
            float[] a = ring[k], b = ring[(k + 1) % 4];
            float len = (float) Math.hypot(b[0] - a[0], b[1] - a[1]);
            float bays = Math.max(1, Math.round(len / 3.6f));
            float y0 = base;
            if (k == 0 && shop) {
                int si = rnd.nextInt(Textures.SHOPS.length);
                float[] uv = Textures.shopUV(si);
                shops.color(1, 1, 1);
                shops.uvRect(uv[0], uv[3], uv[2], uv[1]);
                shops.quad(b[0], base, -b[1], a[0], base, -a[1], a[0], base + 3.2f, -a[1], b[0], base + 3.2f, -b[1], 0, 0, 1, 1);
                shops.uvReset();
                y0 = base + 3.2f;
                if (floors <= 1) continue;
            }
            if (k == 0 && !shop) {
                // entrance door with a small canopy
                float mx = (a[0] + b[0]) / 2, mn = (a[1] + b[1]) / 2;
                float tx = (b[0] - a[0]) / len, tn = (b[1] - a[1]) / len;
                float ox = fx * 0.04f, on = fy * 0.04f;
                plain.color(0.36f, 0.24f, 0.16f);
                plain.quad(mx - tx * 0.75f + ox, base, -(mn - tn * 0.75f + on), mx + tx * 0.75f + ox, base, -(mn + tn * 0.75f + on),
                        mx + tx * 0.75f + ox, base + 2.3f, -(mn + tn * 0.75f + on), mx - tx * 0.75f + ox, base + 2.3f, -(mn - tn * 0.75f + on), 0, 0, 1, 1);
                plain.color(0.7f, 0.7f, 0.68f);
                plain.quad(mx - tx * 1.1f, base + 2.6f, -(mn - tn * 1.1f), mx + tx * 1.1f, base + 2.6f, -(mn + tn * 1.1f),
                        mx + tx * 1.1f + fx * 1.0f, base + 2.5f, -(mn + tn * 1.1f + fy * 1.0f), mx - tx * 1.1f + fx * 1.0f, base + 2.5f, -(mn - tn * 1.1f + fy * 1.0f), 0, 0, 1, 1);
            }
            fm.color(shade, shade, shade);
            // facade texture: v = 0 at top of a storey; one tile per storey/bay
            float floorsLeft = (base + H - y0) / 3f;
            fm.quad(a[0], y0, -a[1], b[0], y0, -b[1], b[0], base + H, -b[1], a[0], base + H, -a[1], 0, floorsLeft, bays, 0);
        }
        // balconies with railings, satellite dishes and the odd Turkish flag on the street side
        if (floors >= 2 && rnd.nextInt(10) < 7) {
            float mx = (fl[0] + fr[0]) / 2, mn = (fl[1] + fr[1]) / 2;
            boolean faceY = Math.abs(fy) > 0.5f;
            float bw = Math.min(w * 0.55f, 7f), bd = 1.2f;
            int first = shop ? 1 : 1;
            boolean flagDone = false;
            for (int f = first; f < floors; f++) {
                float by = base + f * 3f;
                float ccx = mx + fx * bd / 2, ccn = mn + fy * bd / 2;
                plain.color(0.82f, 0.8f, 0.76f);
                plain.box(ccx, by - 0.15f, -ccn, faceY ? bw : bd, 0.15f, faceY ? bd : bw, false);
                plain.color(0.28f, 0.3f, 0.33f);
                float ox = mx + fx * (bd - 0.03f), on = mn + fy * (bd - 0.03f);
                plain.box(ox, by, -on, faceY ? bw : 0.05f, 0.95f, faceY ? 0.05f : bw, false);
                if (!flagDone && rnd.nextInt(6) == 0) {
                    // Turkish flag hanging from the railing
                    float[] uv = Textures.signUV(59);
                    float tx = faceY ? 1 : 0, tn = faceY ? 0 : 1;
                    float px = ox + fx * 0.06f, pn = on + fy * 0.06f, hw2 = 0.75f;
                    signs.color(1, 1, 1);
                    signs.uvRect(uv[0], uv[1] + (uv[3] - uv[1]) * 0.81f, uv[2], uv[1] + (uv[3] - uv[1]) * 0.19f);
                    signs.quad(px - tx * hw2, by - 0.1f, -(pn - tn * hw2), px + tx * hw2, by - 0.1f, -(pn + tn * hw2),
                            px + tx * hw2, by + 0.9f, -(pn + tn * hw2), px - tx * hw2, by + 0.9f, -(pn - tn * hw2), 0, 0, 1, 1);
                    signs.quad(px + tx * hw2, by - 0.1f, -(pn + tn * hw2), px - tx * hw2, by - 0.1f, -(pn - tn * hw2),
                            px - tx * hw2, by + 0.9f, -(pn - tn * hw2), px + tx * hw2, by + 0.9f, -(pn + tn * hw2), 0, 0, 1, 1);
                    Models.white(signs);
                    flagDone = true;
                }
                if (rnd.nextInt(3) == 0) {
                    // satellite dish beside the balcony
                    float side = rnd.nextBoolean() ? 1 : -1;
                    float tx = faceY ? 1 : 0, tn = faceY ? 0 : 1;
                    float dx2 = mx + tx * side * (bw / 2 + 0.8f) + fx * 0.3f, dn2 = mn + tn * side * (bw / 2 + 0.8f) + fy * 0.3f;
                    plain.color(0.88f, 0.88f, 0.86f);
                    plain.sphere(dx2, by + 1.6f, -dn2, faceY ? 0.4f : 0.12f, 0.4f, faceY ? 0.12f : 0.4f, 8, 3);
                }
            }
        }
        // roof
        boolean tiled = rnd.nextInt(10) < 6 && floors <= 6;
        float top = base + H;
        plain.color(0.55f, 0.53f, 0.5f);
        plain.ground(fl[0], fl[1], fr[0], fr[1], br[0], br[1], bl[0], bl[1], top, 0, 0, 1, 1);
        if (tiled) {
            float rh = Math.min(w, d) * 0.28f;
            float[] apex1 = {cx - rx * (w / 2 - d / 2) * 0.6f, cy - ry * (w / 2 - d / 2) * 0.6f};
            float[] apex2 = {cx + rx * (w / 2 - d / 2) * 0.6f, cy + ry * (w / 2 - d / 2) * 0.6f};
            float e = 0.4f;
            float[] FL = {fl[0] + (fx - rx) * e, fl[1] + (fy - ry) * e}, FR = {fr[0] + (fx + rx) * e, fr[1] + (fy + ry) * e};
            float[] BR = {br[0] + (-fx + rx) * e, br[1] + (-fy + ry) * e}, BL = {bl[0] + (-fx - rx) * e, bl[1] + (-fy - ry) * e};
            float ty = top + rh;
            roof.color(1, 1, 1);
            roof.quad(FL[0], top, -FL[1], FR[0], top, -FR[1], apex2[0], ty, -apex2[1], apex1[0], ty, -apex1[1], 0, 0, w / 3, d / 4);
            roof.quad(BR[0], top, -BR[1], BL[0], top, -BL[1], apex1[0], ty, -apex1[1], apex2[0], ty, -apex2[1], 0, 0, w / 3, d / 4);
            roof.tri(FR[0], top, -FR[1], BR[0], top, -BR[1], apex2[0], ty, -apex2[1], 0, 0, d / 3, 0, d / 6, d / 4);
            roof.tri(BL[0], top, -BL[1], FL[0], top, -FL[1], apex1[0], ty, -apex1[1], 0, 0, d / 3, 0, d / 6, d / 4);
        } else {
            // parapet + rooftop solar water heaters (a very Turkish skyline)
            plain.color(0.75f, 0.73f, 0.68f);
            for (int k = 0; k < 4; k++) {
                float[] a = ring[k], b = ring[(k + 1) % 4];
                plain.quad(a[0], top, -a[1], b[0], top, -b[1], b[0], top + 0.8f, -b[1], a[0], top + 0.8f, -a[1], 0, 0, 1, 1);
            }
            int heaters = 1 + rnd.nextInt(3);
            for (int i = 0; i < heaters; i++) {
                float hx = cx + rx * (i - heaters / 2f) * 2.5f, hy = cy + ry * (i - heaters / 2f) * 2.5f;
                plain.color(0.15f, 0.2f, 0.35f);
                plain.quad(hx - 0.9f, top + 0.2f, -hy + 0.8f, hx + 0.9f, top + 0.2f, -hy + 0.8f, hx + 0.9f, top + 1.3f, -hy - 0.2f, hx - 0.9f, top + 1.3f, -hy - 0.2f, 0, 0, 1, 1);
                plain.color(0.85f, 0.85f, 0.85f);
                plain.box(hx, top + 1.3f, -hy - 0.4f, 1.8f, 0.5f, 0.5f, false);
            }
        }
    }

    private void park(float x0, float y0, float x1, float y1) {
        for (int i = 0; i < 26; i++) {
            float x = x0 + 4 + rnd.nextFloat() * (x1 - x0 - 8), y = y0 + 4 + rnd.nextFloat() * (y1 - y0 - 8);
            tree(x, y, CURB_H + 0.02f, 0.9f + rnd.nextFloat() * 0.6f);
        }
        // paths and benches
        float cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
        concrete.strip(x0, cy, x1, cy, 1.5f, CURB_H + 0.1f, 3);
        concrete.strip(cx, y0, cx, y1, 1.5f, CURB_H + 0.1f, 3);
        plain.color(0.45f, 0.3f, 0.18f);
        for (int i = 0; i < 6; i++) plain.box(cx - 30 + i * 12, CURB_H + 0.4f, -(cy + 2.5f), 1.8f, 0.12f, 0.5f, false);
        // children's playground
        plain.color(0.9f, 0.2f, 0.2f);
        plain.box(cx + 20, CURB_H, -(cy - 20), 0.15f, 2.2f, 0.15f, false);
        plain.box(cx + 23, CURB_H, -(cy - 20), 0.15f, 2.2f, 0.15f, false);
        plain.color(0.2f, 0.4f, 0.9f);
        plain.box(cx + 21.5f, CURB_H + 2.2f, -(cy - 20), 3.4f, 0.15f, 0.2f, false);
    }

    private void school(float x0, float y0, float x1, float y1) {
        // building faces south (towards the school street)
        float cx = (x0 + x1) / 2, w = (x1 - x0) * 0.7f;
        float by = y0 + 30;
        building(cx, by + 8, w, 16, 0, -1, 3);
        // school name board
        float[] uv = Textures.signUV(60);
        signs.color(1, 1, 1);
        signs.uvRect(uv[0], uv[3], uv[2], uv[1]);
        signs.quad(cx - 6, 10.3f, -(by - 0.05f), cx + 6, 10.3f, -(by - 0.05f), cx + 6, 13.3f, -(by - 0.05f), cx - 6, 13.3f, -(by - 0.05f), 0, 0.2f, 1, 0.8f);
        Models.white(signs);
        // schoolyard and fence
        concrete.ground(x0 + 2, y0 + 2, x1 - 2, y0 + 2, x1 - 2, by - 1, x0 + 2, by - 1, CURB_H + 0.1f, 0, 0, 8, 4);
        plain.color(0.3f, 0.45f, 0.3f);
        plain.quad(x0 + 1, CURB_H, -(y0 + 1), x1 - 1, CURB_H, -(y0 + 1), x1 - 1, CURB_H + 1.4f, -(y0 + 1), x0 + 1, CURB_H + 1.4f, -(y0 + 1), 0, 0, 1, 1);
        flag(x0 + 12, y0 + 10, 9f, 2.4f);
        for (int i = 0; i < 6; i++) tree(x0 + 8 + i * 18, y1 - 10, CURB_H, 1f);
    }

    private void hospital(float x0, float y0, float x1, float y1) {
        float cx = (x0 + x1) / 2;
        float by = y0 + 22;
        building(cx, by + 12, (x1 - x0) * 0.75f, 24, 0, -1, 5);
        float[] uv = Textures.signUV(61);
        signs.color(1, 1, 1);
        signs.uvRect(uv[0], uv[3], uv[2], uv[1]);
        signs.quad(cx - 8, 16.4f, -(by - 0.05f), cx + 8, 16.4f, -(by - 0.05f), cx + 8, 20.4f, -(by - 0.05f), cx - 8, 20.4f, -(by - 0.05f), 0, 0.2f, 1, 0.8f);
        Models.white(signs);
        // emergency canopy
        plain.color(0.85f, 0.15f, 0.15f);
        plain.box(cx + 18, CURB_H + 3.2f, -(by - 3), 10, 0.4f, 6, true);
        plain.color(0.8f, 0.8f, 0.8f);
        plain.box(cx + 14, CURB_H, -(by - 5), 0.3f, 3.2f, 0.3f, false);
        plain.box(cx + 22, CURB_H, -(by - 5), 0.3f, 3.2f, 0.3f, false);
        for (int i = 0; i < 5; i++) tree(x0 + 6 + i * 6, y0 + 6, CURB_H, 0.8f);
    }

    private void mosque(float x0, float y0, float x1, float y1) {
        float cx = (x0 + x1) / 2, cy = (y0 + y1) / 2 - 10;
        plain.color(0.93f, 0.91f, 0.86f);
        plain.box(cx, CURB_H, -cy, 22, 9, 22, false);
        plain.cylinder(cx, CURB_H + 9, -cy, 9.5f, 9.5f, 1.5f, 20, false);
        plain.color(0.55f, 0.6f, 0.65f);
        // dome
        for (int j = 0; j < 6; j++) {
            float a0 = (float) (Math.PI / 2 * j / 6), a1 = (float) (Math.PI / 2 * (j + 1) / 6);
            float r0 = 9.5f * (float) Math.cos(a0), r1 = 9.5f * (float) Math.cos(a1);
            float h0 = 9.5f * (float) Math.sin(a0) * 0.9f, h1 = 9.5f * (float) Math.sin(a1) * 0.9f;
            plain.cylinder(cx, CURB_H + 10.5f + h0, -cy, r0, Math.max(0.01f, r1), h1 - h0, 20, false);
        }
        plain.color(0.85f, 0.75f, 0.3f);
        plain.cylinder(cx, CURB_H + 19f, -cy, 0.15f, 0.05f, 2f, 6, false);
        // minaret
        float mx = cx + 15, my = cy + 10;
        plain.color(0.93f, 0.91f, 0.86f);
        plain.cylinder(mx, CURB_H, -my, 1.4f, 1.1f, 30, 10, false);
        plain.cylinder(mx, CURB_H + 22, -my, 2.0f, 2.0f, 0.6f, 12, true);
        plain.cylinder(mx, CURB_H + 30, -my, 1.1f, 0.9f, 3, 10, false);
        plain.color(0.55f, 0.6f, 0.65f);
        plain.cylinder(mx, CURB_H + 33, -my, 1.0f, 0.0f, 7, 10, false);
        concrete.ground(cx - 20, cy - 20, cx + 20, cy - 20, cx + 20, cy + 16, cx - 20, cy + 16, CURB_H + 0.1f, 0, 0, 10, 9);
    }

    private void flag(float x, float y, float h, float w) {
        plain.color(0.85f, 0.85f, 0.86f);
        plain.cylinder(x, CURB_H, -y, 0.09f, 0.06f, h, 6, false);
        float[] uv = Textures.signUV(59);
        signs.color(1, 1, 1);
        signs.uvRect(uv[0], uv[1] + (uv[3] - uv[1]) * 0.81f, uv[2], uv[1] + (uv[3] - uv[1]) * 0.19f);
        signs.quad(x, h - w * 0.66f + CURB_H, -y, x + w, h - w * 0.66f + CURB_H, -y, x + w, h + CURB_H, -y, x, h + CURB_H, -y, 0, 0, 1, 1);
        Models.white(signs);
    }

    // ------------------------------------------------------------------ medians, roundabout, railway
    private void medians() {
        for (Segment s : net.segments) {
            if (!s.avenue) continue;
            float a = s.a.r, b = s.len - s.b.r;
            ArrayList<float[]> gaps = new ArrayList<>();
            for (RoadNetwork.Crosswalk c : s.crosswalks) {
                float t = (c.cx - s.a.x) * s.ux + (c.cy - s.a.y) * s.uy;
                gaps.add(new float[]{t - 3, t + 3});
            }
            float t0 = a;
            gaps.add(new float[]{b, b});
            for (float[] g : gaps) {
                float t1 = Math.min(g[0], b);
                if (t1 - t0 > 2) medianPiece(s, t0, t1);
                t0 = Math.max(t0, g[1]);
            }
        }
    }

    private void medianPiece(Segment s, float t0, float t1) {
        float h = 0.2f, hw = RoadNetwork.MEDIAN / 2;
        float x0 = s.a.x + s.ux * t0, y0 = s.a.y + s.uy * t0, x1 = s.a.x + s.ux * t1, y1 = s.a.y + s.uy * t1;
        grass.strip(x0, y0, x1, y1, hw - 0.15f, h + 0.04f, 3);
        concrete.strip(x0, y0, x1, y1, hw, h, 2);
        plain.color(0.75f, 0.75f, 0.72f);
        for (int side = -1; side <= 1; side += 2) {
            float ox = s.nx * hw * side, oy = s.ny * hw * side;
            plain.quad(x0 + ox, 0, -(y0 + oy), x1 + ox, 0, -(y1 + oy), x1 + ox, h, -(y1 + oy), x0 + ox, h, -(y0 + oy), 0, 0, 1, 1);
        }
        for (float t = t0 + 6; t < t1 - 4; t += 14) {
            float x = s.a.x + s.ux * t, y = s.a.y + s.uy * t;
            plain.color(0.36f, 0.25f, 0.16f);
            plain.cylinder(x, h, -y, 0.1f, 0.08f, 1.6f, 5, false);
            plain.color(0.2f, 0.42f, 0.18f);
            plain.sphere(x, h + 2.0f, -y, 0.9f, 1.1f, 0.9f, 6, 3);
        }
    }

    private void roundabout() {
        for (Node n : net.nodes) {
            if (n.control != RoadNetwork.Control.ROUNDABOUT) continue;
            int seg = 32;
            float r = n.islandR;
            for (int i = 0; i < seg; i++) {
                double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                grass.tri(n.x, 0.32f, -n.y, n.x + c0 * r, 0.32f, -(n.y + s0 * r), n.x + c1 * r, 0.32f, -(n.y + s1 * r), 0, 0, c0, s0, c1, s1);
                plain.color(0.95f, 0.95f, 0.95f);
                if (i % 2 == 0) plain.color(0.85f, 0.15f, 0.15f);
                plain.quad(n.x + c0 * r, 0, -(n.y + s0 * r), n.x + c1 * r, 0, -(n.y + s1 * r), n.x + c1 * r, 0.32f, -(n.y + s1 * r), n.x + c0 * r, 0.32f, -(n.y + s0 * r), 0, 0, 1, 1);
            }
            // big flag pole and flower bed
            float x = n.x, y = n.y;
            plain.color(0.85f, 0.85f, 0.86f);
            plain.cylinder(x, 0.32f, -y, 0.18f, 0.1f, 16f, 8, false);
            float[] uv = Textures.signUV(59);
            signs.color(1, 1, 1);
            signs.uvRect(uv[0], uv[1] + (uv[3] - uv[1]) * 0.81f, uv[2], uv[1] + (uv[3] - uv[1]) * 0.19f);
            signs.quad(x, 12.3f, -y, x + 6, 12.3f, -y, x + 6, 16.2f, -y, x, 16.2f, -y, 0, 0, 1, 1);
            Models.white(signs);
            for (int i = 0; i < 12; i++) {
                double a = 2 * Math.PI * i / 12;
                plain.color(i % 2 == 0 ? 0.9f : 0.95f, i % 2 == 0 ? 0.2f : 0.8f, 0.25f);
                plain.sphere(x + (float) Math.cos(a) * 5.5f, 0.55f, -(y + (float) Math.sin(a) * 5.5f), 0.7f, 0.35f, 0.7f, 6, 3);
            }
        }
    }

    private void railway() {
        float y = RoadNetwork.RAIL_Y;
        float xa = -900, xb = (RoadNetwork.N - 1) * RoadNetwork.B + 900;
        concrete.strip(xa, y, xb, y, 2.4f, 0.05f, 2);
        // sleepers (skip over roads)
        plain.color(0.38f, 0.3f, 0.24f);
        for (float x = xa; x < xb; x += 1.1f) {
            if (onRoadX(x)) continue;
            plain.ground(x - 0.13f, y - 1.3f, x + 0.13f, y - 1.3f, x + 0.13f, y + 1.3f, x - 0.13f, y + 1.3f, 0.1f, 0, 0, 1, 1);
        }
        plain.color(0.55f, 0.55f, 0.58f);
        for (int side = -1; side <= 1; side += 2) {
            float ry = y + side * 0.72f;
            plain.box((xa + xb) / 2, 0.06f, -ry, xb - xa, 0.14f, 0.1f, false);
        }
        // crossings: barriers + lights + crossbuck
        for (int i = 0; i < net.rails.size(); i++) {
            RoadNetwork.LevelCrossing lc = net.rails.get(i);
            float hw = lc.seg.hw;
            for (int dir = -1; dir <= 1; dir += 2) {
                // dir=-1: northbound traffic (south side, right = east); dir=+1: southbound (north side, right = west)
                float px = lc.x - dir * (hw + 1.0f), py = y + dir * 5.2f;
                plain.color(0.95f, 0.95f, 0.95f);
                plain.cylinder(px, 0, -py, 0.12f, 0.12f, 3.2f, 6, false);
                plain.color(0.2f, 0.2f, 0.22f);
                plain.box(px, 0, -py, 0.5f, 1.1f, 0.5f, false);
                Barrier b = new Barrier();
                b.lc = lc;
                b.px = px;
                b.pn = py;
                b.dx = dir;
                b.dn = 0;
                b.len = hw + 0.3f;
                barriers.add(b);
                // flashing lights facing approaching traffic (south side faces south)
                float fn = dir < 0 ? -1 : 1;
                railLights.add(new float[]{px - 0.25f, 2.6f, -py, 0, fn, i});
                railLights.add(new float[]{px + 0.25f, 2.6f, -py, 0, fn, i});
                signPole(px, py, 0, fn, SignArt.CROSSBUCK, 3.6f, 1.1f);
                // T-sign 60 m before
                signPole(px - dir * 0.4f, y + dir * 55f, 0, fn, SignArt.HEMZEMIN, 2.2f, 0.85f);
            }
        }
    }

    private boolean onRoadX(float x) {
        for (int i = 0; i < RoadNetwork.N; i++) {
            Segment s = net.segment(i, 0, i, 1);
            if (Math.abs(x - i * RoadNetwork.B) < s.hw + 0.5f) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ signs & traffic lights
    /** Sign on a pole at world (x,n) facing (fx,fn) (towards the drivers who should read it). */
    void signPole(float x, float n, float fx, float fn, int id, float h, float size) {
        plain.color(0.6f, 0.62f, 0.65f);
        plain.cylinder(x, 0, -n, 0.05f, 0.05f, h, 6, false);
        signFace(x, n, fx, fn, id, h, size);
    }

    void signFace(float x, float n, float fx, float fn, int id, float h, float size) {
        float rx = -fn, rn = fx;   // viewer's right
        float ox = fx * 0.06f, on = fn * 0.06f;
        float[] uv = Textures.signUV(id);
        signs.color(1, 1, 1);
        signs.uvRect(uv[0], uv[3], uv[2], uv[1]);
        float s2 = size / 2;
        float bx0 = x + ox - rx * s2, bn0 = n + on - rn * s2, bx1 = x + ox + rx * s2, bn1 = n + on + rn * s2;
        signs.quad(bx0, h - s2, -bn0, bx1, h - s2, -bn1, bx1, h + s2, -bn1, bx0, h + s2, -bn0, 0, 0, 1, 1);
        // back side: same silhouette, dark grey
        signs.color(0.38f, 0.4f, 0.42f);
        float cx0 = x + ox * 0.5f - rx * s2, cn0 = n + on * 0.5f - rn * s2, cx1 = x + ox * 0.5f + rx * s2, cn1 = n + on * 0.5f + rn * s2;
        signs.quad(cx1, h - s2, -cn1, cx0, h - s2, -cn0, cx0, h + s2, -cn0, cx1, h + s2, -cn1, 0, 0, 1, 1);
        Models.white(signs);
    }

    private void junctionFurniture() {
        for (Node nd : net.nodes) {
            for (Arm a : nd.arms) {
                float dx = -a.ux, dy = -a.uy;           // travel direction of incoming traffic
                float rx = dy, ry = -dx;                 // its right side
                float hw = a.seg.hw;
                float side = hw + 1.3f;
                float fx = a.ux, fn = a.uy;              // sign faces the approaching drivers
                float bx = nd.x + a.ux * (nd.r + 9) + rx * side, by = nd.y + a.uy * (nd.r + 9) + ry * side;
                switch (nd.control) {
                    case STOP:
                        signPole(bx, by, fx, fn, a.sign == RoadNetwork.SIGN_STOP ? SignArt.DUR : SignArt.ANA_YOL, 2.2f, 0.85f);
                        break;
                    case YIELD:
                        signPole(bx, by, fx, fn, a.sign == RoadNetwork.SIGN_YIELD ? SignArt.YOL_VER : SignArt.ANA_YOL, 2.2f, 0.9f);
                        break;
                    case ROUNDABOUT:
                        signPole(bx, by, fx, fn, SignArt.YOL_VER, 2.2f, 0.9f);
                        signFace(bx, by, fx, fn, SignArt.ADA_ETRAFI, 3.1f, 0.75f);
                        break;
                    case SIGNAL: {
                        float lx = nd.x + a.ux * (nd.r + 7.2f) + rx * (hw + 0.7f), ly = nd.y + a.uy * (nd.r + 7.2f) + ry * (hw + 0.7f);
                        trafficLight(nd, a, lx, ly, fx, fn);
                        if (a.seg.avenue) {
                            // second head on the median, left of the approaching traffic
                            float mx = nd.x + a.ux * (nd.r + 7.2f) - rx * 0.1f, my = nd.y + a.uy * (nd.r + 7.2f) - ry * 0.1f;
                            trafficLight(nd, a, mx, my, fx, fn);
                        }
                        break;
                    }
                    default:
                        break;
                }
                // advance warning signs ~55 m before the junction
                float len = a.seg.len - a.other.r - nd.r;
                if (len > 80) {
                    float wx = nd.x + a.ux * (nd.r + 55) + rx * side, wy = nd.y + a.uy * (nd.r + 55) + ry * side;
                    int id = -1;
                    switch (nd.control) {
                        case SIGNAL: id = SignArt.ISIKLI; break;
                        case ROUNDABOUT: id = SignArt.DONEL_KAVSAK; break;
                        case UNCONTROLLED: id = SignArt.KONTROLSUZ; break;
                        case STOP: case YIELD: if (!a.major) id = SignArt.ANA_YOL_KAVSAK; break;
                        default: break;
                    }
                    if (id >= 0 && !(a.seg.rail != null && Math.abs(wy - RoadNetwork.RAIL_Y) < 30)) signPole(wx, wy, fx, fn, id, 2.2f, 0.85f);
                }
            }
        }
        // crosswalk signs (both sides of the road)
        for (RoadNetwork.Crosswalk cw : net.crosswalks) {
            float px = cw.ay, py = -cw.ax;
            for (int side = -1; side <= 1; side += 2) {
                float x = cw.cx + px * (cw.half + 0.2f) * side, y = cw.cy + py * (cw.half + 0.2f) * side;
                // facing the traffic that approaches on that side: traffic on the right-hand side of travel
                float fx = cw.ax * side, fn = cw.ay * side;
                // traffic heading -a has its right side at +p... pick facing by side
                signPole(x, y, -fx * (side > 0 ? 1 : 1), -fn, SignArt.YAYA_GECIDI, 2.4f, 0.75f);
                if (cw.school) signFace(x, y, -fx, -fn, SignArt.OKUL_GECIDI, 3.2f, 0.8f);
            }
        }
    }

    private void trafficLight(Node nd, Arm a, float x, float y, float fx, float fn) {
        plain.color(0.25f, 0.27f, 0.3f);
        plain.cylinder(x, 0, -y, 0.09f, 0.08f, 3.4f, 6, false);
        float rx = -fn, rn = fx;
        // housing
        plain.color(0.1f, 0.1f, 0.11f);
        float hx = x, hy = y;
        float w = 0.38f, d = 0.3f;
        plain.setTransform(hx, 0, -hy, (float) Math.atan2(fx, -fn), 1);
        plain.box(0, 2.35f, 0, w, 1.15f, d, true);
        plain.color(0.95f, 0.85f, 0.1f);
        plain.box(0, 2.3f, -0.02f, w + 0.12f, 1.25f, 0.04f, false);   // yellow back plate
        plain.resetTransform();
        float[] ys = {3.18f, 2.92f, 2.66f};
        float[] ysAdj = {3.15f, 2.92f, 2.69f};
        for (int k = 0; k < 3; k++) {
            Lamp l = new Lamp();
            l.node = nd;
            l.group = a.group * 10 + k;    // k: 0 red, 1 amber, 2 green
            l.x = hx + fx * (d / 2 + 0.02f);
            l.y = ysAdj[k] - 0.18f;
            l.z = -(hy + fn * (d / 2 + 0.02f));
            l.fx = fx;
            l.fn = fn;
            lamps.add(l);
        }
    }

    private void segmentSigns() {
        for (Segment s : net.segments) {
            for (int dir = 0; dir < 2; dir++) {
                Node from = dir == 0 ? s.a : s.b;
                float ux = dir == 0 ? s.ux : -s.ux, uy = dir == 0 ? s.uy : -s.uy;
                float rx = uy, ry = -ux;
                float d = from.r + 16;
                float x = from.x + ux * d + rx * (s.hw + 1.3f), y = from.y + uy * d + ry * (s.hw + 1.3f);
                int id = s.limit == 30 ? SignArt.SPEED30 : s.limit == 70 ? SignArt.SPEED70 : SignArt.SPEED50;
                if (!nearCrosswalk(x, y, 2)) signPole(x, y, -ux, -uy, id, 2.2f, 0.8f);
                if (s.school) signFace(x, y, -ux, -uy, SignArt.OKUL_GECIDI, 3.1f, 0.8f);
                if (s.hospital) {
                    signFace(x, y, -ux, -uy, SignArt.KORNA_YASAK, 3.1f, 0.75f);
                    float hx = from.x + ux * (from.r + 30) + rx * (s.hw + 1.3f), hy = from.y + uy * (from.r + 30) + ry * (s.hw + 1.3f);
                    signPole(hx, hy, -ux, -uy, SignArt.HASTANE, 2.2f, 0.8f);
                }
            }
            if (s.parkFrom >= 0) {
                float[] p = new float[4];
                Path l = s.ab[s.lanes - 1];
                l.sample(s.parkFrom + 1, p);
                float rx = p[3], ry = -p[2];
                signPole(p[0] + rx * (s.hw - l.seg.laneOff(l.laneIdx) + 1.3f), p[1] + ry * (s.hw - l.seg.laneOff(l.laneIdx) + 1.3f), -p[2], -p[3], SignArt.PARK_YERI, 2.2f, 0.8f);
            }
            if (s.busStop) {
                float[] p = new float[4];
                Path l = s.ab[s.lanes - 1];
                l.sample(s.busFrom + 2, p);
                float rx = p[3], ry = -p[2];
                float off = s.hw - l.seg.laneOff(l.laneIdx) + 1.3f;
                signPole(p[0] + rx * off, p[1] + ry * off, -p[2], -p[3], SignArt.DURAK, 2.4f, 0.8f);
                l.sample(s.busFrom - 12, p);
                signPole(p[0] + rx * off, p[1] + ry * off, -p[2], -p[3], SignArt.PARK_YASAK, 2.2f, 0.7f);
                // shelter
                l.sample((s.busFrom + s.busTo) / 2, p);
                float sx = p[0] + rx * (off + 1.2f), sy = p[1] + ry * (off + 1.2f);
                plain.color(0.3f, 0.32f, 0.35f);
                plain.setTransform(sx, CURB_H, -sy, (float) Math.atan2(p[2], -p[3]), 1);
                plain.box(-1.6f, 0, 0, 0.08f, 2.4f, 0.08f, false);
                plain.box(1.6f, 0, 0, 0.08f, 2.4f, 0.08f, false);
                plain.color(0.6f, 0.75f, 0.85f, 1f);
                plain.box(0, 0.3f, -0.6f, 3.2f, 2.0f, 0.05f, false);
                plain.color(0.85f, 0.2f, 0.2f);
                plain.box(0, 2.4f, -0.1f, 3.6f, 0.12f, 1.6f, false);
                plain.color(0.4f, 0.3f, 0.2f);
                plain.box(0, 0.45f, -0.35f, 2.6f, 0.08f, 0.4f, false);
                plain.resetTransform();
            }
        }
    }

    private void outskirts() {
        float maxC = (RoadNetwork.N - 1) * RoadNetwork.B;
        // outer sidewalks + houses along the boundary roads
        for (int side = 0; side < 4; side++) {
            for (float t = 20; t < maxC - 20; t += 24 + rnd.nextFloat() * 10) {
                float x, y, fx, fy;
                switch (side) {
                    case 0: x = t; y = -22; fx = 0; fy = 1; break;
                    case 1: x = t; y = maxC + 22; fx = 0; fy = -1; break;
                    case 2: x = -22; y = t; fx = 1; fy = 0; break;
                    default: x = maxC + 22; y = t; fx = -1; fy = 0; break;
                }
                if (Math.abs(y - RoadNetwork.RAIL_Y) < 20) continue;
                if (rnd.nextInt(3) == 0) tree(x, y, 0, 1.2f);
                else building(x, y, 10 + rnd.nextFloat() * 6, 10, fx, fy, 1 + rnd.nextInt(3));
            }
        }
        // outer sidewalk strips
        float off = 0;
        for (int i = 0; i < 4; i++) {
            float hw = 3.5f;
            switch (i) {
                case 0: sidewalk.strip(-10, -hw - 2, maxC + 10, -hw - 2, 2, CURB_H, 3); break;
                case 1: sidewalk.strip(-10, maxC + hw + 2, maxC + 10, maxC + hw + 2, 2, CURB_H, 3); break;
                case 2: sidewalk.strip(-hw - 2, -10, -hw - 2, maxC + 10, 2, CURB_H, 3); break;
                default: sidewalk.strip(maxC + hw + 2, -10, maxC + hw + 2, maxC + 10, 2, CURB_H, 3); break;
            }
        }
        // fields of trees in the countryside
        for (int i = 0; i < 160; i++) {
            float a = rnd.nextFloat() * 6.283f, r = 380 + rnd.nextFloat() * 400;
            float x = 300 + (float) Math.cos(a) * r, y = 300 + (float) Math.sin(a) * r;
            if (Math.abs(y - RoadNetwork.RAIL_Y) < 10) continue;
            tree(x, y, 0, 1.3f + rnd.nextFloat());
        }
    }
}
