package com.maximasoft.direksiyon.render;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.Incident;
import com.maximasoft.direksiyon.engine.Pedestrian;
import com.maximasoft.direksiyon.engine.Player;
import com.maximasoft.direksiyon.engine.RoadNetwork;
import com.maximasoft.direksiyon.engine.Signal;
import com.maximasoft.direksiyon.engine.Traffic;
import com.maximasoft.direksiyon.engine.Vehicle;
import com.maximasoft.direksiyon.engine.World;

import java.util.ArrayList;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Draws the 3D scene (main view + rear-view mirror) and steps the simulation each frame. */
public final class GameRenderer implements GLSurfaceView.Renderer {
    public static final int CAM_CHASE = 0, CAM_COCKPIT = 1, CAM_TOP = 2;

    private final World world;
    public volatile int camMode = CAM_COCKPIT;
    public volatile boolean paused;
    public volatile boolean mirrorOn = true;

    private final Gl gl = new Gl();
    private final Textures tex = new Textures();
    private final ArrayList<Mesh> cityMeshes = new ArrayList<>();
    private Mesh facadeStart;
    private int facadeFrom;
    private Mesh glowMesh, poolMesh, shadowMesh, trainMesh, skyDay, skyNight;
    private final Mesh[] carMeshes = new Mesh[CarSpec.ALL.length];
    private Mesh lampMesh, dynMesh;
    private final MeshBuilder lb = new MeshBuilder(), db = new MeshBuilder();
    private CityBuilder city;

    private final float[] proj = new float[16], view = new float[16], vp = new float[16], model = new float[16], mvp = new float[16];
    private final float[] camPos = new float[3], camLook = new float[3];
    private int width = 1, height = 1;
    private long lastNs;
    private boolean camInit;
    private float time, lastDt = 0.016f;
    private int frames;
    private float fpsT;

    public GameRenderer(World world) { this.world = world; }

    /** Rear-view mirror rectangle in screen pixels {x, yTop, w, h}. */
    public static int[] mirrorRect(int w, int h) {
        int mw = (int) (w * 0.27f), mh = (int) (mw * 0.26f);
        return new int[]{(w - mw) / 2, (int) (h * 0.025f), mw, mh};
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        gl.init();
        tex.init();
        city = new CityBuilder(world.net);
        city.build();
        add(city.grass, tex.grass);
        add(city.asphalt, tex.asphalt);
        add(city.sidewalk, tex.sidewalk);
        add(city.concrete, tex.concrete);
        add(city.plain, tex.white);
        add(city.roof, tex.roofTile);
        add(city.shops, tex.shops);
        add(city.signs, tex.signs);
        facadeFrom = cityMeshes.size();
        for (int i = 0; i < city.facades.length; i++) add(city.facades[i], tex.facades[i]);
        glowMesh = Mesh.of(city.glow, tex.signs);
        poolMesh = Mesh.of(city.pools, tex.signs);
        for (int i = 0; i < carMeshes.length; i++) carMeshes[i] = Mesh.of(Models.car(i), tex.signs);
        shadowMesh = Mesh.of(Models.shadow(), tex.signs);
        trainMesh = Mesh.of(Models.train(), tex.signs);
        MeshBuilder sd = sky(new float[]{0.32f, 0.52f, 0.86f}, new float[]{0.8f, 0.87f, 0.94f});
        clouds(sd);
        skyDay = Mesh.of(sd, tex.white);
        if (world.player.moto) {
            interior = Mesh.of(Interior.motoBody(world.player.model), tex.signs);
            wheelMesh = Mesh.of(Interior.motoBars(world.player.model), tex.signs);
        } else {
            interior = Mesh.of(Interior.build(CarSpec.ALL[world.player.model]), tex.signs);
            wheelMesh = Mesh.of(Interior.wheel(), tex.signs);
        }
        stalkMesh = Mesh.of(Interior.stalk(), tex.signs);
        skyNight = Mesh.of(sky(new float[]{0.01f, 0.02f, 0.07f}, new float[]{0.09f, 0.11f, 0.2f}), tex.white);
        lampMesh = Mesh.dynamic(tex.signs);
        dynMesh = Mesh.dynamic(tex.signs);
        Models.white(lb);
        Models.white(db);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        lastNs = System.nanoTime();
    }

    private void add(MeshBuilder b, int texture) {
        if (b.vertexCount() > 0) cityMeshes.add(Mesh.of(b, texture));
        else cityMeshes.add(null);
    }

    private Mesh interior, wheelMesh, stalkMesh;
    private float stalkDeg;
    private boolean incCam;
    private float incHx, incHy;
    private float wheelDeg, prevHeading;
    private boolean headingInit;
    /** Motorcycle: lean (roll, degrees, + = leaning right) and handlebar angle. */
    public volatile float leanDeg;
    private float barDeg, prevHd2;
    private boolean hd2Init;
    private final float[] camUp = {0, 1, 0};

    private void updateLean(Player p, float dt) {
        float hd = (float) Math.atan2(p.hx, p.hy);     // clockwise from north: + = turning right
        if (!hd2Init) { prevHd2 = hd; hd2Init = true; }
        float d = hd - prevHd2;
        while (d > Math.PI) d -= 2 * Math.PI;
        while (d < -Math.PI) d += 2 * Math.PI;
        prevHd2 = hd;
        float yawRate = d / Math.max(0.001f, dt);
        float v = Math.abs(p.v);
        float target = (float) Math.toDegrees(Math.atan(v * yawRate / 9.81f));
        target = Math.max(-38, Math.min(38, target));
        if (v < 1f) target *= v;
        leanDeg += (target - leanDeg) * Math.min(1, dt * 4);
        float bar = v > 0.5f ? (float) Math.toDegrees(Math.atan(1.36f * yawRate / Math.max(v, 2f))) * 1.5f : barDeg;
        bar = Math.max(-28, Math.min(28, bar));
        barDeg += (bar - barDeg) * Math.min(1, dt * 5);
    }

    static void clouds(MeshBuilder m) {
        java.util.Random r = new java.util.Random(5);
        for (int i = 0; i < 26; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            float dist = 900 + r.nextFloat() * 350, y = 160 + r.nextFloat() * 260;
            float cx = (float) Math.cos(a) * dist, cz = (float) Math.sin(a) * dist;
            int puffs = 3 + r.nextInt(4);
            for (int k = 0; k < puffs; k++) {
                float ox = (r.nextFloat() - 0.5f) * 140, oz = (r.nextFloat() - 0.5f) * 60, s = 45 + r.nextFloat() * 55;
                m.color(0.86f, 0.89f, 0.93f);
                m.sphere(cx + ox, y - s * 0.15f, cz + oz, s * 1.1f, s * 0.28f, s * 0.8f, 8, 3);
                m.color(1f, 1f, 1f);
                m.sphere(cx + ox, y + s * 0.05f, cz + oz, s, s * 0.42f, s * 0.75f, 8, 4);
            }
        }
        // sun disc
        m.color(1f, 0.97f, 0.85f);
        m.sphere(-500, 700, 420, 38, 38, 38, 10, 6);
    }

    static MeshBuilder sky(float[] top, float[] horizon) {
        MeshBuilder m = new MeshBuilder();
        int seg = 24, rings = 8;
        float R = 1400;
        for (int j = 0; j < rings; j++) {
            double p0 = Math.PI / 2 * j / rings - 0.15, p1 = Math.PI / 2 * (j + 1) / rings - 0.15;
            for (int i = 0; i < seg; i++) {
                double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
                double[][] pts = {{a0, p0}, {a1, p0}, {a1, p1}, {a0, p0}, {a1, p1}, {a0, p1}};
                for (double[] p : pts) {
                    float t = (float) Math.max(0, Math.sin(p[1]));
                    t = (float) Math.pow(t, 0.6);
                    m.color(horizon[0] + (top[0] - horizon[0]) * t, horizon[1] + (top[1] - horizon[1]) * t, horizon[2] + (top[2] - horizon[2]) * t);
                    m.v((float) (Math.cos(p[1]) * Math.cos(p[0]) * R), (float) (Math.sin(p[1]) * R), (float) (Math.cos(p[1]) * Math.sin(p[0]) * R), 0, 1, 0, 0, 0);
                }
            }
        }
        return m;
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int w, int h) {
        width = w;
        height = h;
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        long now = System.nanoTime();
        float dt = (now - lastNs) / 1e9f;
        lastNs = now;
        if (dt > 0.25f) dt = 0.25f;
        lastDt = Math.max(0.001f, dt);
        if (!paused) {
            // fixed-size sub steps keep the physics stable at low frame rates
            int steps = Math.max(1, (int) Math.ceil(dt / 0.034f));
            for (int i = 0; i < steps; i++) world.update(dt / steps);
            time += dt;
        }
        frames++;
        fpsT += dt;
        if (fpsT > 5) { frames = 0; fpsT = 0; }
        boolean night = world.night;
        float[] fog = night ? new float[]{0.06f, 0.08f, 0.15f} : new float[]{0.8f, 0.86f, 0.93f};
        GLES20.glViewport(0, 0, width, height);
        GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
        GLES20.glClearColor(fog[0], fog[1], fog[2], 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        Player p = world.player;
        Incident inc = world.incident;
        boolean cockpit = camMode == CAM_COCKPIT && inc == null;
        if (p.moto && !paused) updateLean(p, dt);
        camUp[0] = 0; camUp[1] = 1; camUp[2] = 0;
        if (inc != null) incidentCamera(inc, p, dt); else { incCam = false; updateCamera(p, dt); }
        Matrix.perspectiveM(proj, 0, cockpit ? (p.moto ? 68 : 60) : 58, width / (float) height, cockpit ? 0.08f : 0.6f, 1700f);
        Matrix.setLookAtM(view, 0, camPos[0], camPos[1], camPos[2], camLook[0], camLook[1], camLook[2], camUp[0], camUp[1], camUp[2]);
        buildDynamic(night);
        drawScene(night, fog, !cockpit, false);

        // rear-view mirror
        if (mirrorOn && camMode != CAM_TOP && inc == null) {
            int[] r = mirrorRect(width, height);
            int vy = height - r[1] - r[3];
            GLES20.glViewport(r[0], vy, r[2], r[3]);
            GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
            GLES20.glScissor(r[0], vy, r[2], r[3]);
            GLES20.glClearColor(fog[0], fog[1], fog[2], 1);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            float px = p.x + p.hx * 0.2f, py = p.y + p.hy * 0.2f;
            camPos[0] = px; camPos[1] = 1.25f; camPos[2] = -py;
            camLook[0] = px - p.hx * 30; camLook[1] = 0.9f; camLook[2] = -(py - p.hy * 30);
            Matrix.perspectiveM(proj, 0, 22, r[2] / (float) r[3], 0.5f, 900f);
            Matrix.scaleM(proj, 0, -1, 1, 1);
            Matrix.setLookAtM(view, 0, camPos[0], camPos[1], camPos[2], camLook[0], camLook[1], camLook[2], 0, 1, 0);
            drawScene(night, fog, false, true);
            GLES20.glDisable(GLES20.GL_SCISSOR_TEST);
            GLES20.glViewport(0, 0, width, height);
            camInit = true;
            // restore the main camera for the next frame's smoothing
            restoreCam();
        }
    }

    private final float[] savedPos = new float[3], savedLook = new float[3];

    private void restoreCam() {
        System.arraycopy(savedPos, 0, camPos, 0, 3);
        System.arraycopy(savedLook, 0, camLook, 0, 3);
    }

    private void updateCamera(Player p, float dt) {
        float hx = p.hx, hy = p.hy;
        float tx, ty, tz, lx, ly, lz;
        switch (camMode) {
            case CAM_COCKPIT: {
                if (p.moto) {
                    // helmet camera: the rider's eyes, rolling with the lean of the bike
                    double lr = Math.toRadians(leanDeg);
                    float rx = hy, ry = -hx;      // right of the heading (world)
                    float[] eye = Models.eye(p.model);
                    float hgt = eye[0];
                    float sx = (float) Math.sin(lr) * hgt, up = (float) Math.cos(lr) * hgt;
                    float x = p.x + hx * eye[1] + rx * sx, y = p.y + hy * eye[1] + ry * sx;
                    camPos[0] = x; camPos[1] = up; camPos[2] = -y;
                    camLook[0] = x + hx * 20; camLook[1] = up - 5.2f; camLook[2] = -(y + hy * 20);
                    float s = (float) Math.sin(lr) * 0.85f, c = (float) Math.cos(lr);
                    camUp[0] = rx * s; camUp[1] = c; camUp[2] = -ry * s;
                    camInit = false;
                    saveCam();
                    return;
                }
                float lefx = -hy, lefy = hx;
                float x = p.x + hx * 0.1f + lefx * 0.36f, y = p.y + hy * 0.1f + lefy * 0.36f;
                float eye = 1.2f + (CarSpec.ALL[p.model].height - 1.47f) * 0.75f;
                camPos[0] = x; camPos[1] = eye; camPos[2] = -y;
                camLook[0] = x + hx * 20; camLook[1] = eye - 2.3f; camLook[2] = -(y + hy * 20);
                camInit = false;
                saveCam();
                return;
            }
            case CAM_TOP:
                tx = p.x - hx * 14; ty = 34; tz = -(p.y - hy * 14);
                lx = p.x + hx * 8; ly = 0; lz = -(p.y + hy * 8);
                break;
            default:
                float back = p.moto ? 5.0f : 7.6f;
                tx = p.x - hx * back; ty = p.moto ? 2.5f : 3.1f; tz = -(p.y - hy * back);
                lx = p.x + hx * 5; ly = p.moto ? 1.0f : 1.1f; lz = -(p.y + hy * 5);
                break;
        }
        if (!camInit) {
            camPos[0] = tx; camPos[1] = ty; camPos[2] = tz;
            camInit = true;
        }
        float k = 1 - (float) Math.exp(-dt * 5.5f);
        camPos[0] += (tx - camPos[0]) * k;
        camPos[1] += (ty - camPos[1]) * k;
        camPos[2] += (tz - camPos[2]) * k;
        camLook[0] = lx; camLook[1] = ly; camLook[2] = lz;
        saveCam();
    }

    /** Slow orbit around the accident scene. */
    private void incidentCamera(Incident inc, Player p, float dt) {
        if (!incCam) {
            incCam = true;
            incHx = p.hx;
            incHy = p.hy;
            camInit = false;
        }
        double a = 2.25 + inc.t * 0.035;     // start behind-right of the car, drift slowly
        float bx = -incHx, by = -incHy;
        float ox = (float) (bx * Math.cos(a) - by * Math.sin(a)), oy = (float) (bx * Math.sin(a) + by * Math.cos(a));
        float dist = 14f, hgt = 6.5f;
        float tx = inc.focusX + ox * dist, ty = hgt, tz = -(inc.focusY + oy * dist);
        if (!camInit) { camPos[0] = tx; camPos[1] = ty; camPos[2] = tz; camLook[0] = inc.focusX; camLook[1] = 1f; camLook[2] = -inc.focusY; camInit = true; }
        float k = 1 - (float) Math.exp(-dt * 2.2f);
        camPos[0] += (tx - camPos[0]) * k;
        camPos[1] += (ty - camPos[1]) * k;
        camPos[2] += (tz - camPos[2]) * k;
        camLook[0] += (inc.focusX - camLook[0]) * k;
        camLook[1] = 1f;
        camLook[2] += (-inc.focusY - camLook[2]) * k;
        saveCam();
    }

    private void saveCam() {
        System.arraycopy(camPos, 0, savedPos, 0, 3);
        System.arraycopy(camLook, 0, savedLook, 0, 3);
    }

    private void drawScene(boolean night, float[] fog, boolean drawPlayer, boolean mirror) {
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
        GLES20.glUseProgram(gl.prog);
        GLES20.glUniform1i(gl.uTex, 0);
        float[] L = {-0.42f, 0.82f, 0.38f};
        float l = (float) Math.sqrt(L[0] * L[0] + L[1] * L[1] + L[2] * L[2]);
        GLES20.glUniform3f(gl.uLight, L[0] / l, L[1] / l, L[2] / l);
        if (night) {
            GLES20.glUniform3f(gl.uAmb, 0.2f, 0.22f, 0.32f);
            GLES20.glUniform3f(gl.uSun, 0.12f, 0.12f, 0.18f);
            GLES20.glUniform1f(gl.uFogDen, 0.0032f);
        } else {
            GLES20.glUniform3f(gl.uAmb, 0.5f, 0.52f, 0.58f);
            GLES20.glUniform3f(gl.uSun, 0.62f, 0.58f, 0.5f);
            GLES20.glUniform1f(gl.uFogDen, 0.0016f);
        }
        GLES20.glUniform3f(gl.uFog, fog[0], fog[1], fog[2]);
        GLES20.glUniform3f(gl.uCam, camPos[0], camPos[1], camPos[2]);
        Player p = world.player;
        float head = night && (p.lowBeam || p.highBeam) ? (p.highBeam ? 1.9f : 1.0f) : 0f;
        GLES20.glUniform1f(gl.uHeadOn, head);
        GLES20.glUniform3f(gl.uHeadPos, p.x + p.hx * p.len / 2, 0.7f, -(p.y + p.hy * p.len / 2));
        float dl = p.highBeam ? -0.02f : -0.1f;
        float n = (float) Math.sqrt(1 + dl * dl);
        GLES20.glUniform3f(gl.uHeadDir, p.hx / n, dl / n, -p.hy / n);
        GLES20.glUniform1f(gl.uAlpha, 1f);
        GLES20.glUniform1f(gl.uSpec, 0f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);

        // sky
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, camPos[0], -20, camPos[2]);
        GLES20.glDepthMask(false);
        GLES20.glUniform1f(gl.uFogDen, 0f);
        draw(night ? skyNight : skyDay, model, 1f);
        GLES20.glUniform1f(gl.uFogDen, night ? 0.0032f : 0.0016f);
        GLES20.glDepthMask(true);

        // static town
        Matrix.setIdentityM(model, 0);
        for (int i = 0; i < cityMeshes.size(); i++) {
            Mesh m = cityMeshes.get(i);
            if (m == null) continue;
            float emit = night && i >= facadeFrom ? 0.12f : 0f;
            draw(m, model, emit);
        }
        draw(glowMesh, model, 1f);

        // vehicles
        GLES20.glUniform1f(gl.uSpec, night ? 0.15f : 0.55f);
        for (Vehicle v : world.traffic.cars) drawCar(v);
        if (drawPlayer) drawCar(p);
        Incident inc = world.incident;
        if (inc != null && inc.truckVisible) drawCar(inc.truck);
        if (!drawPlayer && !mirror) drawInterior(p);
        GLES20.glUniform1f(gl.uSpec, 0f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);

        // train
        Traffic tr = world.traffic;
        if (tr.trainActive) {
            Matrix.setIdentityM(model, 0);
            Matrix.translateM(model, 0, tr.trainX, 0, -RoadNetwork.RAIL_Y);
            Matrix.rotateM(model, 0, tr.trainDir > 0 ? 90 : -90, 0, 1, 0);
            draw(trainMesh, model, 0f);
        }

        // pedestrians, barriers
        Matrix.setIdentityM(model, 0);
        draw(dynMesh, model, 0f);

        // transparent: shadows, light pools, lamps
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        for (Vehicle v : world.traffic.cars) drawShadow(v);
        if (p.lift < 0.1f) drawShadow(p);
        if (inc != null && inc.truckVisible) drawShadow(inc.truck);
        if (night) {
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
            Matrix.setIdentityM(model, 0);
            draw(poolMesh, model, 1f);
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        }
        Matrix.setIdentityM(model, 0);
        GLES20.glUniform1f(gl.uFogDen, night ? 0.0012f : 0.001f);
        draw(lampMesh, model, 1f);
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    private void draw(Mesh m, float[] modelM, float emit) {
        Matrix.multiplyMM(mvp, 0, vp, 0, modelM, 0);
        GLES20.glUniformMatrix4fv(gl.uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(gl.uModel, 1, false, modelM, 0);
        GLES20.glUniform1f(gl.uEmit, emit);
        m.draw(gl);
    }

    private boolean visible(float x, float y, float range) {
        float dx = x - camPos[0], dy = -y - camPos[2];
        return dx * dx + dy * dy < range * range;
    }

    private void drawCar(Vehicle v) {
        if (!visible(v.x, v.y, 420)) return;
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, v.x, v.lift, -v.y);
        Matrix.rotateM(model, 0, (float) Math.toDegrees(Math.atan2(v.hx, -v.hy)), 0, 1, 0);
        if (v.pitch != 0) Matrix.rotateM(model, 0, v.pitch, 1, 0, 0);
        if (v.isPlayer && ((Player) v).moto) Matrix.rotateM(model, 0, leanDeg, 0, 0, 1);
        GLES20.glUniform3f(gl.uTint, v.color[0], v.color[1], v.color[2]);
        draw(carMeshes[v.model], model, 0f);
    }

    private void drawMotoView(Player p) {
        float hd = (float) Math.atan2(p.hx, -p.hy);
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, p.x, 0, -p.y);
        Matrix.rotateM(model, 0, (float) Math.toDegrees(hd), 0, 1, 0);
        Matrix.rotateM(model, 0, leanDeg, 0, 0, 1);
        GLES20.glUniform3f(gl.uTint, p.color[0], p.color[1], p.color[2]);
        GLES20.glUniform1f(gl.uSpec, 0.6f);
        draw(interior, model, 0f);
        float[] bm = new float[16];
        System.arraycopy(model, 0, bm, 0, 16);
        Matrix.translateM(bm, 0, 0, Interior.BAR_Y, Interior.BAR_Z);
        Matrix.rotateM(bm, 0, -24, 1, 0, 0);
        Matrix.rotateM(bm, 0, -barDeg, 0, 1, 0);
        Matrix.rotateM(bm, 0, 24, 1, 0, 0);
        Matrix.translateM(bm, 0, 0, -Interior.BAR_Y, -Interior.BAR_Z);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);
        draw(wheelMesh, bm, 0f);
        GLES20.glUniform1f(gl.uSpec, 0f);
    }

    private void drawInterior(Player p) {
        if (p.moto) { drawMotoView(p); return; }
        float hd = (float) Math.atan2(p.hx, -p.hy);
        if (!headingInit) { prevHeading = hd; headingInit = true; }
        float d = hd - prevHeading;
        while (d > Math.PI) d -= 2 * Math.PI;
        while (d < -Math.PI) d += 2 * Math.PI;
        prevHeading = hd;
        float yawRate = d / Math.max(0.001f, lastDt);
        float target = Math.max(-420, Math.min(420, (float) Math.toDegrees(yawRate) * 9f + (p.latTarget - p.lat) * -55f));
        if (Math.abs(p.v) < 0.3f) target = wheelDeg;
        wheelDeg += (target - wheelDeg) * Math.min(1, lastDt * 6);
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, p.x, 0, -p.y);
        Matrix.rotateM(model, 0, (float) Math.toDegrees(hd), 0, 1, 0);
        GLES20.glUniform3f(gl.uTint, p.color[0], p.color[1], p.color[2]);
        GLES20.glUniform1f(gl.uSpec, 0.5f);
        draw(interior, model, 0f);
        GLES20.glUniform1f(gl.uSpec, 0.6f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);
        float[] wm = new float[16];
        System.arraycopy(model, 0, wm, 0, 16);
        Matrix.translateM(wm, 0, Interior.WHEEL_X, Interior.WHEEL_Y, Interior.WHEEL_Z);
        Matrix.rotateM(wm, 0, Interior.WHEEL_TILT, 1, 0, 0);
        Matrix.rotateM(wm, 0, -wheelDeg, 0, 0, 1);
        draw(wheelMesh, wm, 0f);
        // indicator stalk on the left of the column: up = right signal, down = left signal
        float stalkTarget = p.signal == Vehicle.SIG_RIGHT ? 14f : p.signal == Vehicle.SIG_LEFT ? -14f : 0f;
        stalkDeg += (stalkTarget - stalkDeg) * Math.min(1, lastDt * 14);
        float[] sm = new float[16];
        System.arraycopy(model, 0, sm, 0, 16);
        Matrix.translateM(sm, 0, Interior.WHEEL_X + 0.045f, Interior.WHEEL_Y - 0.05f, Interior.WHEEL_Z + 0.07f);
        Matrix.rotateM(sm, 0, Interior.WHEEL_TILT, 1, 0, 0);
        Matrix.rotateM(sm, 0, stalkDeg, 0, 0, 1);
        Matrix.scaleM(sm, 0, 1.35f, 1.3f, 1.3f);
        draw(stalkMesh, sm, 0f);
        GLES20.glUniform1f(gl.uSpec, 0f);
    }

    private void drawShadow(Vehicle v) {
        if (!visible(v.x, v.y, 200)) return;
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, v.x, 0, -v.y);
        Matrix.rotateM(model, 0, (float) Math.toDegrees(Math.atan2(v.hx, -v.hy)), 0, 1, 0);
        Matrix.scaleM(model, 0, v.width * 1.08f, 1, v.len * 1.04f);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);
        draw(shadowMesh, model, 0f);
    }

    // ------------------------------------------------------------------ dynamic batches
    private void buildDynamic(boolean night) {
        lb.clear();
        db.clear();
        float blink = (time * 1.6f) % 1f;
        boolean blinkOn = blink < 0.5f;

        // traffic lights
        for (CityBuilder.Lamp l : city.lamps) {
            if (!visible(l.x, -l.z, 320)) continue;
            Signal sg = l.node.signal;
            int st = sg.state(l.group / 10);
            int k = l.group % 10;
            boolean on = (k == 0 && (st == Signal.RED || st == Signal.RED_AMBER))
                    || (k == 1 && (st == Signal.YELLOW || st == Signal.RED_AMBER))
                    || (k == 2 && st == Signal.GREEN);
            float[] c = k == 0 ? new float[]{1f, 0.12f, 0.08f} : k == 1 ? new float[]{1f, 0.68f, 0.05f} : new float[]{0.15f, 1f, 0.45f};
            if (on) lb.color(c[0], c[1], c[2]);
            else lb.color(c[0] * 0.12f, c[1] * 0.12f, c[2] * 0.12f);
            facingQuad(lb, l.x, l.y, l.z, l.fx, l.fn, 0.2f);
            if (on) {
                lb.color(c[0], c[1], c[2], night ? 0.45f : 0.25f);
                facingQuad(lb, l.x + l.fx * 0.02f, l.y, l.z - l.fn * 0.02f, l.fx, l.fn, night ? 1.2f : 0.6f);
            }
        }
        // level crossing lights
        Traffic tr = world.traffic;
        for (int i = 0; i < city.railLights.size(); i++) {
            float[] r = city.railLights.get(i);
            RoadNetwork.LevelCrossing lc = world.net.rails.get((int) r[5]);
            boolean on = lc.warning && (((int) (time * 2.4f) + i) % 2 == 0);
            lb.color(on ? 1f : 0.2f, on ? 0.1f : 0.03f, on ? 0.05f : 0.03f);
            facingQuad(lb, r[0], r[1], r[2], r[3], r[4], 0.22f);
            if (on) {
                lb.color(1f, 0.1f, 0.05f, 0.4f);
                facingQuad(lb, r[0], r[1], r[2] - r[4] * 0.02f, r[3], r[4], 1.0f);
            }
        }
        // vehicle lights
        for (Vehicle v : tr.cars) vehicleLights(v, night, blinkOn);
        Incident inc = world.incident;
        if (inc == null || world.player.lift < 0.1f) vehicleLights(world.player, night, blinkOn);
        if (inc != null && inc.truckVisible) vehicleLights(inc.truck, night, blinkOn);
        if (inc != null) incidentFigures(inc);

        // pedestrians
        for (Pedestrian ped : tr.peds) {
            if (!visible(ped.x, ped.y, 170)) continue;
            float base = CityBuilder.CURB_H;
            if (ped.state == Pedestrian.CROSS || ped.state == Pedestrian.WAIT) {
                float a = Math.abs(ped.acrossPos());
                if (a < ped.cw.half - 1.1f) base = 0f;
            }
            float hx = (float) Math.cos(ped.heading), hy = (float) Math.sin(ped.heading);
            db.setTransform(ped.x, base, -ped.y, (float) Math.atan2(hx, -hy), 1);
            Models.pedestrian(db, ped.shirt, ped.pants, ped.skin, ped.phase, ped.state == Pedestrian.CROSS || ped.state == Pedestrian.STROLL, ped.child);
        }
        db.resetTransform();
        // barrier arms
        for (CityBuilder.Barrier b : city.barriers) {
            if (!visible(b.px, b.pn, 220)) continue;
            float ang = (1 - b.lc.barrier) * (float) (Math.PI / 2 * 0.95);
            float hx = b.dx * (float) Math.cos(ang), hn = b.dn * (float) Math.cos(ang), hy = (float) Math.sin(ang);
            int segs = 8;
            for (int i = 0; i < segs; i++) {
                float t0 = b.len * i / segs, t1 = b.len * (i + 1) / segs;
                db.color(i % 2 == 0 ? 0.9f : 0.97f, i % 2 == 0 ? 0.1f : 0.97f, i % 2 == 0 ? 0.1f : 0.97f);
                float x0 = b.px + hx * t0, y0 = 1.0f + hy * t0, n0 = b.pn + hn * t0;
                float x1 = b.px + hx * t1, y1 = 1.0f + hy * t1, n1 = b.pn + hn * t1;
                db.quad(x0, y0 - 0.06f, -n0, x1, y1 - 0.06f, -n1, x1, y1 + 0.06f, -n1, x0, y0 + 0.06f, -n0, 0, 0, 1, 1);
                db.quad(x0, y0, -n0 + 0.06f, x1, y1, -n1 + 0.06f, x1, y1, -n1 - 0.06f, x0, y0, -n0 - 0.06f, 0, 0, 1, 1);
            }
        }
        lampMesh.upload(lb);
        dynMesh.upload(db);
    }

    private static final float[] HIVIS = {0.78f, 0.92f, 0.18f}, NAVY = {0.1f, 0.13f, 0.28f};

    /** The learner, the paramedics, the stretcher and the injured pedestrian. */
    private void incidentFigures(Incident inc) {
        if (inc.driverVisible) {
            float hx = (float) Math.cos(inc.driverHeading), hy = (float) Math.sin(inc.driverHeading);
            db.setTransform(inc.driverX, 0, -inc.driverY, (float) Math.atan2(hx, -hy), 1);
            Models.pedestrian(db, new float[]{0.2f, 0.45f, 0.8f}, new float[]{0.2f, 0.22f, 0.3f}, 0, inc.driverPhase, inc.driverMoving, false);
        }
        if (inc.medicsVisible) {
            for (int i = 0; i < 2; i++) {
                float hx = (float) Math.cos(inc.medicHeading[i]), hy = (float) Math.sin(inc.medicHeading[i]);
                db.setTransform(inc.medicX[i], 0, -inc.medicY[i], (float) Math.atan2(hx, -hy), 1);
                Models.pedestrian(db, HIVIS, NAVY, i + 1, inc.medicPhase + i * 3f, inc.medicsMoving, false);
            }
        }
        float sh = (float) Math.atan2(Math.cos(inc.stretcherHeading), -Math.sin(inc.stretcherHeading));
        if (inc.stretcherVisible) {
            db.setTransform(inc.stretcherX, 0, -inc.stretcherY, sh, 1);
            Models.stretcher(db);
        }
        if (inc.victimVisible && inc.victim != null) {
            Pedestrian v = inc.victim;
            boolean onS = inc.onStretcher() && inc.stretcherVisible;
            float vh = onS ? sh : (float) Math.atan2(Math.cos(inc.victimHeading), -Math.sin(inc.victimHeading));
            db.setTransform(inc.victimX, onS ? 0.64f : 0.02f, -inc.victimY, vh, v.child ? 0.7f : 1f);
            Models.lyingPerson(db, v.shirt, v.pants, v.skin);
        }
        db.resetTransform();
    }

    /** Vertical quad at GL (x,y,z) facing world direction (fx, fn). */
    private static void facingQuad(MeshBuilder m, float x, float y, float z, float fx, float fn, float s) {
        float rx = -fn, rz = -fx;   // right vector in GL (x, z): world right (-fn, fx) -> GL (-fn, -fx)
        float h = s / 2;
        m.quad(x - rx * h, y - h, z - rz * h, x + rx * h, y - h, z + rz * h, x + rx * h, y + h, z + rz * h, x - rx * h, y + h, z - rz * h, 0, 0, 1, 1);
    }

    private void vehicleLights(Vehicle v, boolean night, boolean blinkOn) {
        if (!visible(v.x, v.y, 300)) return;
        CarSpec s = CarSpec.ALL[v.model];
        float hx = v.hx, hy = v.hy, lx = -hy, ly = hx;   // forward and left (world)
        float hw = v.width / 2, L = v.len / 2;
        float belt = s.height > 1.75f ? 1.0f : (v.model == CarSpec.SUV ? 1.08f : 0.95f);
        float ly0 = v.model == CarSpec.BUS ? 0.68f : v.model == CarSpec.TRUCK ? 0.77f : belt - 0.32f;
        boolean player = v == world.player;
        boolean lights = night && (!player || world.player.lowBeam || world.player.highBeam);
        // headlights
        for (int side = -1; side <= 1; side += 2) {
            float ox = hw - 0.3f;
            float wx = v.x + hx * (L + 0.04f) + lx * ox * side, wy = v.y + hy * (L + 0.04f) + ly * ox * side;
            if (lights) {
                lb.color(1f, 0.97f, 0.85f);
                facingQuad(lb, wx, ly0, -wy, hx, hy, 0.26f);
                lb.color(1f, 0.95f, 0.8f, 0.35f);
                facingQuad(lb, wx + hx * 0.05f, ly0, -(wy + hy * 0.05f), hx, hy, player && world.player.highBeam ? 1.6f : 1.0f);
            }
            // tail / brake
            float tx = v.x - hx * (L + 0.04f) + lx * (hw - 0.22f) * side, ty = v.y - hy * (L + 0.04f) + ly * (hw - 0.22f) * side;
            boolean brake = v.braking && Math.abs(v.v) < 30;
            if (brake || night) {
                float k = brake ? 1f : 0.55f;
                lb.color(k, 0.05f, 0.04f);
                facingQuad(lb, tx, ly0 + 0.04f, -ty, -hx, -hy, 0.24f);
                lb.color(1f, 0.05f, 0.04f, brake ? 0.45f : 0.25f);
                facingQuad(lb, tx - hx * 0.05f, ly0 + 0.04f, -(ty - hy * 0.05f), -hx, -hy, brake ? 0.9f : 0.6f);
            }
            // reverse light
            if (player && world.player.inReverse()) {
                lb.color(1, 1, 1);
                facingQuad(lb, tx + lx * -0.2f * side, ly0 - 0.08f, -(ty + ly * -0.2f * side), -hx, -hy, 0.14f);
            }
            // indicators
            boolean ind = v.signal == Vehicle.SIG_HAZARD || (side > 0 && v.signal == Vehicle.SIG_LEFT) || (side < 0 && v.signal == Vehicle.SIG_RIGHT);
            if (ind && blinkOn) {
                float ix = v.x + hx * (L + 0.05f) + lx * (hw - 0.05f) * side, iy = v.y + hy * (L + 0.05f) + ly * (hw - 0.05f) * side;
                lb.color(1f, 0.55f, 0.02f);
                facingQuad(lb, ix, ly0 + 0.1f, -iy, hx, hy, 0.2f);
                lb.color(1f, 0.55f, 0.02f, 0.4f);
                facingQuad(lb, ix, ly0 + 0.1f, -iy, hx, hy, 0.7f);
                float jx = v.x - hx * (L + 0.05f) + lx * (hw - 0.05f) * side, jy = v.y - hy * (L + 0.05f) + ly * (hw - 0.05f) * side;
                lb.color(1f, 0.55f, 0.02f);
                facingQuad(lb, jx, ly0 + 0.18f, -jy, -hx, -hy, 0.2f);
                lb.color(1f, 0.55f, 0.02f, 0.4f);
                facingQuad(lb, jx, ly0 + 0.18f, -jy, -hx, -hy, 0.7f);
                // side repeater
                float sx = v.x + hx * (L - 0.9f) + lx * (hw + 0.02f) * side, sy = v.y + hy * (L - 0.9f) + ly * (hw + 0.02f) * side;
                lb.color(1f, 0.55f, 0.02f);
                facingQuad(lb, sx, ly0 + 0.2f, -sy, lx * side, ly * side, 0.12f);
            }
        }
        if (v.model == CarSpec.TOW) {
            boolean ph = ((int) (time * 5)) % 2 == 0;
            float zc = L - 1.05f - 0.2f;
            for (int side = -1; side <= 1; side += 2) {
                boolean on = (side < 0) == ph;
                float bx = v.x + hx * zc + lx * 0.45f * side, by = v.y + hy * zc + ly * 0.45f * side;
                lb.color(on ? 1f : 0.35f, on ? 0.55f : 0.18f, 0.02f);
                lb.box(bx, s.height - 0.24f, -by, 0.5f, 0.16f, 0.26f, false);
                if (on) {
                    lb.color(1f, 0.55f, 0.02f, 0.4f);
                    facingQuad(lb, bx, s.height - 0.1f, -by, hx, hy, 0.75f);
                    facingQuad(lb, bx, s.height - 0.1f, -by, -hx, -hy, 0.75f);
                }
            }
        }
        if (v.emergency) {
            boolean ph = ((int) (time * 6)) % 2 == 0;
            float rx = v.x + hx * (L - 1.5f), ry = v.y + hy * (L - 1.5f);
            for (int side = -1; side <= 1; side += 2) {
                boolean red = (side < 0) == ph;
                float bx = rx + lx * 0.45f * side, by = ry + ly * 0.45f * side;
                lb.color(red ? 1f : 0.1f, red ? 0.1f : 0.3f, red ? 0.1f : 1f);
                lb.box(bx, s.height + 0.02f, -by, 0.45f, 0.14f, 0.28f, false);
                lb.color(red ? 1f : 0.1f, red ? 0.1f : 0.3f, red ? 0.1f : 1f, 0.35f);
                facingQuad(lb, bx, s.height + 0.15f, -by, hx, hy, 1.1f);
                facingQuad(lb, bx, s.height + 0.15f, -by, -hx, -hy, 1.1f);
            }
        }
    }
}
