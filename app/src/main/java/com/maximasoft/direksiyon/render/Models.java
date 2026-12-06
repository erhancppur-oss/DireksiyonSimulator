package com.maximasoft.direksiyon.render;

import com.maximasoft.direksiyon.engine.CarSpec;

/**
 * Low-poly models built in code. Local frame: +Z forward, +Y up, +X = left side of the car.
 * Car meshes are textured with the sign atlas (most vertices sample its white cell).
 */
public final class Models {
    static final float[] GLASS = {0.13f, 0.17f, 0.21f};
    static final float[] TYRE = {0.08f, 0.08f, 0.09f};
    static final float[] RIM = {0.72f, 0.74f, 0.77f};
    static final float[] TRIM = {0.12f, 0.12f, 0.13f};

    public static void white(MeshBuilder m) {
        float[] uv = Textures.signUV(62);
        m.uvPoint((uv[0] + uv[2]) / 2, (uv[1] + uv[3]) / 2);
    }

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
        boolean box = model == CarSpec.VAN || model == CarSpec.MINIBUS || model == CarSpec.AMBULANCE;
        boolean coupe = model == CarSpec.COUPE;
        float clear = model == CarSpec.SUV ? 0.42f : model == CarSpec.CROSSOVER ? 0.38f : coupe ? 0.26f : 0.32f;
        float belt = box ? 1.0f : (model == CarSpec.SUV ? 1.08f : model == CarSpec.CROSSOVER ? 1.02f : coupe ? 0.86f : 0.95f);
        float wr = model == CarSpec.SUV ? 0.37f : model == CarSpec.CROSSOVER ? 0.35f : coupe ? 0.33f : (box ? 0.33f : 0.31f);

        // lower body
        m.tint();
        float[] lower = {
                -L / 2, clear, L / 2, clear, L / 2, belt - 0.32f, L / 2 - (box ? 0.25f : 0.42f), belt - 0.06f,
                -L / 2 + 0.08f, belt, -L / 2, belt - 0.22f};
        m.profile(lower, hw, hw, 9);
        // bumpers
        m.color(TRIM);
        m.box(0, clear - 0.04f, L / 2 - 0.08f, s.width * 0.96f, 0.2f, 0.22f, false);
        m.box(0, clear - 0.04f, -L / 2 + 0.08f, s.width * 0.96f, 0.2f, 0.22f, false);
        // greenhouse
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
        float topHw = hw - (box ? 0.1f : 0.2f);
        m.color(GLASS);
        float[] gh = {rearBase, belt, wsBase, belt, roofF, H - 0.04f, roofR, H - 0.04f};
        m.profile(gh, hw - 0.04f, topHw, belt + 0.01f);
        // roof panel + pillars (body colour)
        m.tint();
        m.box(0, H - 0.06f, (roofF + roofR) / 2, topHw * 2 + 0.04f, 0.07f, roofF - roofR + 0.05f, false);
        float bp = (wsBase + rearBase) / 2 + (box ? 0.2f : 0.05f);
        m.box(hw - 0.06f - (hw - topHw) / 2, belt, bp, 0.07f, H - belt - 0.05f, 0.12f, false);
        m.box(-(hw - 0.06f - (hw - topHw) / 2), belt, bp, 0.07f, H - belt - 0.05f, 0.12f, false);
        if (box) {
            m.color(GLASS);
            // side windows strip for vans already in greenhouse; add a stripe for minibus / ambulance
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
        // lights (static lenses, glow added at runtime)
        m.color(0.92f, 0.94f, 0.96f);
        float ly = belt - 0.38f;
        m.box(hw - 0.3f, ly, L / 2 + 0.005f, 0.38f, 0.12f, 0.02f, false);
        m.box(-(hw - 0.3f), ly, L / 2 + 0.005f, 0.38f, 0.12f, 0.02f, false);
        m.color(0.55f, 0.05f, 0.05f);
        m.box(hw - 0.22f, ly + 0.04f, -L / 2 - 0.005f, 0.32f, 0.13f, 0.02f, false);
        m.box(-(hw - 0.22f), ly + 0.04f, -L / 2 - 0.005f, 0.32f, 0.13f, 0.02f, false);
        // grille + plates (white with the blue TR strip)
        m.color(TRIM);
        m.box(0, ly - 0.04f, L / 2 + 0.006f, 0.6f, 0.14f, 0.02f, false);
        plate(m, clear + 0.06f, L / 2 + 0.13f);
        plate(m, clear + 0.18f, -L / 2 - 0.13f);
        // mirrors
        m.tint();
        m.box(hw + 0.1f, belt + 0.05f, wsBase - 0.12f, 0.16f, 0.12f, 0.08f, false);
        m.box(-hw - 0.1f, belt + 0.05f, wsBase - 0.12f, 0.16f, 0.12f, 0.08f, false);
        // wheels
        float wz = L / 2 - (box ? 0.7f : 0.78f), wx = hw - 0.12f;
        wheels(m, wx, wr, wz, -L / 2 + (box ? 0.75f : 0.72f));
        return m;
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
}
