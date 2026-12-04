package com.maximasoft.direksiyon.render;

import android.opengl.GLES20;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Shader program + small GL helpers. Vertex layout: pos3 nor3 col4 uv2 (12 floats). */
public final class Gl {
    public static final int STRIDE = 12 * 4;

    static final String VS =
            "uniform mat4 uMVP; uniform mat4 uModel; uniform vec3 uTint;\n" +
            "attribute vec3 aPos; attribute vec3 aNor; attribute vec4 aCol; attribute vec2 aUV;\n" +
            "varying vec4 vCol; varying vec2 vUV; varying vec3 vN; varying vec3 vW;\n" +
            "void main(){\n" +
            "  vec4 w = uModel * vec4(aPos,1.0);\n" +
            "  vW = w.xyz;\n" +
            "  vN = mat3(uModel) * aNor;\n" +
            "  float isT = step(0.99, aCol.r) * step(aCol.g, 0.01) * step(0.99, aCol.b);\n" +
            "  vCol = vec4(mix(aCol.rgb, uTint, isT), aCol.a);\n" +
            "  vUV = aUV;\n" +
            "  gl_Position = uMVP * vec4(aPos,1.0);\n" +
            "}\n";

    static final String FS =
            "#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif\n" +
            "uniform sampler2D uTex; uniform vec3 uLight; uniform vec3 uAmb; uniform vec3 uSun; uniform vec3 uFog;\n" +
            "uniform float uFogDen; uniform vec3 uCam; uniform float uEmit; uniform float uSpec;\n" +
            "uniform vec3 uHeadPos; uniform vec3 uHeadDir; uniform float uHeadOn; uniform float uAlpha;\n" +
            "varying vec4 vCol; varying vec2 vUV; varying vec3 vN; varying vec3 vW;\n" +
            "void main(){\n" +
            "  vec4 t = texture2D(uTex, vUV);\n" +
            "  vec3 n = normalize(vN);\n" +
            "  vec3 V = normalize(uCam - vW);\n" +
            "  if (dot(n, V) < 0.0) n = -n;\n" +
            "  float d = max(dot(n, uLight), 0.0);\n" +
            "  vec3 lit = uAmb + uSun * d;\n" +
            "  if (uHeadOn > 0.0) {\n" +
            "    vec3 L = vW - uHeadPos; float dist = length(L); vec3 Ld = L / max(dist, 0.001);\n" +
            "    float spot = smoothstep(0.86, 0.97, dot(Ld, uHeadDir));\n" +
            "    float att = clamp(uHeadOn * 9.0 / (1.0 + dist * dist * 0.012), 0.0, 1.6);\n" +
            "    lit += vec3(1.0, 0.95, 0.82) * spot * att * (0.35 + 0.65 * max(dot(n, -Ld), 0.0));\n" +
            "  }\n" +
            "  vec3 c = t.rgb * vCol.rgb * mix(lit, vec3(1.0), uEmit);\n" +
            "  if (uSpec > 0.0) {\n" +
            "    vec3 h = normalize(uLight + V); c += uSun * pow(max(dot(n, h), 0.0), 48.0) * uSpec * 1.3;\n" +
            "    float fr = pow(1.0 - max(dot(n, V), 0.0), 3.0);\n" +
            "    vec3 env = mix(uFog * 0.9, vec3(0.55, 0.68, 0.85) * (uAmb.b + uSun.b), clamp(n.y * 0.5 + 0.5, 0.0, 1.0));\n" +
            "    c = mix(c, env, fr * 0.55 * uSpec);\n" +
            "  }\n" +
            "  float f = 1.0 - exp(-uFogDen * length(vW - uCam));\n" +
            "  c = mix(c, uFog, clamp(f, 0.0, 1.0));\n" +
            "  float al = t.a * vCol.a * uAlpha;\n" +
            "  if (al < 0.03) discard;\n" +
            "  gl_FragColor = vec4(c, al);\n" +
            "}\n";

    public int prog, aPos, aNor, aCol, aUV;
    public int uMVP, uModel, uTint, uTex, uLight, uAmb, uSun, uFog, uFogDen, uCam, uEmit, uSpec, uHeadPos, uHeadDir, uHeadOn, uAlpha;

    public void init() {
        int vs = compile(GLES20.GL_VERTEX_SHADER, VS);
        int fs = compile(GLES20.GL_FRAGMENT_SHADER, FS);
        prog = GLES20.glCreateProgram();
        GLES20.glAttachShader(prog, vs);
        GLES20.glAttachShader(prog, fs);
        GLES20.glLinkProgram(prog);
        aPos = GLES20.glGetAttribLocation(prog, "aPos");
        aNor = GLES20.glGetAttribLocation(prog, "aNor");
        aCol = GLES20.glGetAttribLocation(prog, "aCol");
        aUV = GLES20.glGetAttribLocation(prog, "aUV");
        uMVP = u("uMVP"); uModel = u("uModel"); uTint = u("uTint"); uTex = u("uTex");
        uLight = u("uLight"); uAmb = u("uAmb"); uSun = u("uSun"); uFog = u("uFog"); uFogDen = u("uFogDen");
        uCam = u("uCam"); uEmit = u("uEmit"); uSpec = u("uSpec"); uHeadPos = u("uHeadPos"); uHeadDir = u("uHeadDir");
        uHeadOn = u("uHeadOn"); uAlpha = u("uAlpha");
    }

    private int u(String n) { return GLES20.glGetUniformLocation(prog, n); }

    private static int compile(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new RuntimeException("shader: " + GLES20.glGetShaderInfoLog(s));
        return s;
    }

    public static FloatBuffer fb(float[] d, int n) {
        FloatBuffer b = ByteBuffer.allocateDirect(n * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        b.put(d, 0, n).position(0);
        return b;
    }
}
