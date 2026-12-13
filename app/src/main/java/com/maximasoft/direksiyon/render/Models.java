package com.maximasoft.direksiyon.render;

import com.maximasoft.direksiyon.engine.CarSpec;

/**
 * Low-poly models built in code. Local frame: +Z forward, +Y up, +X = left side of the car.
 * Car meshes are textured with the sign atlas (most vertices sample its white cell).
 */
public final class Models {
    static final float[] GLASS = {0.09f, 0.12f, 0.16f};
    static final float[] TYRE = {0.08f, 0.08f, 0.09f};
    static final float[] RIM = {0.72f, 0.74f, 0.77f};
    static final float[] TRIM = {0.12f, 0.12f, 0.13f};

    public static void white(MeshBuilder m) {
        float[] uv = Textures.signUV(62);
        m.uvPoint((uv[0] + uv[2]) / 2, (uv[1] + uv[3]) / 2);
    }

    static final float[] TINT = {1f, 0f, 1f};
    static final float[] UNDER = {0.05f, 0.05f, 0.06f};
    static final float[] CHROME = {0.82f, 0.84f, 0.87f};
    static final float[] DARK = {0.09f, 0.09f, 0.1f};

    public static MeshBuilder car(int model) {
        CarSpec s = CarSpec.ALL[model];
        MeshBuilder m = new MeshBuilder();
        white(m);
        float L = s.len, hw = s.width / 2, H = s.height;
        switch (model) {
            case CarSpec.BUS: bus(m, L, hw, H); return m;
            case CarSpec.TRUCK: truck(m, L, hw, H); return m;
            case CarSpec.TOW: tow(m, L, hw, H); return m;
            default: break;
        }
        if (CarSpec.isMoto(model)) { moto(m, model, true, true); return m; }
        boolean box = model == CarSpec.VAN || model == CarSpec.MINIBUS || model == CarSpec.AMBULANCE;
        boolean coupe = model == CarSpec.COUPE, ev = model == CarSpec.EV;
        boolean suv = model == CarSpec.SUV || model == CarSpec.CROSSOVER;
        float clear = model == CarSpec.SUV ? 0.23f : model == CarSpec.CROSSOVER ? 0.21f : coupe ? 0.13f : box ? 0.2f : 0.16f;
        float belt = box ? 1.0f : (model == CarSpec.SUV ? 1.08f : model == CarSpec.CROSSOVER ? 1.02f : coupe ? 0.86f : 0.95f);
        float wr = model == CarSpec.SUV ? 0.37f : model == CarSpec.CROSSOVER ? 0.35f : coupe ? 0.33f : (box ? 0.33f : 0.31f);
        float wsBase, roofF, roofR, rearBase;
        switch (model) {
            case CarSpec.CITY: wsBase = L / 2 - 1.05f; roofF = L / 2 - 1.65f; roofR = -L / 2 + 0.4f; rearBase = -L / 2 + 0.1f; break;
            case CarSpec.WAGON: wsBase = L / 2 - 1.4f; roofF = L / 2 - 2.1f; roofR = -L / 2 + 0.3f; rearBase = -L / 2 + 0.1f; break;
            case CarSpec.CROSSOVER: wsBase = L / 2 - 1.3f; roofF = L / 2 - 2.0f; roofR = -L / 2 + 0.5f; rearBase = -L / 2 + 0.15f; break;
            case CarSpec.COUPE: wsBase = L / 2 - 1.55f; roofF = L / 2 - 2.45f; roofR = -L / 2 + 1.5f; rearBase = -L / 2 + 0.6f; break;
            case CarSpec.HATCH: wsBase = L / 2 - 1.25f; roofF = L / 2 - 1.95f; roofR = -L / 2 + 0.45f; rearBase = -L / 2 + 0.12f; break;
            case CarSpec.SUV: wsBase = L / 2 - 1.3f; roofF = L / 2 - 2.0f; roofR = -L / 2 + 0.35f; rearBase = -L / 2 + 0.12f; break;
            case CarSpec.EV: wsBase = L / 2 - 1.35f; roofF = L / 2 - 2.25f; roofR = -L / 2 + 1.35f; rearBase = -L / 2 + 0.55f; break;
            case CarSpec.VAN: case CarSpec.MINIBUS: case CarSpec.AMBULANCE:
                wsBase = L / 2 - 0.85f; roofF = L / 2 - 1.35f; roofR = -L / 2 + 0.06f; rearBase = -L / 2 + 0.04f; break;
            default: wsBase = L / 2 - 1.45f; roofF = L / 2 - 2.15f; roofR = -L / 2 + 1.35f; rearBase = -L / 2 + 0.95f; break;
        }
        float zf = L / 2, zr = -L / 2;
        float hoodF = belt - (box ? 0.06f : coupe ? 0.13f : 0.1f);

        // ---- lower body: rounded sections lofted from the rear bumper to the nose
        float[] zs = {zr, zr + 0.06f, zr + 0.22f, zr + 0.6f, 0, wsBase, (wsBase + zf - 0.28f) / 2, zf - 0.28f, zf - 0.1f, zf};
        float[][] sec = {
                {clear + 0.12f, belt - 0.16f, hw - 0.14f},
                {clear + 0.04f, belt - 0.05f, hw - 0.06f},
                {clear, belt, hw - 0.015f},
                {clear, belt, hw},
                {clear, belt, hw},
                {clear, belt, hw},
                {clear, belt - (belt - hoodF) * 0.45f, hw - 0.01f},
                {clear, hoodF, hw - 0.03f},
                {clear + 0.02f, hoodF - 0.07f, hw - 0.09f},
                {clear + 0.08f, hoodF - 0.2f, hw - 0.18f}};
        float[][][] rings = new float[zs.length][][];
        for (int i = 0; i < zs.length; i++) rings[i] = bodyRing(sec[i][0], sec[i][1], sec[i][2]);
        final boolean clad = suv;
        loft(m, zs, rings, true, TINT, (i, j) -> j == 0 || j == 19 ? UNDER : clad && (j <= 3 || j >= 16) ? TRIM : TINT);

        // ---- greenhouse: glass, roof, pillars (A, B, C) in one lofted shell
        float wb = hw - 0.05f, wt = hw - (box ? 0.09f : coupe ? 0.24f : 0.2f);
        float bp = (wsBase + rearBase) / 2 + (box ? 0.2f : 0.05f);
        float cw = box ? 0.05f : model == CarSpec.WAGON ? 0.3f : model == CarSpec.HATCH || model == CarSpec.CITY || suv ? 0.24f : 0.12f;
        float rh = H - belt;
        float[] cz = {rearBase, (rearBase + roofR) / 2, roofR, roofR + cw, bp - 0.06f, bp + 0.06f, roofF, (roofF + wsBase) / 2, wsBase};
        float[] cyt = {belt, belt + rh * (box ? 0.9f : 0.68f), H - 0.01f, H, H, H, H - 0.01f, belt + rh * (box ? 0.72f : 0.6f), belt};
        float[][][] cr = new float[cz.length][][];
        for (int i = 0; i < cz.length; i++) cr[i] = cabinRing(wb, wt, belt - 0.08f, cyt[i]);
        final float[] roofCol = ev ? GLASS : TINT;
        final float[] bCol = box ? TINT : TRIM;
        loft(m, cz, cr, false, null, (i, j) -> {
            boolean top = j >= 2 && j <= 9;
            if (top) return i >= 2 && i <= 5 ? roofCol : GLASS;
            if (i <= 2 || i >= 6) return TINT;
            if (i == 4) return bCol;
            return GLASS;
        });
        // window base trim
        m.color(TRIM);
        for (int sd = -1; sd <= 1; sd += 2) beam(m, sd * (wb - 0.012f), belt + 0.004f, rearBase + 0.04f, sd * (wb - 0.012f), belt + 0.004f, wsBase - 0.04f, 0.03f);
        // roof rails / spoiler / antenna
        if (suv || model == CarSpec.WAGON) {
            m.color(TRIM);
            for (int sd = -1; sd <= 1; sd += 2) beam(m, sd * (wt - 0.07f), H + 0.035f, roofR + 0.08f, sd * (wt - 0.07f), H + 0.035f, roofF - 0.06f, 0.035f);
        }
        if (model == CarSpec.HATCH || model == CarSpec.CITY || model == CarSpec.CROSSOVER) {
            m.tint();
            m.box(0, H - 0.03f, roofR + 0.05f, (wt - 0.05f) * 2, 0.045f, 0.16f, false);
        }
        if (coupe) {
            m.tint();
            m.box(0, belt - 0.01f, zr + 0.16f, (hw - 0.22f) * 2, 0.05f, 0.12f, false);
        }
        if (!box) {
            m.color(TRIM);
            m.box(0, H, roofR + (roofF - roofR) * 0.12f, 0.05f, 0.06f, 0.16f, false);
        }

        if (model == CarSpec.AMBULANCE) {
            m.color(0.85f, 0.1f, 0.1f);
            m.box(0, belt - 0.42f, 0, s.width + 0.02f, 0.14f, L * 0.98f, false);
            // "112 ACİL" side labels
            float[] uv = Textures.signUV(57);
            m.color(1, 1, 1);
            m.uvRect(uv[0], uv[3], uv[2], uv[1]);
            m.quad(hw + 0.02f, belt - 0.25f, 0.6f, hw + 0.02f, belt - 0.25f, -0.9f, hw + 0.02f, belt + 0.25f, -0.9f, hw + 0.02f, belt + 0.25f, 0.6f, 0, 0, 1, 1);
            m.quad(-hw - 0.02f, belt - 0.25f, -0.9f, -hw - 0.02f, belt - 0.25f, 0.6f, -hw - 0.02f, belt + 0.25f, 0.6f, -hw - 0.02f, belt + 0.25f, -0.9f, 0, 0, 1, 1);
            white(m);
            m.color(0.2f, 0.2f, 0.22f);
            m.box(0, H - 0.02f, roofF - 0.2f, s.width * 0.7f, 0.12f, 0.3f, false);
        }
        if (model == CarSpec.MINIBUS) {
            m.color(0.1f, 0.35f, 0.75f);
            m.box(0, belt - 0.3f, 0, s.width + 0.02f, 0.1f, L * 0.98f, false);
        }
        if (model == CarSpec.TAXI) {
            float[] uv = Textures.signUV(58);
            m.color(1, 0.85f, 0.1f);
            m.box(0, H, (roofF + roofR) / 2, 0.55f, 0.2f, 0.22f, false);
            m.color(1, 1, 1);
            m.uvRect(uv[0], uv[3], uv[2], uv[1]);
            float zc = (roofF + roofR) / 2 + 0.115f;
            m.quad(-0.27f, H + 0.01f, zc, 0.27f, H + 0.01f, zc, 0.27f, H + 0.19f, zc, -0.27f, H + 0.19f, zc, 0, 0, 1, 1);
            white(m);
            // checker band
            m.color(0.1f, 0.1f, 0.1f);
            m.box(0, belt - 0.2f, 0, s.width + 0.02f, 0.06f, L * 0.6f, false);
        }

        // ---- front: headlights with LED strip, grille, intake, plate
        float yH = hoodF - 0.25f;
        for (int sd = -1; sd <= 1; sd += 2) {
            m.color(0.78f, 0.81f, 0.86f);
            beam(m, sd * (hw - 0.07f), yH, zf - 0.2f, sd * (hw - 0.42f), yH + 0.01f, zf - 0.035f, 0.1f);
            m.color(1f, 1f, 1f);
            beam(m, sd * (hw - 0.075f), yH + 0.055f, zf - 0.19f, sd * (hw - 0.4f), yH + 0.062f, zf - 0.02f, 0.022f);
            m.color(0.2f, 0.22f, 0.25f);
            beam(m, sd * (hw - 0.3f), yH - 0.005f, zf - 0.06f, sd * (hw - 0.22f), yH - 0.002f, zf - 0.1f, 0.06f);
        }
        if (ev) {
            m.color(1f, 1f, 1f);
            beam(m, -(hw - 0.42f), yH + 0.06f, zf - 0.02f, hw - 0.42f, yH + 0.06f, zf - 0.02f, 0.02f);
        } else {
            m.color(TRIM);
            float gy = hoodF - (coupe ? 0.26f : 0.3f);
            beam(m, -(hw - 0.48f), gy, zf - 0.01f, hw - 0.48f, gy, zf - 0.01f, coupe ? 0.09f : 0.12f);
            m.color(CHROME);
            m.box(0, gy - 0.03f, zf + 0.055f, 0.1f, 0.06f, 0.02f, false);
        }
        m.color(0.04f, 0.04f, 0.045f);
        float iy = clear + (coupe ? 0.09f : 0.14f);
        beam(m, -(hw - 0.35f), iy, zf - 0.035f, hw - 0.35f, iy, zf - 0.035f, coupe ? 0.08f : 0.1f);
        plate(m, clear + (coupe ? 0.15f : 0.2f), zf + 0.005f);

        // ---- rear: tail lights, light bar, diffuser, exhaust, plate
        float yT = belt - 0.2f;
        for (int sd = -1; sd <= 1; sd += 2) {
            m.color(0.6f, 0.03f, 0.04f);
            beam(m, sd * (hw - 0.06f), yT, zr + 0.2f, sd * (hw - 0.4f), yT, zr + 0.025f, 0.09f);
            m.color(1f, 0.2f, 0.14f);
            beam(m, sd * (hw - 0.08f), yT + 0.012f, zr + 0.18f, sd * (hw - 0.38f), yT + 0.012f, zr + 0.012f, 0.028f);
        }
        if (ev || coupe) {
            m.color(0.85f, 0.08f, 0.08f);
            beam(m, -(hw - 0.4f), yT + 0.02f, zr + 0.015f, hw - 0.4f, yT + 0.02f, zr + 0.015f, 0.025f);
        }
        m.color(TRIM);
        beam(m, -(hw - 0.3f), clear + 0.16f, zr + 0.02f, hw - 0.3f, clear + 0.16f, zr + 0.02f, 0.1f);
        if (!ev) {
            m.color(CHROME);
            beam(m, -(hw - 0.42f), clear + 0.13f, zr + 0.05f, -(hw - 0.42f), clear + 0.13f, zr - 0.04f, 0.07f);
        }
        plate(m, clear + 0.26f, zr - 0.005f);

        // ---- sides: mirrors, door seams, handles
        for (int sd = -1; sd <= 1; sd += 2) {
            m.tint();
            beam(m, sd * (wb - 0.02f), belt + 0.05f, wsBase - 0.12f, sd * (hw + 0.15f), belt + 0.08f, wsBase - 0.16f, 0.1f);
            m.color(GLASS);
            m.box(sd * (hw + 0.09f), belt + 0.025f, wsBase - 0.215f, 0.15f, 0.09f, 0.01f, false);
        }
        float wz = zf - (box ? 0.7f : 0.78f), rz = zr + (box ? 0.75f : 0.72f);
        float rearSeam = Math.max(rz + wr + 0.12f, roofR + cw * 0.4f);
        float[] seams = coupe ? new float[]{wsBase - 0.04f, bp + 0.3f} : box ? new float[]{wsBase - 0.04f, bp + 0.35f} : new float[]{wsBase - 0.04f, bp, rearSeam};
        float sy0 = clear + 0.1f, sy1 = belt - 0.1f;
        for (int sd = -1; sd <= 1; sd += 2) {
            float x = sd * (hw + 0.003f);
            m.color(0.03f, 0.03f, 0.035f);
            for (float z : seams) m.quad(x, sy0, z - 0.004f, x, sy0, z + 0.004f, x, sy1, z + 0.004f, x, sy1, z - 0.004f, 0, 0, 1, 1);
            m.color(TRIM);
            m.box(sd * (hw + 0.008f), belt - 0.16f, seams[1] - 0.22f, 0.016f, 0.03f, 0.13f, false);
            if (seams.length > 2) m.box(sd * (hw + 0.008f), belt - 0.16f, seams[2] + 0.16f, 0.016f, 0.03f, 0.13f, false);
        }

        // ---- wheels in dark wheel arches
        for (int k = 0; k < 2; k++) {
            float z = k == 0 ? wz : rz;
            for (int sd = -1; sd <= 1; sd += 2) arch(m, sd * (hw + 0.012f), z, wr, wr + 0.075f, clear);
        }
        carWheels(m, hw, wr, wz, rz);
        return m;
    }

    /** Dark wheel-arch opening on the body side: the part of a circle above the sill. */
    private static void arch(MeshBuilder m, float x, float z, float cy, float r, float sill) {
        m.color(0.025f, 0.025f, 0.03f);
        float th = (float) Math.asin(Math.max(-1, Math.min(1, (cy - sill) / r)));
        int n = 14;
        float a0 = -th, a1 = (float) Math.PI + th;
        for (int i = 0; i < n; i++) {
            float b0 = a0 + (a1 - a0) * i / n, b1 = a0 + (a1 - a0) * (i + 1) / n;
            m.tri(x, cy, z, x, cy + (float) Math.sin(b0) * r, z + (float) Math.cos(b0) * r, x, cy + (float) Math.sin(b1) * r, z + (float) Math.cos(b1) * r, 0, 0, 0, 0, 0, 0);
        }
        m.tri(x, cy, z, x, cy + (float) Math.sin(a1) * r, z + (float) Math.cos(a1) * r, x, cy + (float) Math.sin(a0) * r, z + (float) Math.cos(a0) * r, 0, 0, 0, 0, 0, 0);
    }

    /** Tyres with five-spoke alloy rims standing a little proud of the body sides. */
    private static void carWheels(MeshBuilder m, float hw, float wr, float zf, float zr) {
        float tw = 0.215f, face = hw + 0.03f, wx = face - tw / 2;
        for (int i = 0; i < 4; i++) {
            float sd = i % 2 == 0 ? 1 : -1, z = i < 2 ? zf : zr;
            m.color(TYRE);
            m.wheel(sd * wx, wr, z, wr, tw, 20);
            m.color(RIM);
            m.wheel(sd * (face + 0.006f), wr, z, wr * 0.7f, 0.012f, 18);
            m.color(0.07f, 0.07f, 0.08f);
            m.wheel(sd * (face + 0.018f), wr, z, wr * 0.6f, 0.012f, 16);
            m.color(0.5f, 0.5f, 0.52f);
            m.wheel(sd * (face + 0.026f), wr, z, wr * 0.42f, 0.004f, 14);
            m.color(RIM);
            for (int k = 0; k < 5; k++) {
                double a = 2 * Math.PI * k / 5 + 0.3;
                float c = (float) Math.cos(a), sn = (float) Math.sin(a);
                beam(m, sd * (face + 0.034f), wr + c * wr * 0.12f, z + sn * wr * 0.12f, sd * (face + 0.026f), wr + c * wr * 0.64f, z + sn * wr * 0.64f, 0.034f);
            }
            m.wheel(sd * (face + 0.046f), wr, z, wr * 0.15f, 0.016f, 10);
        }
    }

    // ------------------------------------------------------------------ lofted surfaces
    interface QuadColor { float[] at(int station, int segment); }

    /** Rounded section (closed ring of 20 points, x/y) from yb to yt with half width w. */
    static float[][] bodyRing(float yb, float yt, float w) {
        float h = yt - yb;
        float rb = Math.min(0.07f, h * 0.25f), rt = Math.min(0.16f, Math.min(h * 0.32f, w * 0.6f));
        float c = Math.min(0.015f, h * 0.05f);
        float[][] half = {
                {0, yb}, {w - rb, yb}, {w - rb + rb * 0.7071f, yb + rb - rb * 0.7071f}, {w, yb + rb},
                {w, (yb + yt) / 2}, {w * 0.995f, yt - rt},
                {w - rt + rt * 0.866f, yt - rt + rt * 0.5f}, {w - rt + rt * 0.5f, yt - rt + rt * 0.866f}, {w - rt, yt},
                {(w - rt) * 0.5f, yt + c}, {0, yt + c * 1.3f}};
        float[][] ring = new float[20][];
        System.arraycopy(half, 0, ring, 0, 11);
        for (int i = 9; i >= 1; i--) ring[20 - i] = new float[]{-half[i][0], half[i][1]};
        return ring;
    }

    /** Open section of the greenhouse (13 points): side glass from the belt line, rounded roof edge. */
    static float[][] cabinRing(float wb, float wt, float yb, float yt) {
        float h = Math.max(0, yt - yb);
        float rr = Math.min(0.12f, h * 0.35f), c = Math.min(0.015f, h * 0.04f);
        float ys = yt - rr;
        float[][] half = {{wb, yb}, {wb + (wt - wb) * 0.55f, yb + (ys - yb) * 0.55f}, {wt, ys},
                {wt - rr + rr * 0.7071f, ys + rr * 0.7071f}, {wt - rr, yt}, {(wt - rr) * 0.5f, yt + c}, {0, yt + c * 1.3f}};
        float[][] ring = new float[13][];
        System.arraycopy(half, 0, ring, 0, 7);
        for (int i = 5; i >= 0; i--) ring[12 - i] = new float[]{-half[i][0], half[i][1]};
        return ring;
    }

    /** Smooth-shaded surface through rings placed at the given z stations; optional end caps. */
    static void loft(MeshBuilder m, float[] zs, float[][][] rings, boolean closed, float[] capColor, QuadColor col) {
        int ns = zs.length, nr = rings[0].length;
        float[][][] P = new float[ns][nr][];
        for (int i = 0; i < ns; i++) for (int j = 0; j < nr; j++) P[i][j] = new float[]{rings[i][j][0], rings[i][j][1], zs[i]};
        float[][][] N = new float[ns][nr][];
        for (int i = 0; i < ns; i++) {
            int ip = Math.min(i + 1, ns - 1), im = Math.max(i - 1, 0);
            for (int j = 0; j < nr; j++) {
                int jp = closed ? (j + 1) % nr : Math.min(j + 1, nr - 1), jm = closed ? (j - 1 + nr) % nr : Math.max(j - 1, 0);
                float ax = P[i][jp][0] - P[i][jm][0], ay = P[i][jp][1] - P[i][jm][1], az = P[i][jp][2] - P[i][jm][2];
                float bx = P[ip][j][0] - P[im][j][0], by = P[ip][j][1] - P[im][j][1], bz = P[ip][j][2] - P[im][j][2];
                float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
                float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                N[i][j] = l < 1e-7f ? new float[]{0, 1, 0} : new float[]{nx / l, ny / l, nz / l};
            }
        }
        int segs = closed ? nr : nr - 1;
        for (int i = 0; i < ns - 1; i++) {
            for (int j = 0; j < segs; j++) {
                int j1 = (j + 1) % nr;
                float[] c = col.at(i, j);
                m.color(c[0], c[1], c[2]);
                vtx(m, P[i][j], N[i][j]);
                vtx(m, P[i + 1][j], N[i + 1][j]);
                vtx(m, P[i + 1][j1], N[i + 1][j1]);
                vtx(m, P[i][j], N[i][j]);
                vtx(m, P[i + 1][j1], N[i + 1][j1]);
                vtx(m, P[i][j1], N[i][j1]);
            }
        }
        if (capColor == null) return;
        m.color(capColor[0], capColor[1], capColor[2]);
        for (int e = 0; e < 2; e++) {
            int i = e == 0 ? 0 : ns - 1;
            float cx = 0, cy = 0;
            for (int j = 0; j < nr; j++) { cx += P[i][j][0]; cy += P[i][j][1]; }
            cx /= nr; cy /= nr;
            for (int j = 0; j < nr; j++) {
                float[] a = P[i][j], b = P[i][(j + 1) % nr];
                m.tri(cx, cy, zs[i], a[0], a[1], a[2], b[0], b[1], b[2], 0, 0, 0, 0, 0, 0);
            }
        }
    }

    private static void vtx(MeshBuilder m, float[] p, float[] n) { m.v(p[0], p[1], p[2], n[0], n[1], n[2], 0, 0); }

    /** Lofted rounded body part (tank, tail, fairing) in the current colour; sec = {yb, yt, halfWidth} per station. */
    static void blob(MeshBuilder m, float[] zs, float[][] sec, float[] color) {
        float[][][] r = new float[zs.length][][];
        for (int i = 0; i < zs.length; i++) r[i] = bodyRing(sec[i][0], sec[i][1], sec[i][2]);
        loft(m, zs, r, true, color, (i, j) -> color);
    }

    private static void plate(MeshBuilder m, float y, float z) {
        m.color(0.97f, 0.97f, 0.97f);
        m.box(0, y, z, 0.52f, 0.11f, 0.01f, false);
        m.color(0.1f, 0.25f, 0.7f);
        m.box(0.22f, y, z + (z > 0 ? 0.006f : -0.006f), 0.07f, 0.11f, 0.01f, false);
    }

    private static void wheels(MeshBuilder m, float wx, float wr, float zf, float zr) {
        for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0 ? 1 : -1) * wx, z = i < 2 ? zf : zr;
            m.color(TYRE);
            m.wheel(x, wr, z, wr, 0.22f, 12);
            m.color(RIM);
            m.wheel(x + (x > 0 ? 0.03f : -0.03f), wr, z, wr * 0.58f, 0.2f, 8);
        }
        // wheel arches (dark) under the body
        m.color(0.04f, 0.04f, 0.05f);
    }

    private static void bus(MeshBuilder m, float L, float hw, float H) {
        m.tint();
        m.box(0, 0.35f, 0, hw * 2, 0.85f, L, false);
        m.color(GLASS);
        m.box(0, 1.2f, 0, hw * 2 + 0.01f, 1.35f, L - 0.3f, false);
        m.color(0.95f, 0.95f, 0.95f);
        m.box(0, 2.55f, 0, hw * 2, H - 2.55f, L, false);
        m.color(GLASS);
        m.box(0, 1.0f, L / 2 - 0.05f, hw * 2 - 0.2f, 1.6f, 0.12f, false);
        float[] uv = Textures.signUV(62);
        m.color(0.1f, 0.1f, 0.1f);
        m.box(0, 2.65f, L / 2 + 0.01f, hw * 1.4f, 0.3f, 0.02f, false);
        m.color(0.9f, 0.6f, 0.05f);
        m.box(0, 2.7f, L / 2 + 0.03f, hw * 1.2f, 0.2f, 0.02f, false);
        m.color(0.92f, 0.94f, 0.96f);
        m.box(hw - 0.35f, 0.6f, L / 2 + 0.01f, 0.4f, 0.15f, 0.02f, false);
        m.box(-(hw - 0.35f), 0.6f, L / 2 + 0.01f, 0.4f, 0.15f, 0.02f, false);
        m.color(0.6f, 0.05f, 0.05f);
        m.box(hw - 0.25f, 0.7f, -L / 2 - 0.01f, 0.3f, 0.3f, 0.02f, false);
        m.box(-(hw - 0.25f), 0.7f, -L / 2 - 0.01f, 0.3f, 0.3f, 0.02f, false);
        wheels(m, hw - 0.2f, 0.5f, L / 2 - 2.5f, -L / 2 + 3.0f);
    }

    private static void truck(MeshBuilder m, float L, float hw, float H) {
        float cab = 1.9f;
        float zc = L / 2 - cab / 2;
        m.tint();
        m.box(0, 0.45f, zc, hw * 2, 1.0f, cab, false);
        m.color(GLASS);
        m.box(0, 1.45f, zc + 0.15f, hw * 2 - 0.1f, 0.65f, cab - 0.4f, false);
        m.tint();
        m.box(0, 2.1f, zc, hw * 2, 0.12f, cab, false);
        m.color(0.9f, 0.9f, 0.88f);
        m.box(0, 0.75f, -cab / 2 + 0.05f, hw * 2 + 0.1f, H - 0.75f, L - cab - 0.1f, false);
        m.color(0.2f, 0.2f, 0.22f);
        m.box(0, 0.4f, -cab / 2, hw * 1.6f, 0.35f, L - cab, false);
        m.color(0.92f, 0.94f, 0.96f);
        m.box(hw - 0.3f, 0.7f, L / 2 + 0.01f, 0.35f, 0.14f, 0.02f, false);
        m.box(-(hw - 0.3f), 0.7f, L / 2 + 0.01f, 0.35f, 0.14f, 0.02f, false);
        wheels(m, hw - 0.18f, 0.42f, L / 2 - 1.0f, -L / 2 + 1.4f);
    }

    /** Flatbed tow truck: yellow cab in front, tilting bed behind, orange beacon bar. */
    private static void tow(MeshBuilder m, float L, float hw, float H) {
        float cab = 2.1f;
        float zc = L / 2 - cab / 2;
        m.tint();
        m.box(0, 0.5f, zc, hw * 2, 1.05f, cab, false);
        m.color(GLASS);
        m.box(0, 1.55f, zc + 0.12f, hw * 2 - 0.12f, 0.7f, cab - 0.45f, false);
        m.tint();
        m.box(0, 2.25f, zc, hw * 2, 0.12f, cab, false);
        // beacon bar
        m.color(0.15f, 0.15f, 0.16f);
        m.box(0, 2.37f, zc - 0.2f, hw * 1.4f, 0.08f, 0.3f, false);
        m.color(1f, 0.55f, 0.05f);
        m.box(0, 2.45f, zc - 0.2f, hw * 1.3f, 0.14f, 0.24f, false);
        // chassis and bed
        float bedLen = L - cab - 0.15f, bz = -L / 2 + bedLen / 2;
        m.color(0.18f, 0.18f, 0.2f);
        m.box(0, 0.45f, bz, hw * 1.5f, 0.45f, bedLen, false);
        m.color(0.32f, 0.33f, 0.36f);
        m.box(0, 0.9f, bz, hw * 2 + 0.06f, 0.15f, bedLen, false);
        // yellow-black warning stripes at the back
        for (int i = 0; i < 6; i++) {
            m.color(i % 2 == 0 ? 0.98f : 0.08f, i % 2 == 0 ? 0.75f : 0.08f, i % 2 == 0 ? 0.05f : 0.08f);
            float x = -hw + (i + 0.5f) * (hw * 2 / 6);
            m.box(x, 0.62f, -L / 2 - 0.02f, hw * 2 / 6, 0.22f, 0.03f, false);
        }
        // winch post behind the cab
        m.color(0.2f, 0.2f, 0.22f);
        m.box(0, 1.05f, L / 2 - cab - 0.1f, 0.5f, 1.0f, 0.2f, false);
        m.color(0.92f, 0.94f, 0.96f);
        m.box(hw - 0.3f, 0.8f, L / 2 + 0.01f, 0.35f, 0.14f, 0.02f, false);
        m.box(-(hw - 0.3f), 0.8f, L / 2 + 0.01f, 0.35f, 0.14f, 0.02f, false);
        m.color(0.6f, 0.05f, 0.05f);
        m.box(hw - 0.25f, 0.55f, -L / 2 - 0.04f, 0.3f, 0.14f, 0.02f, false);
        m.box(-(hw - 0.25f), 0.55f, -L / 2 - 0.04f, 0.3f, 0.14f, 0.02f, false);
        plate(m, 0.35f, L / 2 + 0.02f);
        wheels(m, hw - 0.18f, 0.46f, L / 2 - 1.05f, -L / 2 + 1.5f);
    }

    /** A person lying on the back along local +Z (head at +Z), on the ground (y = 0). */
    public static void lyingPerson(MeshBuilder m, float[] shirt, float[] pants, int skin) {
        float[][] skins = {{0.93f, 0.76f, 0.62f}, {0.78f, 0.58f, 0.42f}, {0.55f, 0.38f, 0.26f}};
        m.color(pants);
        m.box(0.11f, 0, -0.5f, 0.16f, 0.16f, 0.86f, false);
        m.box(-0.11f, 0, -0.5f, 0.16f, 0.16f, 0.86f, false);
        m.color(shirt);
        m.box(0, 0, 0.24f, 0.46f, 0.24f, 0.62f, false);
        m.box(0.32f, 0, 0.2f, 0.11f, 0.13f, 0.56f, false);
        m.box(-0.32f, 0, 0.2f, 0.11f, 0.13f, 0.56f, false);
        m.color(skins[skin % 3]);
        m.box(0, 0.01f, 0.7f, 0.22f, 0.22f, 0.24f, false);
        m.color(0.12f, 0.09f, 0.07f);
        m.box(0, 0.01f, 0.84f, 0.24f, 0.22f, 0.06f, false);
    }

    /** Ambulance stretcher along local Z, frame top at 0.62 m. */
    public static void stretcher(MeshBuilder m) {
        m.color(0.75f, 0.77f, 0.8f);
        for (int i = -1; i <= 1; i += 2)
            for (int j = -1; j <= 1; j += 2) m.box(i * 0.26f, 0.05f, j * 0.8f, 0.04f, 0.5f, 0.04f, false);
        m.color(0.95f, 0.55f, 0.08f);
        m.box(0, 0.55f, 0, 0.6f, 0.07f, 1.95f, false);
        m.color(0.96f, 0.96f, 0.98f);
        m.box(0, 0.6f, 0, 0.52f, 0.04f, 1.85f, false);
        m.color(0.2f, 0.2f, 0.22f);
        for (int i = -1; i <= 1; i += 2)
            for (int j = -1; j <= 1; j += 2) m.box(i * 0.26f, 0f, j * 0.8f, 0.06f, 0.08f, 0.08f, false);
    }

    /** Pedestrian parts appended to a dynamic batch. Facing +Z (local). */
    public static void pedestrian(MeshBuilder m, float[] shirt, float[] pants, int skin, float phase, boolean moving, boolean child) {
        float k = child ? 0.68f : 1f;
        float sw = moving ? (float) Math.sin(phase) * 0.22f : 0;
        float[][] skins = {{0.93f, 0.76f, 0.62f}, {0.78f, 0.58f, 0.42f}, {0.55f, 0.38f, 0.26f}};
        m.color(pants);
        m.box(0.1f * k, 0, sw * k, 0.15f * k, 0.86f * k, 0.18f * k, false);
        m.box(-0.1f * k, 0, -sw * k, 0.15f * k, 0.86f * k, 0.18f * k, false);
        m.color(shirt);
        m.box(0, 0.84f * k, 0, 0.44f * k, 0.62f * k, 0.25f * k, false);
        m.box(0.28f * k, 0.88f * k, -sw * 0.8f * k, 0.1f * k, 0.55f * k, 0.12f * k, false);
        m.box(-0.28f * k, 0.88f * k, sw * 0.8f * k, 0.1f * k, 0.55f * k, 0.12f * k, false);
        if (child) {
            m.color(0.85f, 0.15f, 0.15f);
            m.box(0, 0.95f * k, -0.2f * k, 0.34f * k, 0.4f * k, 0.16f * k, false);   // school bag
        }
        m.color(skins[skin % 3]);
        m.box(0, 1.47f * k, 0, 0.22f * k, 0.25f * k, 0.22f * k, false);
        m.color(0.12f, 0.09f, 0.07f);
        m.box(0, 1.68f * k, -0.01f * k, 0.24f * k, 0.08f * k, 0.24f * k, false);
    }

    /** Locomotive + wagons, front at z=0 going backwards along -Z. */
    public static MeshBuilder train() {
        MeshBuilder m = new MeshBuilder();
        white(m);
        float z = 0;
        for (int i = 0; i < 4; i++) {
            float len = i == 0 ? 18f : 25f;
            float zc = z - len / 2;
            m.color(0.95f, 0.95f, 0.95f);
            m.box(0, 0.9f, zc, 3.0f, 3.3f, len - 0.6f, false);
            m.color(0.8f, 0.08f, 0.1f);
            m.box(0, 1.5f, zc, 3.02f, 0.35f, len - 0.6f, false);
            m.color(GLASS);
            if (i == 0) m.box(0, 2.6f, -0.4f, 2.6f, 0.9f, 0.4f, false);
            else for (int w = 0; w < 6; w++) m.box(0, 2.3f, zc - len / 2 + 2.5f + w * 3.7f, 3.04f, 0.9f, 2.2f, false);
            m.color(0.2f, 0.2f, 0.22f);
            m.box(0, 0.35f, zc, 2.6f, 0.6f, len - 2f, false);
            m.color(0.3f, 0.3f, 0.32f);
            m.box(0, 4.2f, zc, 2.4f, 0.15f, len - 1f, false);
            z -= len;
        }
        m.color(1f, 0.95f, 0.7f);
        m.box(0, 1.2f, 0.01f, 0.4f, 0.3f, 0.02f, false);
        return m;
    }

    /** Car shadow: dark blurred quad (drawn with blending). */
    public static MeshBuilder shadow() {
        MeshBuilder m = new MeshBuilder();
        white(m);
        int n = 4;
        for (int i = 0; i < n; i++) {
            float k = 1f + i * 0.08f;
            m.color(0, 0, 0, 0.16f);
            m.quad(-0.5f * k, 0.03f, 0.5f * k, 0.5f * k, 0.03f, 0.5f * k, 0.5f * k, 0.03f, -0.5f * k, -0.5f * k, 0.03f, -0.5f * k, 0, 0, 1, 1);
        }
        return m;
    }

    // ------------------------------------------------------------------ motorcycles (A2)
    static final float[] JACKET = {0.13f, 0.13f, 0.15f};
    static final float[] JEANS = {0.16f, 0.2f, 0.3f};
    static final float[] PAD = {0.45f, 0.47f, 0.5f};
    static final float[] HELMET = {0.95f, 0.95f, 0.96f};
    static final float[] GOLD = {0.85f, 0.62f, 0.16f};
    static final float[] ALU = {0.62f, 0.64f, 0.67f};
    static final float[] ENGINE = {0.24f, 0.25f, 0.27f};

    /** Square beam of thickness t between two points (used for forks, frame and limbs). */
    public static void beam(MeshBuilder m, float x0, float y0, float z0, float x1, float y1, float z1, float t) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1e-4f) return;
        dx /= l; dy /= l; dz /= l;
        float ax, ay, az;
        if (Math.abs(dx) < 0.9f) { ax = 0; ay = -dz; az = dy; } else { ax = -dy; ay = dx; az = 0; }
        float al = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        ax /= al; ay /= al; az /= al;
        float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
        float h = t / 2;
        float[][] c = new float[4][];
        float[][] o = {{h, h}, {-h, h}, {-h, -h}, {h, -h}};
        for (int i = 0; i < 4; i++) c[i] = new float[]{ax * o[i][0] + bx * o[i][1], ay * o[i][0] + by * o[i][1], az * o[i][0] + bz * o[i][1]};
        for (int i = 0; i < 4; i++) {
            float[] p = c[i], q = c[(i + 1) % 4];
            m.quad(x0 + p[0], y0 + p[1], z0 + p[2], x0 + q[0], y0 + q[1], z0 + q[2],
                    x1 + q[0], y1 + q[1], z1 + q[2], x1 + p[0], y1 + p[1], z1 + p[2], 0, 0, 1, 1);
        }
    }

    /** Handlebar height offset and half width per bike. */
    static float barDy(int type) {
        switch (type) {
            case CarSpec.MOTO_SPORT: return -0.08f;
            case CarSpec.MOTO_ADV: return 0.07f;
            case CarSpec.MOTO_CLASSIC: case CarSpec.MOTO_SCOOTER: return 0.03f;
            default: return 0;
        }
    }

    static float barHalf(int type) {
        switch (type) {
            case CarSpec.MOTO_SPORT: return 0.31f;
            case CarSpec.MOTO_ADV: return 0.4f;
            case CarSpec.MOTO_CLASSIC: return 0.36f;
            default: return 0.34f;
        }
    }

    /** Rider pose: hipY, hipZ, kneeX, kneeY, kneeZ, footX, footY, footZ, shoulderY, shoulderZ. */
    static float[] pose(int type) {
        switch (type) {
            case CarSpec.MOTO_SPORT: return new float[]{0.9f, -0.3f, 0.2f, 0.84f, 0.08f, 0.18f, 0.42f, -0.12f, 1.3f, 0.1f};
            case CarSpec.MOTO_ADV: return new float[]{0.98f, -0.3f, 0.23f, 0.86f, 0.14f, 0.2f, 0.38f, -0.02f, 1.52f, -0.08f};
            case CarSpec.MOTO_CLASSIC: return new float[]{0.82f, -0.32f, 0.22f, 0.74f, 0.1f, 0.22f, 0.33f, 0.04f, 1.4f, -0.14f};
            case CarSpec.MOTO_SCOOTER: return new float[]{0.86f, -0.38f, 0.19f, 0.72f, 0.2f, 0.16f, 0.4f, 0.28f, 1.45f, -0.22f};
            default: return new float[]{0.92f, -0.28f, 0.21f, 0.8f, 0.12f, 0.195f, 0.34f, -0.02f, 1.43f, -0.06f};
        }
    }

    /** Helmet-camera position in the bike frame: {height, z}. */
    public static float[] eye(int type) {
        float[] p = pose(type);
        return new float[]{p[8] + 0.15f, p[9] - 0.08f};
    }

    /** A bike of the given model (tank and bodywork in the paint colour), optionally with bars and rider. */
    public static void moto(MeshBuilder m, int type, boolean rider, boolean bars) {
        switch (type) {
            case CarSpec.MOTO_SPORT: sport(m); break;
            case CarSpec.MOTO_ADV: adventure(m); break;
            case CarSpec.MOTO_CLASSIC: classic(m); break;
            case CarSpec.MOTO_SCOOTER: scooter(m); break;
            default: naked(m); break;
        }
        if (bars) handlebar(m, type);
        if (rider) rider(m, type, false);
    }

    /** Tyre with a cast (5 double spokes) or wire-spoked rim, hub and brake discs. */
    private static void bikeWheel(MeshBuilder m, float z, float R, float w, boolean spoked, float[] rim, int discs) {
        m.color(TYRE);
        m.wheel(0, R, z, R, w, 24);
        m.color(0.14f, 0.14f, 0.15f);
        m.wheel(0, R, z, R * 0.93f, w + 0.006f, 24);                 // sidewall
        m.color(rim);
        m.wheel(0, R, z, R * 0.76f, w + 0.014f, 22);                 // rim lip
        if (spoked) {
            m.color(0.05f, 0.05f, 0.06f);
            m.wheel(0, R, z, R * 0.7f, w + 0.02f, 20);
            m.color(0.8f, 0.82f, 0.85f);
            for (int k = 0; k < 20; k++) {
                double a = 2 * Math.PI * k / 20;
                float sx = k % 2 == 0 ? 1 : -1;
                double a2 = a + (k % 4 < 2 ? 0.45 : -0.45);
                beam(m, sx * (w / 2 + 0.05f), R + (float) Math.cos(a) * R * 0.13f, z + (float) Math.sin(a) * R * 0.13f,
                        sx * (w / 2 + 0.012f), R + (float) Math.cos(a2) * R * 0.71f, z + (float) Math.sin(a2) * R * 0.71f, 0.007f);
            }
            m.color(CHROME);
            m.wheel(0, R, z, R * 0.14f, w + 0.11f, 12);
        } else {
            m.color(0.05f, 0.05f, 0.06f);
            m.wheel(0, R, z, R * 0.7f, w + 0.024f, 20);
            m.color(rim);
            for (int sx = -1; sx <= 1; sx += 2)
                for (int k = 0; k < 5; k++)
                    for (int d = -1; d <= 1; d += 2) {
                        double a = 2 * Math.PI * k / 5, a2 = a + d * 0.16;
                        beam(m, sx * (w / 2 + 0.018f), R + (float) Math.cos(a) * R * 0.16f, z + (float) Math.sin(a) * R * 0.16f,
                                sx * (w / 2 + 0.016f), R + (float) Math.cos(a2) * R * 0.71f, z + (float) Math.sin(a2) * R * 0.71f, 0.018f);
                    }
            m.color(ALU);
            m.wheel(0, R, z, R * 0.17f, w + 0.05f, 12);
        }
        for (int d = 0; d < discs; d++) {
            float sx = d == 0 ? -1 : 1;
            m.color(0.46f, 0.47f, 0.49f);
            m.wheel(sx * (w / 2 + 0.04f), R, z, R * 0.5f, 0.008f, 22);
            m.color(0.16f, 0.16f, 0.18f);
            m.wheel(sx * (w / 2 + 0.042f), R, z, R * 0.36f, 0.008f, 12);
            m.color(0.78f, 0.12f, 0.08f);
            m.box(sx * (w / 2 + 0.055f), R + R * 0.3f, z - R * 0.42f, 0.04f, 0.1f, 0.13f, true);   // caliper
        }
    }

    /** Curved mudguard over a wheel: arc of radius r around (cy, z) from angle a0 to a1 (0 = forward). */
    private static void fender(MeshBuilder m, float z, float cy, float r, float a0, float a1, float hw) {
        int n = 9;
        for (int i = 0; i < n; i++) {
            double b0 = a0 + (a1 - a0) * i / n, b1 = a0 + (a1 - a0) * (i + 1) / n;
            float y0 = cy + (float) Math.sin(b0) * r, z0 = z + (float) Math.cos(b0) * r;
            float y1 = cy + (float) Math.sin(b1) * r, z1 = z + (float) Math.cos(b1) * r;
            m.quad(-hw, y0, z0, hw, y0, z0, hw, y1, z1, -hw, y1, z1, 0, 0, 1, 1);
            // side lips
            float y0i = cy + (float) Math.sin(b0) * (r - 0.03f), z0i = z + (float) Math.cos(b0) * (r - 0.03f);
            float y1i = cy + (float) Math.sin(b1) * (r - 0.03f), z1i = z + (float) Math.cos(b1) * (r - 0.03f);
            m.quad(hw, y0, z0, hw, y1, z1, hw, y1i, z1i, hw, y0i, z0i, 0, 0, 1, 1);
            m.quad(-hw, y0, z0, -hw, y1, z1, -hw, y1i, z1i, -hw, y0i, z0i, 0, 0, 1, 1);
        }
    }

    /** Front fork from the axle to the steering head: lower sliders and upper tubes, triple clamp. */
    private static void fork(MeshBuilder m, float zf, float R, float hy, float hz, float[] lower, float[] upper, float gap, float t) {
        float split = 0.45f;
        for (int s = -1; s <= 1; s += 2) {
            float x = s * gap;
            float my = R + (hy - R) * split, mz = zf + (hz - zf) * split;
            m.color(lower);
            beam(m, x, R - 0.02f, zf + 0.01f, x, my, mz, t * 1.25f);
            m.color(upper);
            beam(m, x, my, mz, x, hy, hz, t);
        }
        m.color(0.18f, 0.18f, 0.2f);
        m.box(0, hy - 0.05f, hz, gap * 2 + 0.08f, 0.05f, 0.09f, true);
        m.box(0, hy - 0.2f, hz + (zf - hz) * 0.15f, gap * 2 + 0.07f, 0.04f, 0.08f, true);
    }

    /** Rear number plate with the blue TR strip and its hanger. */
    private static void bikePlate(MeshBuilder m, float y, float z) {
        m.color(0.12f, 0.12f, 0.13f);
        beam(m, 0, y + 0.12f, z + 0.12f, 0, y + 0.06f, z + 0.02f, 0.05f);
        m.color(0.97f, 0.97f, 0.97f);
        m.box(0, y, z, 0.22f, 0.13f, 0.012f, false);
        m.color(0.1f, 0.25f, 0.7f);
        m.box(0.09f, y, z - 0.004f, 0.035f, 0.13f, 0.012f, false);
        m.color(1f, 0.6f, 0.05f);
        m.box(0.14f, y + 0.12f, z + 0.02f, 0.06f, 0.035f, 0.035f, false);
        m.box(-0.14f, y + 0.12f, z + 0.02f, 0.06f, 0.035f, 0.035f, false);
    }

    private static void chain(MeshBuilder m, float zs, float zr, float R) {
        m.color(0.2f, 0.2f, 0.21f);
        beam(m, 0.1f, 0.36f, zs, 0.1f, R + 0.09f, zr, 0.018f);
        beam(m, 0.1f, 0.28f, zs, 0.1f, R - 0.09f, zr, 0.018f);
        m.color(0.55f, 0.56f, 0.58f);
        m.wheel(0.1f, R, zr, 0.1f, 0.012f, 14);
    }

    private static void pegs(MeshBuilder m, float y, float z) {
        m.color(0.15f, 0.15f, 0.16f);
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.12f, y, z, s * 0.24f, y, z - 0.02f, 0.03f);
    }

    /** 250 cc naked: trellis frame, gold upside-down forks, short tail, round LED headlight. */
    private static void naked(MeshBuilder m) {
        float R = 0.31f, zf = 0.68f, zr = -0.66f;
        bikeWheel(m, zf, R, 0.12f, false, DARK, 2);
        bikeWheel(m, zr, R, 0.16f, false, DARK, 1);
        fork(m, zf, R, 0.98f, 0.5f, GOLD, GOLD, 0.095f, 0.045f);
        m.tint();
        fender(m, zf, R, R + 0.05f, 0.35f, 1.9f, 0.075f);
        m.color(DARK);
        fender(m, zr, R, R + 0.04f, 1.2f, 2.2f, 0.09f);
        // trellis frame and swingarm
        m.color(0.72f, 0.12f, 0.1f);
        for (int s = -1; s <= 1; s += 2) {
            beam(m, s * 0.04f, 0.95f, 0.48f, s * 0.12f, 0.78f, -0.15f, 0.035f);
            beam(m, s * 0.04f, 0.9f, 0.45f, s * 0.12f, 0.42f, -0.12f, 0.035f);
            beam(m, s * 0.12f, 0.78f, -0.15f, s * 0.12f, 0.42f, -0.12f, 0.035f);
            beam(m, s * 0.08f, 0.62f, 0.2f, s * 0.12f, 0.78f, -0.15f, 0.03f);
            beam(m, s * 0.12f, 0.8f, -0.18f, s * 0.07f, 0.84f, -0.7f, 0.03f);
        }
        m.color(ALU);
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.1f, 0.42f, -0.14f, s * 0.1f, R, zr, 0.05f);
        m.color(0.85f, 0.65f, 0.1f);
        beam(m, 0, 0.45f, -0.2f, 0, 0.78f, -0.32f, 0.035f);                       // mono shock
        // engine: crankcase, cylinder with fins, radiator
        m.color(ENGINE);
        m.box(0, 0.2f, 0.08f, 0.3f, 0.3f, 0.44f, true);
        m.color(0.32f, 0.33f, 0.35f);
        beam(m, 0, 0.45f, 0.12f, 0, 0.68f, 0.24f, 0.2f);
        m.color(0.5f, 0.51f, 0.53f);
        for (int i = 0; i < 4; i++) m.box(0, 0.5f + i * 0.04f, 0.16f + i * 0.02f, 0.24f, 0.012f, 0.2f, false);
        m.color(0.12f, 0.12f, 0.13f);
        m.box(0, 0.42f, 0.38f, 0.34f, 0.34f, 0.05f, false);
        m.color(0.3f, 0.3f, 0.32f);
        m.box(0, 0.46f, 0.405f, 0.3f, 0.26f, 0.01f, false);
        // underbelly exhaust
        m.color(ALU);
        beam(m, -0.05f, 0.4f, 0.32f, -0.08f, 0.16f, 0.1f, 0.05f);
        m.color(0.2f, 0.2f, 0.22f);
        beam(m, -0.08f, 0.16f, 0.1f, -0.16f, 0.22f, -0.3f, 0.13f);
        m.color(ALU);
        m.box(-0.18f, 0.2f, -0.36f, 0.08f, 0.07f, 0.04f, false);
        chain(m, 0.05f, zr, R);
        pegs(m, 0.36f, -0.05f);
        // tank, shrouds, seat, tail
        blob(m, new float[]{-0.12f, 0.0f, 0.22f, 0.42f}, new float[][]{{0.78f, 0.93f, 0.12f}, {0.74f, 1.02f, 0.18f}, {0.74f, 1.04f, 0.19f}, {0.82f, 0.98f, 0.11f}}, TINT);
        m.tint();
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.19f, 0.7f, 0.32f, s * 0.2f, 0.88f, 0.18f, 0.06f);
        blob(m, new float[]{-0.62f, -0.4f, -0.12f}, new float[][]{{0.86f, 0.93f, 0.08f}, {0.8f, 0.89f, 0.13f}, {0.78f, 0.88f, 0.13f}}, DARK);
        blob(m, new float[]{-0.96f, -0.8f, -0.55f}, new float[][]{{0.86f, 0.93f, 0.03f}, {0.8f, 0.95f, 0.08f}, {0.74f, 0.9f, 0.12f}}, TINT);
        m.color(0.9f, 0.08f, 0.08f);
        m.box(0, 0.88f, -0.95f, 0.1f, 0.04f, 0.03f, false);
        bikePlate(m, 0.6f, -0.92f);
        // round LED headlight, instruments live on the bars
        m.color(0.08f, 0.08f, 0.09f);
        m.sphere(0, 0.9f, 0.6f, 0.1f, 0.095f, 0.07f, 12, 8);
        m.color(0.98f, 0.97f, 0.92f);
        m.sphere(0, 0.9f, 0.635f, 0.085f, 0.08f, 0.045f, 12, 6);
        m.color(1f, 0.6f, 0.05f);
        m.box(0.15f, 0.86f, 0.55f, 0.06f, 0.03f, 0.03f, false);
        m.box(-0.15f, 0.86f, 0.55f, 0.06f, 0.03f, 0.03f, false);
    }

    /** 300 cc sports bike: half fairing with twin lights and smoked screen, belly pan, high tail. */
    private static void sport(MeshBuilder m) {
        float R = 0.3f, zf = 0.7f, zr = -0.66f;
        bikeWheel(m, zf, R, 0.12f, false, DARK, 2);
        bikeWheel(m, zr, R, 0.17f, false, DARK, 1);
        fork(m, zf, R, 0.94f, 0.5f, GOLD, GOLD, 0.095f, 0.045f);
        m.tint();
        fender(m, zf, R, R + 0.04f, 0.4f, 1.8f, 0.075f);
        m.color(ALU);
        for (int s = -1; s <= 1; s += 2) {
            beam(m, s * 0.13f, 0.86f, 0.44f, s * 0.15f, 0.55f, -0.12f, 0.07f);         // twin-spar frame
            beam(m, s * 0.1f, 0.45f, -0.14f, s * 0.1f, R, zr, 0.06f);
        }
        m.color(ENGINE);
        m.box(0, 0.2f, 0.06f, 0.3f, 0.32f, 0.44f, true);
        chain(m, 0.03f, zr, R);
        pegs(m, 0.42f, -0.12f);
        // fairing (paint), inner panels (black), belly pan
        blob(m, new float[]{0.1f, 0.3f, 0.52f, 0.66f, 0.79f}, new float[][]{{0.33f, 0.72f, 0.23f}, {0.3f, 0.88f, 0.26f}, {0.42f, 1.0f, 0.24f}, {0.6f, 1.02f, 0.17f}, {0.82f, 0.95f, 0.07f}}, TINT);
        blob(m, new float[]{-0.15f, 0.05f, 0.3f}, new float[][]{{0.14f, 0.3f, 0.12f}, {0.12f, 0.34f, 0.16f}, {0.18f, 0.36f, 0.14f}}, TINT);
        m.color(0.25f, 0.3f, 0.36f);
        m.quad(-0.13f, 1.0f, 0.62f, 0.13f, 1.0f, 0.62f, 0.09f, 1.17f, 0.46f, -0.09f, 1.17f, 0.46f, 0, 0, 1, 1);   // smoked screen
        m.color(0.98f, 0.97f, 0.92f);
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.05f, 0.86f, 0.79f, s * 0.15f, 0.84f, 0.7f, 0.05f);
        m.color(0.08f, 0.08f, 0.09f);
        m.box(0, 0.85f, 0.79f, 0.06f, 0.05f, 0.03f, false);                         // ram-air intake
        // tank, split seats, high tail
        blob(m, new float[]{-0.14f, 0.02f, 0.22f, 0.4f}, new float[][]{{0.76f, 0.9f, 0.13f}, {0.74f, 1.0f, 0.18f}, {0.74f, 1.0f, 0.18f}, {0.8f, 0.96f, 0.12f}}, TINT);
        blob(m, new float[]{-0.48f, -0.32f, -0.13f}, new float[][]{{0.86f, 0.92f, 0.08f}, {0.82f, 0.88f, 0.12f}, {0.8f, 0.87f, 0.12f}}, DARK);
        blob(m, new float[]{-0.98f, -0.82f, -0.62f, -0.45f}, new float[][]{{0.95f, 1.0f, 0.03f}, {0.88f, 1.02f, 0.07f}, {0.82f, 0.98f, 0.11f}, {0.76f, 0.92f, 0.13f}}, TINT);
        m.color(0.9f, 0.08f, 0.08f);
        m.box(0, 0.94f, -0.97f, 0.09f, 0.04f, 0.03f, false);
        // underbody exhaust: short angular can on the right
        m.color(ALU);
        beam(m, -0.05f, 0.4f, 0.34f, -0.08f, 0.16f, 0.1f, 0.05f);
        m.color(0.15f, 0.15f, 0.16f);
        beam(m, -0.08f, 0.16f, 0.1f, -0.17f, 0.3f, -0.42f, 0.12f);
        m.color(ALU);
        m.box(-0.19f, 0.31f, -0.48f, 0.08f, 0.08f, 0.03f, false);
        bikePlate(m, 0.66f, -0.94f);
    }

    /** 400 cc adventure bike: 21" spoked front, beak, tall screen, crash bars, panniers and top case. */
    private static void adventure(MeshBuilder m) {
        float Rf = 0.36f, Rr = 0.33f, zf = 0.78f, zr = -0.7f;
        bikeWheel(m, zf, Rf, 0.1f, true, CHROME, 2);
        bikeWheel(m, zr, Rr, 0.15f, true, CHROME, 1);
        fork(m, zf, Rf, 1.08f, 0.52f, new float[]{0.15f, 0.15f, 0.16f}, GOLD, 0.1f, 0.05f);
        m.tint();
        fender(m, zf, Rf, Rf + 0.04f, 0.5f, 1.6f, 0.07f);                       // low front guard
        m.color(DARK);
        for (int s = -1; s <= 1; s += 2) {
            beam(m, s * 0.05f, 1.05f, 0.5f, s * 0.13f, 0.62f, -0.18f, 0.045f);
            beam(m, s * 0.1f, 0.5f, -0.15f, s * 0.1f, Rr, zr, 0.055f);
            beam(m, s * 0.12f, 0.84f, -0.2f, s * 0.08f, 0.92f, -0.78f, 0.03f);
        }
        m.color(ENGINE);
        m.box(0, 0.26f, 0.08f, 0.3f, 0.34f, 0.44f, true);
        m.color(ALU);
        m.box(0, 0.18f, 0.12f, 0.34f, 0.08f, 0.5f, true);                          // skid plate
        m.color(0.15f, 0.15f, 0.16f);
        for (int s = -1; s <= 1; s += 2) {                                         // crash bars
            beam(m, s * 0.12f, 0.95f, 0.42f, s * 0.3f, 0.7f, 0.3f, 0.03f);
            beam(m, s * 0.3f, 0.7f, 0.3f, s * 0.26f, 0.35f, 0.2f, 0.03f);
        }
        chain(m, 0.05f, zr, Rr);
        pegs(m, 0.38f, -0.02f);
        // beak + tall body, big tank, flat seat
        blob(m, new float[]{0.42f, 0.6f, 0.8f, 0.92f}, new float[][]{{0.86f, 1.12f, 0.17f}, {0.8f, 1.1f, 0.16f}, {0.72f, 0.98f, 0.1f}, {0.72f, 0.82f, 0.05f}}, TINT);
        blob(m, new float[]{-0.18f, 0.0f, 0.24f, 0.46f}, new float[][]{{0.82f, 1.0f, 0.15f}, {0.76f, 1.1f, 0.22f}, {0.74f, 1.12f, 0.24f}, {0.82f, 1.08f, 0.17f}}, TINT);
        blob(m, new float[]{-0.75f, -0.45f, -0.15f}, new float[][]{{0.93f, 1.0f, 0.12f}, {0.9f, 0.98f, 0.15f}, {0.9f, 1.0f, 0.15f}}, DARK);
        m.color(0.55f, 0.65f, 0.75f);
        m.quad(-0.15f, 1.12f, 0.62f, 0.15f, 1.12f, 0.62f, 0.12f, 1.42f, 0.5f, -0.12f, 1.42f, 0.5f, 0, 0, 1, 1);   // tall screen
        m.color(0.98f, 0.97f, 0.92f);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.06f, 0.98f, 0.73f, 0.08f, 0.07f, 0.04f, false);
        // luggage: aluminium panniers and top case
        m.color(0.32f, 0.33f, 0.35f);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.3f, 0.5f, -0.62f, 0.14f, 0.38f, 0.48f, true);
        m.color(0.12f, 0.12f, 0.13f);
        m.box(0, 1.02f, -0.88f, 0.36f, 0.28f, 0.34f, true);
        m.color(0.9f, 0.08f, 0.08f);
        m.box(0, 0.92f, -0.86f, 0.1f, 0.04f, 0.03f, false);
        // high exhaust
        m.color(ALU);
        beam(m, -0.06f, 0.4f, 0.3f, -0.15f, 0.3f, -0.05f, 0.05f);
        beam(m, -0.15f, 0.3f, -0.05f, -0.2f, 0.62f, -0.48f, 0.1f);
        bikePlate(m, 0.66f, -0.84f);
    }

    /** 350 cc classic: chrome mudguards and round lamp, teardrop tank, wire wheels, twin shocks, peashooter pipe. */
    private static void classic(MeshBuilder m) {
        float R = 0.32f, zf = 0.72f, zr = -0.68f;
        bikeWheel(m, zf, R, 0.1f, true, CHROME, 1);
        bikeWheel(m, zr, R, 0.13f, true, CHROME, 0);
        fork(m, zf, R, 0.96f, 0.5f, CHROME, new float[]{0.1f, 0.1f, 0.11f}, 0.09f, 0.045f);
        m.color(CHROME);
        fender(m, zf, R, R + 0.04f, 0.2f, 2.1f, 0.07f);
        fender(m, zr, R, R + 0.04f, 0.6f, 2.6f, 0.085f);
        m.color(0.08f, 0.08f, 0.09f);
        for (int s = -1; s <= 1; s += 2) {
            beam(m, s * 0.04f, 0.92f, 0.47f, s * 0.08f, 0.72f, -0.25f, 0.04f);
            beam(m, s * 0.04f, 0.88f, 0.44f, s * 0.08f, 0.3f, 0.2f, 0.04f);
            beam(m, s * 0.08f, 0.3f, 0.2f, s * 0.08f, 0.3f, -0.2f, 0.04f);
            beam(m, s * 0.1f, 0.34f, -0.2f, s * 0.1f, R, zr, 0.04f);
            m.color(CHROME);
            beam(m, s * 0.12f, R + 0.04f, zr + 0.06f, s * 0.12f, 0.74f, -0.42f, 0.045f);   // twin shocks
            m.color(0.08f, 0.08f, 0.09f);
        }
        // engine: single with deep fins
        m.color(0.55f, 0.56f, 0.58f);
        m.box(0, 0.2f, 0.02f, 0.28f, 0.3f, 0.42f, true);
        for (int i = 0; i < 7; i++) m.box(0, 0.5f + i * 0.035f, 0.1f, 0.26f - i * 0.006f, 0.014f, 0.22f, false);
        m.color(0.3f, 0.31f, 0.33f);
        m.box(0, 0.5f, 0.1f, 0.14f, 0.26f, 0.15f, false);
        // peashooter exhaust
        m.color(CHROME);
        beam(m, -0.06f, 0.55f, 0.22f, -0.12f, 0.3f, 0.3f, 0.05f);
        beam(m, -0.12f, 0.3f, 0.3f, -0.16f, 0.26f, -0.2f, 0.05f);
        beam(m, -0.16f, 0.26f, -0.2f, -0.17f, 0.32f, -0.85f, 0.075f);
        chain(m, 0.0f, zr, R);
        pegs(m, 0.33f, 0.04f);
        // teardrop tank with chrome badge, flat brown seat, round tail lamp
        blob(m, new float[]{-0.18f, -0.02f, 0.2f, 0.42f}, new float[][]{{0.78f, 0.88f, 0.1f}, {0.74f, 0.98f, 0.17f}, {0.74f, 1.0f, 0.18f}, {0.84f, 0.96f, 0.09f}}, TINT);
        m.color(CHROME);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.175f, 0.86f, 0.12f, 0.01f, 0.06f, 0.1f, false);
        blob(m, new float[]{-0.78f, -0.55f, -0.2f}, new float[][]{{0.76f, 0.84f, 0.12f}, {0.76f, 0.86f, 0.15f}, {0.76f, 0.85f, 0.13f}}, new float[]{0.32f, 0.2f, 0.13f});
        m.color(0.9f, 0.1f, 0.08f);
        m.sphere(0, 0.66f, -0.97f, 0.05f, 0.04f, 0.03f, 10, 6);
        bikePlate(m, 0.5f, -0.95f);
        // chrome round headlight with speedo pod
        m.color(CHROME);
        m.sphere(0, 0.88f, 0.6f, 0.11f, 0.11f, 0.09f, 14, 8);
        m.color(0.98f, 0.97f, 0.9f);
        m.sphere(0, 0.88f, 0.665f, 0.095f, 0.095f, 0.04f, 14, 6);
        m.color(CHROME);
        for (int s = -1; s <= 1; s += 2) m.sphere(s * 0.17f, 0.88f, 0.58f, 0.035f, 0.035f, 0.035f, 8, 5);
    }

    /** 250 cc maxi scooter: small wheels, front shield, floorboard, CVT engine-swingarm, two-step seat. */
    private static void scooter(MeshBuilder m) {
        float Rf = 0.27f, Rr = 0.26f, zf = 0.74f, zr = -0.62f;
        bikeWheel(m, zf, Rf, 0.11f, false, DARK, 1);
        bikeWheel(m, zr, Rr, 0.14f, false, DARK, 1);
        fork(m, zf, Rf, 0.86f, 0.55f, new float[]{0.12f, 0.12f, 0.13f}, new float[]{0.12f, 0.12f, 0.13f}, 0.09f, 0.05f);
        m.tint();
        fender(m, zf, Rf, Rf + 0.04f, 0.4f, 2.0f, 0.075f);
        // front body / leg shield, floorboard, side skirts
        blob(m, new float[]{0.38f, 0.48f, 0.6f, 0.66f}, new float[][]{{0.36f, 1.0f, 0.18f}, {0.34f, 1.06f, 0.23f}, {0.42f, 1.04f, 0.21f}, {0.6f, 0.96f, 0.12f}}, TINT);
        m.color(0.1f, 0.1f, 0.11f);
        m.box(0, 0.38f, 0.35f, 0.38f, 0.6f, 0.04f, false);
        m.box(0, 0.32f, 0.1f, 0.36f, 0.05f, 0.52f, false);                       // floorboard
        blob(m, new float[]{-0.18f, 0.1f, 0.38f}, new float[][]{{0.18f, 0.32f, 0.17f}, {0.16f, 0.32f, 0.18f}, {0.18f, 0.36f, 0.18f}}, TINT);
        // rear body over the engine
        blob(m, new float[]{-0.98f, -0.85f, -0.5f, -0.16f}, new float[][]{{0.66f, 0.82f, 0.06f}, {0.45f, 0.86f, 0.15f}, {0.36f, 0.84f, 0.2f}, {0.3f, 0.62f, 0.17f}}, TINT);
        blob(m, new float[]{-0.78f, -0.52f, -0.24f, -0.06f}, new float[][]{{0.86f, 0.95f, 0.1f}, {0.84f, 0.92f, 0.15f}, {0.8f, 0.86f, 0.16f}, {0.8f, 0.92f, 0.15f}}, DARK);
        // CVT engine and swingarm on the left, exhaust on the right
        m.color(ENGINE);
        m.box(0.1f, 0.2f, -0.35f, 0.12f, 0.2f, 0.6f, true);
        m.color(0.35f, 0.36f, 0.38f);
        m.box(0.165f, 0.24f, -0.4f, 0.01f, 0.14f, 0.44f, false);
        m.color(0.18f, 0.18f, 0.2f);
        beam(m, -0.1f, 0.25f, -0.15f, -0.18f, 0.36f, -0.8f, 0.1f);
        m.color(ALU);
        m.box(-0.19f, 0.37f, -0.84f, 0.06f, 0.06f, 0.03f, false);
        m.color(0.85f, 0.65f, 0.1f);
        beam(m, -0.1f, 0.3f, -0.62f, -0.12f, 0.6f, -0.5f, 0.05f);                    // rear shock
        // twin headlights, screen, tail light, grab rail
        m.color(0.98f, 0.97f, 0.92f);
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.05f, 0.86f, 0.65f, s * 0.17f, 0.9f, 0.6f, 0.05f);
        m.color(0.5f, 0.6f, 0.7f);
        m.quad(-0.17f, 1.04f, 0.55f, 0.17f, 1.04f, 0.55f, 0.13f, 1.32f, 0.42f, -0.13f, 1.32f, 0.42f, 0, 0, 1, 1);
        m.color(0.9f, 0.08f, 0.08f);
        m.box(0, 0.76f, -0.99f, 0.16f, 0.05f, 0.03f, false);
        m.color(ALU);
        for (int s = -1; s <= 1; s += 2) beam(m, s * 0.15f, 0.9f, -0.5f, s * 0.12f, 0.92f, -0.9f, 0.03f);
        bikePlate(m, 0.55f, -0.98f);
    }

    /** Rider in full gear: helmet with camera, jacket with reflective stripe, gloves, pads, boots. */
    public static void rider(MeshBuilder m, int type, boolean legsOnly) {
        float[] p = pose(type);
        float hipY = p[0], hipZ = p[1], kx = p[2], ky = p[3], kz = p[4], fx = p[5], fy = p[6], fz = p[7], shY = p[8], shZ = p[9];
        float dy = barDy(type), gx = barHalf(type) - 0.04f;
        for (int s = -1; s <= 1; s += 2) {
            m.color(JEANS);
            beam(m, s * 0.13f, hipY, hipZ, s * kx, ky, kz, 0.15f);               // thigh
            if (!legsOnly) beam(m, s * kx, ky, kz, s * fx, fy + 0.06f, fz + 0.02f, 0.12f);   // shin
            m.color(PAD);
            m.box(s * (kx + 0.03f), ky - 0.08f, kz + 0.01f, 0.1f, 0.14f, 0.07f, false);   // knee pad
            if (legsOnly) continue;
            m.color(0.06f, 0.06f, 0.07f);
            m.box(s * fx, fy - 0.08f, fz + 0.02f, 0.1f, 0.13f, 0.25f, true);              // boot
            float gy = 1.08f + dy, gz = 0.42f;
            float ex = s * (0.17f + (gx - 0.17f) * 0.6f), ey = (shY + gy) / 2 - 0.08f, ez = (shZ + gz) / 2 - 0.02f;
            m.color(JACKET);
            beam(m, s * 0.17f, shY, shZ, ex, ey, ez, 0.1f);                        // upper arm
            beam(m, ex, ey, ez, s * gx, gy, gz, 0.085f);                           // forearm
            m.color(PAD);
            m.box(ex, ey - 0.04f, ez, 0.09f, 0.08f, 0.08f, false);                 // elbow pad
            m.color(0.05f, 0.05f, 0.05f);
            m.sphere(s * gx, gy, gz, 0.05f, 0.045f, 0.06f, 8, 5);                  // glove
        }
        if (legsOnly) return;
        m.color(JACKET);
        beam(m, 0, hipY, hipZ - 0.02f, 0, shY - 0.03f, shZ, 0.33f);              // torso
        float t = 0.45f;
        m.color(1f, 0.55f, 0.05f);
        beam(m, 0, hipY + (shY - hipY) * t, hipZ + (shZ - hipZ) * t, 0, hipY + (shY - hipY) * (t + 0.12f), hipZ + (shZ - hipZ) * (t + 0.12f), 0.338f);
        float hy = shY + 0.17f, hz = shZ + 0.04f;
        m.color(HELMET);
        m.sphere(0, hy, hz, 0.15f, 0.16f, 0.17f, 14, 8);
        m.color(0.05f, 0.07f, 0.1f);
        m.sphere(0, hy, hz + 0.08f, 0.125f, 0.07f, 0.11f, 12, 6);                 // visor
        m.color(0.9f, 0.15f, 0.12f);
        m.box(0, hy + 0.13f, hz, 0.04f, 0.04f, 0.3f, false);                       // helmet stripe
        m.color(0.05f, 0.05f, 0.05f);
        m.box(0, hy + 0.1f, hz - 0.15f, 0.07f, 0.05f, 0.05f, false);              // helmet camera
    }

    /** Handlebar with grips, levers, switch blocks, mirrors and the instrument cluster (origin at the clamp). */
    public static void handlebar(MeshBuilder m) { handlebar(m, CarSpec.MOTO); }

    public static void handlebar(MeshBuilder m, int type) {
        float dy = barDy(type), hx = barHalf(type);
        float y = 1.0f + dy, ye = 1.05f + dy;
        m.color(0.1f, 0.1f, 0.11f);
        if (type == CarSpec.MOTO_SPORT) {
            for (int s = -1; s <= 1; s += 2) beam(m, s * 0.1f, y + 0.02f, 0.47f, s * hx, ye - 0.04f, 0.42f, 0.028f);   // clip-ons
        } else {
            beam(m, -hx, ye, 0.42f, -0.12f, y, 0.47f, 0.028f);
            beam(m, -0.12f, y, 0.47f, 0.12f, y, 0.47f, 0.03f);
            beam(m, 0.12f, y, 0.47f, hx, ye, 0.42f, 0.028f);
        }
        float ge = type == CarSpec.MOTO_SPORT ? ye - 0.04f : ye;
        m.color(0.04f, 0.04f, 0.04f);
        beam(m, -hx - 0.02f, ge + 0.005f, 0.418f, -hx + 0.09f, ge - 0.015f, 0.435f, 0.045f);
        beam(m, hx - 0.09f, ge - 0.015f, 0.435f, hx + 0.02f, ge + 0.005f, 0.418f, 0.045f);
        if (type == CarSpec.MOTO_ADV) {
            m.color(0.15f, 0.15f, 0.16f);
            for (int s = -1; s <= 1; s += 2) m.box(s * (hx + 0.02f), ge - 0.03f, 0.47f, 0.06f, 0.1f, 0.14f, false);   // hand guards
        }
        m.color(0.6f, 0.62f, 0.66f);
        beam(m, hx - 0.12f, ge, 0.47f, hx - 0.01f, ge - 0.02f, 0.53f, 0.018f);    // clutch / rear-brake lever (left)
        beam(m, -hx + 0.12f, ge, 0.47f, -hx + 0.01f, ge - 0.02f, 0.53f, 0.018f);  // front brake lever (right)
        m.color(0.15f, 0.15f, 0.17f);
        m.box(hx - 0.12f, ge - 0.03f, 0.44f, 0.06f, 0.06f, 0.06f, false);       // left switch block (indicator, horn)
        m.box(-hx + 0.12f, ge - 0.03f, 0.44f, 0.06f, 0.06f, 0.06f, false);      // right switch block (starter, kill)
        m.color(0.9f, 0.1f, 0.1f);
        m.box(-hx + 0.12f, ge + 0.03f, 0.44f, 0.025f, 0.012f, 0.025f, false);   // engine kill switch
        // mirrors
        float my = type == CarSpec.MOTO_SPORT ? 1.12f : 1.27f + dy;
        m.color(0.1f, 0.1f, 0.11f);
        for (int s = -1; s <= 1; s += 2) {
            if (type == CarSpec.MOTO_SPORT) beam(m, s * 0.2f, 1.02f, 0.56f, s * 0.29f, my, 0.52f, 0.016f);
            else beam(m, s * (hx - 0.14f), ye, 0.45f, s * (hx - 0.05f), my, 0.43f, 0.016f);
            m.box(s * (hx - 0.04f), my - 0.02f, 0.43f, 0.15f, 0.08f, 0.02f, false);
        }
        m.color(0.55f, 0.65f, 0.75f);
        m.box(hx - 0.04f, my - 0.015f, 0.418f, 0.13f, 0.065f, 0.005f, false);
        m.box(-(hx - 0.04f), my - 0.015f, 0.418f, 0.13f, 0.065f, 0.005f, false);
        // instrument cluster (digital screen with a tacho bar)
        float cy = type == CarSpec.MOTO_SPORT ? 1.04f : 1.04f + dy;
        float w = type == CarSpec.MOTO_SCOOTER || type == CarSpec.MOTO_ADV ? 0.13f : 0.1f;
        m.color(0.05f, 0.05f, 0.06f);
        m.box(0, cy, 0.5f, w * 2, 0.12f, 0.06f, false);
        m.color(0.08f, 0.35f, 0.55f);
        m.quad(w - 0.015f, cy + 0.01f, 0.468f, -w + 0.015f, cy + 0.01f, 0.468f, -w + 0.015f, cy + 0.11f, 0.478f, w - 0.015f, cy + 0.11f, 0.478f, 0, 0, 1, 1);
        m.color(0.95f, 0.55f, 0.1f);
        m.quad(w - 0.03f, cy + 0.09f, 0.475f, -0.03f, cy + 0.09f, 0.475f, -0.03f, cy + 0.1f, 0.476f, w - 0.03f, cy + 0.1f, 0.476f, 0, 0, 1, 1);
    }
}
