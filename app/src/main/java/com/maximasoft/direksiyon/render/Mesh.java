package com.maximasoft.direksiyon.render;

import android.opengl.GLES20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** A VBO of triangles (GL_TRIANGLES, interleaved layout of {@link Gl}). */
public final class Mesh {
    public int vbo, count, tex;
    private FloatBuffer dyn;
    private int dynCap;

    public static Mesh of(MeshBuilder b, int tex) {
        Mesh m = new Mesh();
        m.tex = tex;
        int[] id = new int[1];
        GLES20.glGenBuffers(1, id, 0);
        m.vbo = id[0];
        m.count = b.vertexCount();
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, m.vbo);
        FloatBuffer fb = Gl.fb(b.data, b.size);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, b.size * 4, fb, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        return m;
    }

    /** Dynamic mesh re-filled every frame. */
    public static Mesh dynamic(int tex) {
        Mesh m = new Mesh();
        m.tex = tex;
        int[] id = new int[1];
        GLES20.glGenBuffers(1, id, 0);
        m.vbo = id[0];
        return m;
    }

    public void upload(MeshBuilder b) {
        count = b.vertexCount();
        if (count == 0) return;
        if (dyn == null || dynCap < b.size) {
            dynCap = Math.max(b.size, dynCap * 2);
            dyn = ByteBuffer.allocateDirect(dynCap * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        dyn.clear();
        dyn.put(b.data, 0, b.size).position(0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, b.size * 4, dyn, GLES20.GL_DYNAMIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }

    public void draw(Gl g) {
        if (count == 0) return;
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vbo);
        GLES20.glEnableVertexAttribArray(g.aPos);
        GLES20.glVertexAttribPointer(g.aPos, 3, GLES20.GL_FLOAT, false, Gl.STRIDE, 0);
        GLES20.glEnableVertexAttribArray(g.aNor);
        GLES20.glVertexAttribPointer(g.aNor, 3, GLES20.GL_FLOAT, false, Gl.STRIDE, 12);
        GLES20.glEnableVertexAttribArray(g.aCol);
        GLES20.glVertexAttribPointer(g.aCol, 4, GLES20.GL_FLOAT, false, Gl.STRIDE, 24);
        GLES20.glEnableVertexAttribArray(g.aUV);
        GLES20.glVertexAttribPointer(g.aUV, 2, GLES20.GL_FLOAT, false, Gl.STRIDE, 40);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }
}
