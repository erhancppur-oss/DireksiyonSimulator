package com.maximasoft.direksiyon.render;

import com.maximasoft.direksiyon.engine.CarSpec;

/**
 * Driver's-eye interior for the cockpit camera (left-hand drive, as in Türkiye).
 * Local frame as the car models: +Z forward, +Y up, +X = left side (driver side).
 */
public final class Interior {
    public static final float WHEEL_X = 0.36f, WHEEL_Y = 0.95f, WHEEL_Z = 0.66f, WHEEL_TILT = -22f;
    static final float[] PLASTIC = {0.11f, 0.115f, 0.125f};
    static final float[] PLASTIC2 = {0.17f, 0.175f, 0.185f};
    static final float[] TRIMC = {0.45f, 0.47f, 0.5f};

    public static MeshBuilder build(CarSpec spec) {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        float hw = spec.width / 2, L = spec.len / 2;
        boolean tall = spec.height > 1.6f;
        float dashY = tall ? 1.05f : 0.98f;
        float roof = spec.height - 0.06f;
        // hood visible through the windshield (car paint)
        m.tint();
        m.quad(-hw + 0.08f, dashY - 0.08f, 1.25f, hw - 0.08f, dashY - 0.08f, 1.25f,
                hw - 0.12f, dashY - 0.2f, L - 0.05f, -hw + 0.12f, dashY - 0.2f, L - 0.05f, 0, 0, 1, 1);
        // hood edge highlight
        m.color(0.08f, 0.08f, 0.09f);
        m.quad(-hw + 0.08f, dashY - 0.07f, 1.25f, hw - 0.08f, dashY - 0.07f, 1.25f, hw - 0.08f, dashY - 0.03f, 1.2f, -hw + 0.08f, dashY - 0.03f, 1.2f, 0, 0, 1, 1);
        // dashboard: top shelf, front face and the instrument hood (front face ~0.75 m ahead of the eyes)
        float F = 0.8f;
        m.color(PLASTIC);
        m.quad(-hw + 0.04f, dashY, F, hw - 0.04f, dashY, F, hw - 0.06f, dashY - 0.03f, 1.25f, -hw + 0.06f, dashY - 0.03f, 1.25f, 0, 0, 1, 1);
        m.color(PLASTIC2);
        m.quad(-hw + 0.04f, dashY, F, hw - 0.04f, dashY, F, hw - 0.04f, dashY - 0.4f, F - 0.12f, -hw + 0.04f, dashY - 0.4f, F - 0.12f, 0, 0, 1, 1);
        m.color(0.24f, 0.25f, 0.27f);
        m.quad(-hw + 0.05f, dashY - 0.1f, F - 0.025f, hw - 0.05f, dashY - 0.1f, F - 0.025f, hw - 0.05f, dashY - 0.14f, F - 0.035f, -hw + 0.05f, dashY - 0.14f, F - 0.035f, 0, 0, 1, 1);
        m.color(0.05f, 0.05f, 0.06f);
        for (int i = -1; i <= 1; i += 2) {
            m.box(i * 0.1f, dashY - 0.22f, F - 0.07f, 0.13f, 0.06f, 0.02f, false);
            m.box(i * (hw - 0.17f), dashY - 0.18f, F - 0.06f, 0.12f, 0.06f, 0.02f, false);
        }
        // centre console + infotainment screen
        m.color(PLASTIC);
        m.box(0, 0.3f, 0.5f, 0.28f, dashY - 0.42f, 0.45f, false);
        m.color(0.04f, 0.06f, 0.09f);
        m.quad(-0.11f, dashY - 0.03f, F - 0.01f, 0.11f, dashY - 0.03f, F - 0.01f, 0.11f, dashY + 0.09f, F + 0.03f, -0.11f, dashY + 0.09f, F + 0.03f, 0, 0, 1, 1);
        m.color(0.12f, 0.38f, 0.58f);
        m.quad(-0.1f, dashY - 0.02f, F - 0.015f, 0.1f, dashY - 0.02f, F - 0.015f, 0.1f, dashY + 0.08f, F + 0.025f, -0.1f, dashY + 0.08f, F + 0.025f, 0, 0, 1, 1);
        // instrument binnacle in front of the driver
        m.color(PLASTIC);
        m.box(WHEEL_X, dashY - 0.01f, F + 0.1f, 0.36f, 0.07f, 0.2f, true);
        m.color(0.02f, 0.02f, 0.03f);
        m.quad(WHEEL_X + 0.17f, dashY - 0.06f, F + 0.005f, WHEEL_X - 0.17f, dashY - 0.06f, F + 0.005f, WHEEL_X - 0.17f, dashY + 0.055f, F + 0.02f, WHEEL_X + 0.17f, dashY + 0.055f, F + 0.02f, 0, 0, 1, 1);
        m.color(TRIMC);
        for (int g = -1; g <= 1; g += 2) {
            float gx = WHEEL_X + g * 0.08f;
            for (int i = 0; i < 16; i++) {
                double a0 = 2 * Math.PI * i / 16, a1 = 2 * Math.PI * (i + 1) / 16;
                float r = 0.045f, gz = F + 0.004f, gy = dashY - 0.002f;
                m.quad(gx + (float) Math.cos(a0) * r, gy + (float) Math.sin(a0) * r, gz,
                        gx + (float) Math.cos(a1) * r, gy + (float) Math.sin(a1) * r, gz,
                        gx + (float) Math.cos(a1) * r * 0.85f, gy + (float) Math.sin(a1) * r * 0.85f, gz,
                        gx + (float) Math.cos(a0) * r * 0.85f, gy + (float) Math.sin(a0) * r * 0.85f, gz, 0, 0, 1, 1);
            }
        }
        // A-pillars, roof header and door tops
        m.color(0.2f, 0.2f, 0.22f);
        for (int side = -1; side <= 1; side += 2) {
            float x0 = side * (hw - 0.07f), x1 = side * (hw - 0.2f);
            m.quad(x0, dashY - 0.02f, 1.12f, x0 - side * 0.06f, dashY - 0.02f, 1.12f, x1 - side * 0.05f, roof, 0.05f, x1, roof, 0.05f, 0, 0, 1, 1);
            // door top / window sill
            m.color(PLASTIC2);
            m.quad(side * (hw - 0.04f), dashY - 0.06f, 0.75f, side * (hw - 0.04f), dashY - 0.06f, -1.0f, side * (hw - 0.14f), dashY - 0.1f, -1.0f, side * (hw - 0.14f), dashY - 0.1f, 0.75f, 0, 0, 1, 1);
            m.color(0.16f, 0.16f, 0.18f);
            m.quad(side * (hw - 0.04f), dashY - 0.06f, 0.75f, side * (hw - 0.04f), dashY - 0.06f, -1.0f, side * (hw - 0.04f), 0.3f, -1.0f, side * (hw - 0.04f), 0.3f, 0.75f, 0, 0, 1, 1);
            // B pillar
            m.color(0.22f, 0.22f, 0.24f);
            m.quad(side * (hw - 0.05f), dashY - 0.06f, -0.55f, side * (hw - 0.05f), dashY - 0.06f, -0.7f, side * (hw - 0.2f), roof, -0.7f, side * (hw - 0.2f), roof, -0.55f, 0, 0, 1, 1);
            // exterior mirror housing seen from inside
            m.tint();
            m.box(side * (hw + 0.08f), dashY + 0.1f, 0.85f, 0.15f, 0.1f, 0.07f, false);
            m.color(0.5f, 0.6f, 0.7f);
            m.box(side * (hw + 0.08f), dashY + 0.11f, 0.81f, 0.13f, 0.08f, 0.005f, false);
            m.color(0.2f, 0.2f, 0.22f);
        }
        // roof liner front edge with sun visors
        m.color(0.62f, 0.6f, 0.56f);
        m.quad(-hw + 0.15f, roof, 0.05f, hw - 0.15f, roof, 0.05f, hw - 0.15f, roof - 0.04f, -0.6f, -hw + 0.15f, roof - 0.04f, -0.6f, 0, 0, 1, 1);
        m.color(0.55f, 0.53f, 0.5f);
        m.box(WHEEL_X, roof - 0.09f, 0.05f, 0.42f, 0.05f, 0.2f, true);
        m.box(-WHEEL_X, roof - 0.09f, 0.05f, 0.42f, 0.05f, 0.2f, true);
        // interior rear-view mirror
        m.color(0.08f, 0.08f, 0.09f);
        m.box(0, roof - 0.2f, 0.18f, 0.26f, 0.08f, 0.03f, true);
        // seats (driver and passenger backs seen at the edges)
        m.color(0.13f, 0.13f, 0.15f);
        m.box(-WHEEL_X, 0.4f, -0.25f, 0.5f, 0.55f, 0.5f, false);
        // learner "DİREKSİYON EĞİTİM" plate on the dash corner (sign atlas white cell kept)
        return m;
    }

    /** Steering wheel centred at the origin, facing -Z (the driver): leather rim, 3 spokes, airbag hub, controls. */
    public static MeshBuilder wheel() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        float R = 0.185f, r = 0.024f;
        int seg = 40, tube = 8;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            double mid = Math.toDegrees((a0 + a1) / 2);
            boolean top = Math.abs(mid - 90) < 3.5;                       // 12 o'clock marker
            boolean grip = Math.abs(mid - 20) < 22 || Math.abs(mid - 160) < 22;   // thumb grips at 9 and 3
            for (int j = 0; j < tube; j++) {
                double b0 = 2 * Math.PI * j / tube, b1 = 2 * Math.PI * (j + 1) / tube;
                float rr = grip ? r * 1.15f : r;
                float[] p00 = torus(a0, b0, R, rr), p10 = torus(a1, b0, R, rr), p11 = torus(a1, b1, R, rr), p01 = torus(a0, b1, R, rr);
                if (top) m.color(0.75f, 0.12f, 0.1f);
                else if (grip) m.color(0.17f, 0.16f, 0.15f);
                else m.color(0.12f, 0.12f, 0.13f);
                m.quad(p00[0], p00[1], p00[2], p10[0], p10[1], p10[2], p11[0], p11[1], p11[2], p01[0], p01[1], p01[2], 0, 0, 1, 1);
            }
        }
        // stitching line on the inside of the rim
        m.color(0.35f, 0.35f, 0.37f);
        for (int i = 0; i < seg; i += 2) {
            double a = 2 * Math.PI * i / seg;
            float x = (float) Math.cos(a) * (R - r * 0.9f), y = (float) Math.sin(a) * (R - r * 0.9f);
            m.box(x, y - 0.002f, -0.006f, 0.006f, 0.004f, 0.004f, false);
        }
        // spokes: two horizontal ones with a slight droop and a double lower spoke
        m.color(0.12f, 0.12f, 0.13f);
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 6; k++) {
                float x = side * (0.065f + k * 0.019f), y = -0.012f - k * 0.004f;
                m.box(x, y - 0.024f, 0.004f, 0.022f, 0.05f, 0.03f, false);
            }
            // spoke controls (audio / cruise) and silver trim
            m.color(0.2f, 0.2f, 0.22f);
            m.box(side * 0.1f, -0.03f, -0.014f, 0.045f, 0.03f, 0.006f, false);
            m.color(0.55f, 0.57f, 0.6f);
            m.box(side * 0.1f, -0.018f, -0.018f, 0.012f, 0.008f, 0.004f, false);
            m.box(side * 0.088f, -0.018f, -0.018f, 0.006f, 0.006f, 0.004f, false);
            m.box(side * 0.112f, -0.018f, -0.018f, 0.006f, 0.006f, 0.004f, false);
            m.color(0.6f, 0.62f, 0.66f);
            m.box(side * 0.1f, -0.046f, -0.012f, 0.06f, 0.003f, 0.004f, false);
            m.color(0.12f, 0.12f, 0.13f);
            m.box(side * 0.028f, -0.16f, 0.004f, 0.028f, 0.11f, 0.028f, false);
        }
        // hub with airbag cover (octagonal) and a silver emblem
        m.color(0.08f, 0.08f, 0.09f);
        disc(m, 0, -0.03f, -0.03f, 0.075f, 8);
        m.box(0, -0.1f, -0.005f, 0.13f, 0.14f, 0.05f, false);
        m.color(0.11f, 0.11f, 0.12f);
        disc(m, 0, -0.03f, -0.032f, 0.062f, 8);
        m.color(0.72f, 0.74f, 0.78f);
        disc(m, 0, -0.025f, -0.034f, 0.018f, 12);
        m.color(0.11f, 0.11f, 0.12f);
        disc(m, 0, -0.025f, -0.035f, 0.012f, 12);
        // column shroud
        m.color(0.1f, 0.1f, 0.11f);
        m.box(0, -0.075f, 0.1f, 0.09f, 0.08f, 0.24f, false);
        return m;
    }

    /** Flat disc in the XY plane facing -Z. */
    private static void disc(MeshBuilder m, float cx, float cy, float z, float r, int seg) {
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg + Math.PI / seg, a1 = 2 * Math.PI * (i + 1) / seg + Math.PI / seg;
            m.tri(cx, cy, z, cx + (float) Math.cos(a1) * r, cy + (float) Math.sin(a1) * r, z, cx + (float) Math.cos(a0) * r, cy + (float) Math.sin(a0) * r, z,
                    0, 0, 0, 0, 0, 0);
        }
    }

    /** Indicator stalk sticking out to the left (+X) of the steering column like a real car; origin at the pivot. */
    public static MeshBuilder stalk() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        // pivot housing on the column
        m.color(0.07f, 0.07f, 0.08f);
        m.box(0.01f, -0.022f, 0, 0.05f, 0.044f, 0.05f, false);
        // shaft (round, slightly tapered)
        m.color(0.1f, 0.1f, 0.11f);
        m.wheel(0.07f, 0, 0, 0.011f, 0.09f, 10);
        m.wheel(0.14f, 0, 0, 0.013f, 0.06f, 10);
        // grip with the rotary light switch: dark, silver ring, dark, end cap
        m.color(0.13f, 0.13f, 0.14f);
        m.wheel(0.19f, 0, 0, 0.017f, 0.04f, 12);
        m.color(0.55f, 0.57f, 0.6f);
        m.wheel(0.212f, 0, 0, 0.0175f, 0.006f, 12);
        m.color(0.16f, 0.16f, 0.17f);
        m.wheel(0.232f, 0, 0, 0.018f, 0.034f, 12);
        m.color(0.09f, 0.09f, 0.1f);
        m.wheel(0.252f, 0, 0, 0.014f, 0.008f, 12);
        // white light-symbol marks on the switch
        m.color(0.9f, 0.9f, 0.9f);
        m.box(0.228f, 0.016f, -0.004f, 0.004f, 0.003f, 0.004f, false);
        m.box(0.238f, 0.016f, -0.004f, 0.004f, 0.003f, 0.004f, false);
        return m;
    }

    private static float[] torus(double a, double b, float R, float r) {
        float cx = (float) Math.cos(a) * R, cy = (float) Math.sin(a) * R;
        float nx = (float) Math.cos(a), ny = (float) Math.sin(a);
        return new float[]{cx + nx * (float) Math.cos(b) * r, cy + ny * (float) Math.cos(b) * r, (float) Math.sin(b) * r};
    }

    // ------------------------------------------------------------------ A2 motorcycle (helmet camera)
    /** Steering pivot of the handlebar (local frame of the bike). */
    public static final float BAR_Y = 1.0f, BAR_Z = 0.47f;

    /** The bike as seen from the rider's helmet: tank, frame and wheels (the bars are separate). */
    public static MeshBuilder motoBody() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        Models.moto(m, false, false);
        // rider's thighs and knees hugging the tank
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.17f;
            m.color(Models.JEANS);
            Models.beam(m, x * 0.8f, 0.92f, -0.28f, x * 1.25f, 0.8f, 0.12f, 0.15f);
            m.color(Models.PAD);
            m.box(x * 1.28f, 0.72f, 0.13f, 0.1f, 0.14f, 0.07f, false);
        }
        return m;
    }

    /** Handlebar, cluster, mirrors, the rider's forearms and gloves, around the steering pivot. */
    public static MeshBuilder motoBars() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        Models.handlebar(m);
        for (int s = -1; s <= 1; s += 2) {
            m.color(Models.JACKET);
            Models.beam(m, s * 0.27f, 1.2f, 0.18f, s * 0.31f, 1.08f, 0.42f, 0.085f);
            m.color(0.05f, 0.05f, 0.05f);
            m.sphere(s * 0.31f, 1.07f, 0.42f, 0.055f, 0.05f, 0.065f, 10, 6);
            m.box(s * 0.31f, 1.06f, 0.46f, 0.09f, 0.03f, 0.05f, false);
        }
        return m;
    }
}
