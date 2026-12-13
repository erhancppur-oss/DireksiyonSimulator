package com.maximasoft.direksiyon.render;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.MotoTrack;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** 3D view of the A2 exam yard: painted manoeuvre areas, cones, the bike with its rider and a helmet camera. */
public final class MotoTrackRenderer implements GLSurfaceView.Renderer {
    public static final int CAM_HELMET = 0, CAM_CHASE = 1, CAM_TOP = 2;
    public volatile int camMode = CAM_HELMET;
    public volatile boolean paused = true, guide;
    public final float[] color;

    private final MotoTrack track;
    private final Gl gl = new Gl();
    private final Textures tex = new Textures();
    private Mesh grass, yard, paint, props, sky, bike, body, bars, cone, shadow, block, dyn;
    private final MeshBuilder db = new MeshBuilder();
    private final float[] proj = new float[16], view = new float[16], vp = new float[16], mvp = new float[16], model = new float[16];
    private final float[] cam = new float[3], look = new float[3], up = {0, 1, 0};
    private boolean camInit;
    private int width, height;
    private long lastNs;

    private final int bikeModel;
    private final float[] eye;

    public MotoTrackRenderer(MotoTrack t, float[] color, int bikeModel) {
        track = t;
        this.color = color;
        this.bikeModel = bikeModel;
        eye = Models.eye(bikeModel);
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        gl.init();
        tex.init();
        MeshBuilder g = new MeshBuilder();
        g.ground(-300, -300, 400, -300, 400, 300, -300, 300, -0.02f, 0, 0, 140, 120);
        grass = Mesh.of(g, tex.grass);
        MeshBuilder y = new MeshBuilder();
        y.ground(-14, -16, 114, -16, 114, 84, -14, 84, 0, 0, 0, 32, 25);
        yard = Mesh.of(y, tex.asphalt);
        paint = Mesh.of(paint(), tex.signs);
        props = Mesh.of(props(), tex.signs);
        MeshBuilder sd = GameRenderer.sky(new float[]{0.3f, 0.52f, 0.88f}, new float[]{0.82f, 0.88f, 0.95f});
        GameRenderer.clouds(sd);
        sky = Mesh.of(sd, tex.white);
        bike = Mesh.of(Models.car(bikeModel), tex.signs);
        body = Mesh.of(Interior.motoBody(bikeModel), tex.signs);
        bars = Mesh.of(Interior.motoBars(bikeModel), tex.signs);
        cone = Mesh.of(cone(), tex.signs);
        shadow = Mesh.of(Models.shadow(), tex.signs);
        MeshBuilder b = new MeshBuilder();
        Models.white(b);
        float[] ob = MotoTrack.obstacle();
        for (int i = 0; i < 4; i++) {
            b.color(i % 2 == 0 ? 0.9f : 0.97f, i % 2 == 0 ? 0.12f : 0.97f, i % 2 == 0 ? 0.1f : 0.97f);
            float w = (ob[1] - ob[0]) / 4;
            b.box(ob[0] + w * (i + 0.5f), 0, -(ob[2] + ob[3]) / 2, w, 0.55f, ob[3] - ob[2], false);
        }
        block = Mesh.of(b, tex.signs);
        dyn = Mesh.dynamic(tex.signs);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        lastNs = System.nanoTime();
    }

    // ------------------------------------------------------------------ static meshes
    private static void line(MeshBuilder m, float x0, float y0, float x1, float y1, float w) {
        m.strip(x0, y0, x1, y1, w / 2, 0.012f, 1);
    }

    private static void ring(MeshBuilder m, float cx, float cy, float r, float w) {
        int n = 48;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float ri = r - w / 2, ro = r + w / 2;
            m.ground(cx + c0 * ri, cy + s0 * ri, cx + c1 * ri, cy + s1 * ri, cx + c1 * ro, cy + s1 * ro, cx + c0 * ro, cy + s0 * ro, 0.012f, 0, 0, 1, 1);
        }
    }

    private static MeshBuilder paint() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        float W = 0.12f;
        for (int s = 0; s < MotoTrack.STAGES; s++) {
            float ox = MotoTrack.stageX(s);
            m.color(0.95f, 0.95f, 0.95f);
            // stage number boxes painted at the start
            for (int k = 0; k <= s; k++) m.ground(ox - 1.2f + k * 0.45f, -9, ox - 0.9f + k * 0.45f, -9, ox - 0.9f + k * 0.45f, -8.2f, ox - 1.2f + k * 0.45f, -8.2f, 0.012f, 0, 0, 1, 1);
        }
        float ox = MotoTrack.stageX(MotoTrack.SLALOM);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - 3.5f, 0, ox + 3.5f, 0, 0.2f);
        for (float yy = 0; yy < 68; yy += 3) { line(m, ox - 4.5f, yy, ox - 4.5f, yy + 1.5f, W); line(m, ox + 4.5f, yy, ox + 4.5f, yy + 1.5f, W); }
        line(m, ox - 3.5f, 68, ox + 3.5f, 68, 0.2f);
        ox = MotoTrack.stageX(MotoTrack.EIGHT);
        m.color(1f, 0.82f, 0.1f);
        ring(m, ox - 3.5f, 6, 3.5f, 0.14f);
        ring(m, ox + 3.5f, 6, 3.5f, 0.14f);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - 0.8f, 0, ox + 0.8f, 0, 0.2f);
        ox = MotoTrack.stageX(MotoTrack.BALANCE);
        m.color(0.98f, 0.82f, 0.08f);
        m.ground(ox - 0.1f, 0, ox + 0.1f, 0, ox + 0.1f, 20, ox - 0.1f, 20, 0.03f, 0, 0, 1, 1);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - 1.2f, 0, ox + 1.2f, 0, 0.15f);
        line(m, ox - 1.2f, 20, ox + 1.2f, 20, 0.15f);
        ox = MotoTrack.stageX(MotoTrack.UTURN);
        line(m, ox - 3, 0, ox - 3, 8, W); line(m, ox + 3, 0, ox + 3, 8, W); line(m, ox - 3, 8, ox + 3, 8, W);
        for (float xx = -3; xx < 3; xx += 1) line(m, ox + xx, 0, ox + xx + 0.5f, 0, W);
        // accelerate and stop: lane, 30 m (yellow) and 60 m (red) lines
        ox = MotoTrack.stageX(MotoTrack.ACCEL);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - 1.8f, 0, ox - 1.8f, 75, W); line(m, ox + 1.8f, 0, ox + 1.8f, 75, W);
        line(m, ox - 1.8f, 0, ox + 1.8f, 0, 0.2f);
        m.color(1f, 0.8f, 0.05f);
        line(m, ox - 1.8f, 30, ox + 1.8f, 30, 0.35f);
        m.color(0.9f, 0.12f, 0.1f);
        line(m, ox - 1.8f, 60, ox + 1.8f, 60, 0.35f);
        ox = MotoTrack.stageX(MotoTrack.OBSTACLE);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - MotoTrack.LANE, 0, ox + MotoTrack.LANE, 0, 0.2f);
        m.color(1f, 0.8f, 0.05f);
        line(m, ox - MotoTrack.LANE, 26.5f, ox + MotoTrack.LANE, 26.5f, 0.2f);
        ox = MotoTrack.stageX(MotoTrack.BRAKE);
        m.color(0.95f, 0.95f, 0.95f);
        line(m, ox - 1.8f, 0, ox - 1.8f, 60, W); line(m, ox + 1.8f, 0, ox + 1.8f, 60, W);
        line(m, ox - 1.8f, 0, ox + 1.8f, 0, 0.2f);
        return m;
    }

    private static MeshBuilder props() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        // fence around the yard
        m.color(0.55f, 0.58f, 0.6f);
        float[][] fence = {{-14, -16, 114, -16}, {114, -16, 114, 84}, {114, 84, -14, 84}, {-14, 84, -14, -16}};
        for (float[] f : fence) {
            float l = (float) Math.hypot(f[2] - f[0], f[3] - f[1]);
            for (float t = 0; t <= l; t += 3) {
                float px = f[0] + (f[2] - f[0]) * t / l, py = f[1] + (f[3] - f[1]) * t / l;
                m.box(px, 0, -py, 0.07f, 1.8f, 0.07f, false);
            }
            m.color(0.62f, 0.65f, 0.68f);
            for (int k = 0; k < 3; k++) {
                float h = 0.4f + k * 0.65f;
                float dx = f[2] - f[0], dy = f[3] - f[1];
                float nx = -dy / l * 0.02f, ny = dx / l * 0.02f;
                m.quad(f[0] - nx, h, -(f[1] - ny), f[2] - nx, h, -(f[3] - ny), f[2] - nx, h + 0.04f, -(f[3] - ny), f[0] - nx, h + 0.04f, -(f[1] - ny), 0, 0, 1, 1);
            }
            m.color(0.55f, 0.58f, 0.6f);
        }
        // exam office, shelter and flag
        m.color(0.93f, 0.9f, 0.82f);
        m.box(-6, 0, 10, 7, 3.2f, 5, false);
        m.color(0.72f, 0.2f, 0.16f);
        m.box(-6, 3.2f, 10, 7.6f, 0.3f, 5.6f, false);
        m.color(0.2f, 0.3f, 0.4f);
        m.box(-2.48f, 0.9f, 10, 0.02f, 1.2f, 3.4f, false);
        m.color(0.85f, 0.85f, 0.87f);
        m.box(-3, 0, 2, 0.1f, 8, 0.1f, false);
        m.color(0.88f, 0.08f, 0.1f);
        m.quad(-2.95f, 7.9f, -2, -0.9f, 7.9f, -2, -0.9f, 6.6f, -2, -2.95f, 6.6f, -2, 0, 0, 1, 1);
        m.color(1, 1, 1);
        // crescent and star approximated with small boxes
        m.box(-2.3f, 7.05f, -2.01f, 0.32f, 0.42f, 0.005f, false);
        m.color(0.88f, 0.08f, 0.1f);
        m.box(-2.2f, 7.1f, -2.02f, 0.28f, 0.32f, 0.005f, false);
        m.color(1, 1, 1);
        m.box(-1.75f, 7.18f, -2.02f, 0.14f, 0.14f, 0.005f, false);
        // trees and a few buildings outside the fence
        java.util.Random r = new java.util.Random(7);
        for (int i = 0; i < 46; i++) {
            float tx, ty;
            int side = i % 4;
            if (side == 0) { tx = -22 + r.nextFloat() * 145; ty = -24 - r.nextFloat() * 8; }
            else if (side == 1) { tx = -22 + r.nextFloat() * 145; ty = 92 + r.nextFloat() * 8; }
            else if (side == 2) { tx = -22 - r.nextFloat() * 8; ty = -20 + r.nextFloat() * 110; }
            else { tx = 122 + r.nextFloat() * 8; ty = -20 + r.nextFloat() * 110; }
            float h = 3 + r.nextFloat() * 3;
            m.color(0.35f, 0.25f, 0.16f);
            m.cylinder(tx, 0, -ty, 0.18f, 0.14f, h * 0.5f, 6, false);
            m.color(0.2f + r.nextFloat() * 0.1f, 0.45f + r.nextFloat() * 0.15f, 0.2f);
            m.sphere(tx, h * 0.72f, -ty, h * 0.32f, h * 0.38f, h * 0.32f, 8, 6);
        }
        float[][] blds = {{-40, 20, 12, 18, 14}, {-40, 55, 12, 16, 20}, {140, 10, 14, 20, 11}, {140, 50, 14, 22, 17}, {30, 115, 26, 12, 9}, {80, 118, 20, 12, 23}};
        float[][] cols = {{0.93f, 0.86f, 0.72f}, {0.82f, 0.86f, 0.9f}, {0.95f, 0.8f, 0.7f}};
        for (int i = 0; i < blds.length; i++) {
            float[] bb = blds[i];
            m.color(cols[i % 3]);
            m.box(bb[0], 0, -bb[1], bb[2], bb[4], bb[3], false);
            m.color(0.25f, 0.32f, 0.4f);
            for (float fy = 2; fy < bb[4] - 1; fy += 3)
                m.box(bb[0], fy, -bb[1], bb[2] + 0.04f, 1.2f, bb[3] * 0.8f, false);
            m.color(cols[i % 3]);
            for (float fy = 2; fy < bb[4] - 1; fy += 3)
                for (float fz = -bb[3] * 0.4f; fz < bb[3] * 0.4f; fz += 2.6f)
                    m.box(bb[0], fy - 0.1f, -bb[1] + fz + 2f, bb[2] + 0.06f, 1.4f, 0.6f, false);
        }
        // brake-test traffic light pole
        float bx = MotoTrack.stageX(MotoTrack.BRAKE) + 2.6f;
        m.color(0.2f, 0.22f, 0.25f);
        m.box(bx, 0, -52, 0.12f, 3.2f, 0.12f, false);
        m.box(bx, 2.4f, -52, 0.35f, 0.9f, 0.3f, false);
        return m;
    }

    private static MeshBuilder cone() {
        MeshBuilder m = new MeshBuilder();
        Models.white(m);
        m.color(0.12f, 0.12f, 0.13f);
        m.box(0, 0, 0, 0.36f, 0.03f, 0.36f, false);
        m.color(1f, 0.42f, 0.05f);
        m.cylinder(0, 0.03f, 0, 0.15f, 0.1f, 0.18f, 12, false);
        m.color(0.98f, 0.98f, 0.98f);
        m.cylinder(0, 0.21f, 0, 0.1f, 0.075f, 0.1f, 12, false);
        m.color(1f, 0.42f, 0.05f);
        m.cylinder(0, 0.31f, 0, 0.075f, 0.02f, 0.17f, 12, true);
        return m;
    }

    // ------------------------------------------------------------------ frame
    @Override
    public void onSurfaceChanged(GL10 unused, int w, int h) {
        width = w;
        height = h;
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastNs) / 1e9f);
        lastNs = now;
        if (!paused) {
            int steps = Math.max(1, (int) Math.ceil(dt / 0.02f));
            for (int i = 0; i < steps; i++) track.update(dt / steps);
        }
        GLES20.glViewport(0, 0, width, height);
        GLES20.glClearColor(0.8f, 0.86f, 0.93f, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        camera(dt);
        boolean helmet = camMode == CAM_HELMET;
        Matrix.perspectiveM(proj, 0, helmet ? 70 : 58, width / (float) Math.max(1, height), helmet ? 0.08f : 0.4f, 1500f);
        Matrix.setLookAtM(view, 0, cam[0], cam[1], cam[2], look[0], look[1], look[2], up[0], up[1], up[2]);
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0);

        GLES20.glUseProgram(gl.prog);
        GLES20.glUniform1i(gl.uTex, 0);
        float[] L = {-0.42f, 0.82f, 0.38f};
        float l = (float) Math.sqrt(L[0] * L[0] + L[1] * L[1] + L[2] * L[2]);
        GLES20.glUniform3f(gl.uLight, L[0] / l, L[1] / l, L[2] / l);
        GLES20.glUniform3f(gl.uAmb, 0.5f, 0.52f, 0.58f);
        GLES20.glUniform3f(gl.uSun, 0.62f, 0.58f, 0.5f);
        GLES20.glUniform3f(gl.uFog, 0.8f, 0.86f, 0.93f);
        GLES20.glUniform3f(gl.uCam, cam[0], cam[1], cam[2]);
        GLES20.glUniform1f(gl.uHeadOn, 0f);
        GLES20.glUniform1f(gl.uAlpha, 1f);
        GLES20.glUniform1f(gl.uSpec, 0f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);

        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, cam[0], -20, cam[2]);
        GLES20.glDepthMask(false);
        GLES20.glUniform1f(gl.uFogDen, 0f);
        draw(sky, model, 1f);
        GLES20.glDepthMask(true);
        GLES20.glUniform1f(gl.uFogDen, 0.0016f);
        Matrix.setIdentityM(model, 0);
        draw(grass, model, 0);
        draw(yard, model, 0);
        draw(paint, model, 0);
        draw(props, model, 0);
        draw(block, model, 0);

        // cones (knocked cones lie on their side)
        for (MotoTrack.Cone c : track.cones) {
            Matrix.setIdentityM(model, 0);
            Matrix.translateM(model, 0, c.x, 0, -c.y);
            if (c.down) {
                Matrix.rotateM(model, 0, 180f - (float) Math.toDegrees(c.fallDir), 0, 1, 0);
                Matrix.translateM(model, 0, 0, 0.15f, 0);
                Matrix.rotateM(model, 0, 82, 1, 0, 0);
            }
            draw(cone, model, 0);
        }
        dynamic();
        Matrix.setIdentityM(model, 0);
        draw(dyn, model, 0.6f);

        // bike
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, track.x, 0, -track.y);
        Matrix.rotateM(model, 0, 180f - (float) Math.toDegrees(track.heading), 0, 1, 0);
        Matrix.rotateM(model, 0, track.lean, 0, 0, 1);
        GLES20.glUniform3f(gl.uTint, color[0], color[1], color[2]);
        GLES20.glUniform1f(gl.uSpec, 0.55f);
        if (helmet) {
            draw(body, model, 0);
            float[] bm = new float[16];
            System.arraycopy(model, 0, bm, 0, 16);
            Matrix.translateM(bm, 0, 0, Interior.BAR_Y, Interior.BAR_Z);
            Matrix.rotateM(bm, 0, -24, 1, 0, 0);
            Matrix.rotateM(bm, 0, -track.barAngle, 0, 1, 0);
            Matrix.rotateM(bm, 0, 24, 1, 0, 0);
            Matrix.translateM(bm, 0, 0, -Interior.BAR_Y, -Interior.BAR_Z);
            GLES20.glUniform3f(gl.uTint, 1, 1, 1);
            draw(bars, bm, 0);
        } else {
            draw(bike, model, 0);
        }
        GLES20.glUniform1f(gl.uSpec, 0f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, track.x, 0, -track.y);
        Matrix.rotateM(model, 0, 180f - (float) Math.toDegrees(track.heading), 0, 1, 0);
        Matrix.scaleM(model, 0, 0.7f, 1, 2.1f);
        draw(shadow, model, 0);
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    /** Brake light, the practice guide line. */
    private void dynamic() {
        MeshBuilder m = db;
        m.clear();
        Models.white(m);
        float bx = MotoTrack.stageX(MotoTrack.BRAKE) + 2.6f;
        boolean red = track.stage == MotoTrack.BRAKE && track.brakeLight;
        m.color(red ? 1f : 0.25f, red ? 0.1f : 0.05f, red ? 0.08f : 0.05f);
        m.box(bx, 2.95f, -51.84f, 0.22f, 0.22f, 0.02f, false);
        boolean green = track.stage == MotoTrack.BRAKE && !track.brakeLight;
        m.color(0.05f, green ? 0.95f : 0.2f, green ? 0.4f : 0.08f);
        m.box(bx, 2.5f, -51.84f, 0.22f, 0.22f, 0.02f, false);
        if (guide && track.stage >= 0) {
            m.color(0.3f, 0.9f, 1f);
            float ox = MotoTrack.stageX(track.stage);
            switch (track.stage) {
                case MotoTrack.SLALOM:
                    for (float y = 2; y < 66; y += 0.8f) dot(m, ox + 1.15f * (float) Math.cos(Math.PI * (y - 8) / 6.5f), y);
                    break;
                case MotoTrack.EIGHT:
                    for (int i = 0; i < 64; i++) {
                        double a = 2 * Math.PI * i / 64;
                        dot(m, ox - 3.5f + 3.3f * (float) Math.cos(a), 6 + 3.3f * (float) Math.sin(a));
                        dot(m, ox + 3.5f + 3.3f * (float) Math.cos(a), 6 + 3.3f * (float) Math.sin(a));
                    }
                    break;
                case MotoTrack.UTURN:
                    for (float y = -3; y < 4; y += 0.6f) { dot(m, ox + 1.6f, y); dot(m, ox - 1.6f, y); }
                    for (int i = 0; i <= 16; i++) {
                        double a = Math.PI * i / 16;
                        dot(m, ox + 1.6f * (float) Math.cos(a), 4 + 1.6f * (float) Math.sin(a) * 1.6f);
                    }
                    break;
                case MotoTrack.OBSTACLE:
                    for (float y = 0; y < 48; y += 0.8f) {
                        float gx = y < 26.5f ? 0 : y < 29 ? (y - 26.5f) / 2.5f * 0.9f : y < 31 ? 0.9f : y < 34 ? 0.9f * (1 - (y - 31) / 3) : 0;
                        dot(m, ox + gx, y);
                    }
                    break;
                default:
                    break;
            }
        }
        dyn.upload(m);
    }

    private static void dot(MeshBuilder m, float x, float y) {
        m.ground(x - 0.07f, y - 0.07f, x + 0.07f, y - 0.07f, x + 0.07f, y + 0.07f, x - 0.07f, y + 0.07f, 0.02f, 0, 0, 1, 1);
    }

    private void camera(float dt) {
        float hx = (float) Math.sin(track.heading), hy = (float) Math.cos(track.heading);
        up[0] = 0; up[1] = 1; up[2] = 0;
        switch (camMode) {
            case CAM_HELMET: {
                double lr = Math.toRadians(track.lean);
                float rx = hy, ry = -hx;
                float sx = (float) Math.sin(lr) * eye[0], h = (float) Math.cos(lr) * eye[0];
                float x = track.x + hx * eye[1] + rx * sx, y = track.y + hy * eye[1] + ry * sx;
                cam[0] = x; cam[1] = h; cam[2] = -y;
                look[0] = x + hx * 20; look[1] = h - 5.6f; look[2] = -(y + hy * 20);
                float s = (float) Math.sin(lr) * 0.85f, c = (float) Math.cos(lr);
                up[0] = rx * s; up[1] = c; up[2] = -ry * s;
                camInit = false;
                return;
            }
            case CAM_TOP: {
                float tx = track.x - hx * 6, ty = 17, tz = -(track.y - hy * 6);
                smooth(tx, ty, tz, dt, 4f);
                look[0] = track.x + hx * 3; look[1] = 0; look[2] = -(track.y + hy * 3);
                return;
            }
            default: {
                float tx = track.x - hx * 4.6f, ty = 2.4f, tz = -(track.y - hy * 4.6f);
                smooth(tx, ty, tz, dt, 6f);
                look[0] = track.x + hx * 4; look[1] = 0.9f; look[2] = -(track.y + hy * 4);
            }
        }
    }

    private void smooth(float tx, float ty, float tz, float dt, float rate) {
        if (!camInit || Math.hypot(tx - cam[0], tz - cam[2]) > 25) { cam[0] = tx; cam[1] = ty; cam[2] = tz; camInit = true; }
        float k = 1 - (float) Math.exp(-dt * rate);
        cam[0] += (tx - cam[0]) * k;
        cam[1] += (ty - cam[1]) * k;
        cam[2] += (tz - cam[2]) * k;
    }

    private void draw(Mesh m, float[] modelM, float emit) {
        Matrix.multiplyMM(mvp, 0, vp, 0, modelM, 0);
        GLES20.glUniformMatrix4fv(gl.uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(gl.uModel, 1, false, modelM, 0);
        GLES20.glUniform1f(gl.uEmit, emit);
        m.draw(gl);
    }
}
