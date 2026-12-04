package com.maximasoft.direksiyon.render;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import com.maximasoft.direksiyon.engine.CarSpec;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Rotating 3D preview of the selected car on a turntable. */
public final class ShowroomRenderer implements GLSurfaceView.Renderer {
    public volatile int model = CarSpec.HATCH;
    public volatile float[] color = CarSpec.PLAYER_COLORS[0];
    private final Gl gl = new Gl();
    private final Textures tex = new Textures();
    private final Mesh[] cars = new Mesh[CarSpec.PLAYABLE];
    private Mesh floor, shadow;
    private final float[] proj = new float[16], view = new float[16], vp = new float[16], m = new float[16], mvp = new float[16];
    private float angle;
    private long last;
    private int w = 1, h = 1;

    @Override
    public void onSurfaceCreated(GL10 g, EGLConfig c) {
        gl.init();
        tex.init();
        for (int i = 0; i < cars.length; i++) cars[i] = Mesh.of(Models.car(i), tex.signs);
        MeshBuilder f = new MeshBuilder();
        Models.white(f);
        int seg = 48;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            f.color(0.2f, 0.23f, 0.27f);
            f.tri(0, 0, 0, (float) Math.cos(a0) * 4.2f, 0, (float) Math.sin(a0) * 4.2f, (float) Math.cos(a1) * 4.2f, 0, (float) Math.sin(a1) * 4.2f, 0, 0, 0, 0, 0, 0);
            f.color(0.75f, 0.1f, 0.1f);
            f.quad((float) Math.cos(a0) * 4.2f, -0.25f, (float) Math.sin(a0) * 4.2f, (float) Math.cos(a1) * 4.2f, -0.25f, (float) Math.sin(a1) * 4.2f,
                    (float) Math.cos(a1) * 4.2f, 0, (float) Math.sin(a1) * 4.2f, (float) Math.cos(a0) * 4.2f, 0, (float) Math.sin(a0) * 4.2f, 0, 0, 1, 1);
        }
        floor = Mesh.of(f, tex.signs);
        shadow = Mesh.of(Models.shadow(), tex.signs);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        last = System.nanoTime();
    }

    @Override
    public void onSurfaceChanged(GL10 g, int width, int height) { w = width; h = height; }

    @Override
    public void onDrawFrame(GL10 g) {
        long now = System.nanoTime();
        angle += (now - last) / 1e9f * 25f;
        last = now;
        GLES20.glViewport(0, 0, w, h);
        GLES20.glClearColor(0.07f, 0.13f, 0.18f, 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        Matrix.perspectiveM(proj, 0, 34, w / (float) h, 0.3f, 100);
        Matrix.setLookAtM(view, 0, 0, 3.2f, 9.5f, 0, 0.7f, 0, 0, 1, 0);
        Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
        GLES20.glUseProgram(gl.prog);
        GLES20.glUniform1i(gl.uTex, 0);
        GLES20.glUniform3f(gl.uLight, -0.4f, 0.8f, 0.45f);
        GLES20.glUniform3f(gl.uAmb, 0.45f, 0.47f, 0.52f);
        GLES20.glUniform3f(gl.uSun, 0.7f, 0.66f, 0.6f);
        GLES20.glUniform3f(gl.uFog, 0.07f, 0.13f, 0.18f);
        GLES20.glUniform1f(gl.uFogDen, 0f);
        GLES20.glUniform3f(gl.uCam, 0, 3.2f, 9.5f);
        GLES20.glUniform1f(gl.uHeadOn, 0);
        GLES20.glUniform1f(gl.uAlpha, 1);
        GLES20.glUniform1f(gl.uEmit, 0);
        Matrix.setIdentityM(m, 0);
        Matrix.rotateM(m, 0, angle, 0, 1, 0);
        GLES20.glUniform3f(gl.uTint, 1, 1, 1);
        GLES20.glUniform1f(gl.uSpec, 0);
        draw(floor);
        float[] c = color;
        GLES20.glUniform3f(gl.uTint, c[0], c[1], c[2]);
        GLES20.glUniform1f(gl.uSpec, 0.7f);
        draw(cars[Math.max(0, Math.min(cars.length - 1, model))]);
    }

    private void draw(Mesh mesh) {
        Matrix.multiplyMM(mvp, 0, vp, 0, m, 0);
        GLES20.glUniformMatrix4fv(gl.uMVP, 1, false, mvp, 0);
        GLES20.glUniformMatrix4fv(gl.uModel, 1, false, m, 0);
        mesh.draw(gl);
    }
}
