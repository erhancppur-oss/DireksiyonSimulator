package com.maximasoft.direksiyon.render;

/**
 * Accumulates triangles in GL space (x = east, y = up, z = -north).
 * A simple transform (rotation about Y + translation + uniform scale) can be set for model building.
 */
public final class MeshBuilder {
    public float[] data = new float[12 * 1024];
    public int size;
    private float r = 1, g = 1, b = 1, a = 1;
    private float tx, ty, tz, cs = 1, sn = 0, sc = 1;

    public int vertexCount() { return size / 12; }
    public void clear() { size = 0; }

    public MeshBuilder color(float r, float g, float b) { this.r = r; this.g = g; this.b = b; this.a = 1; return this; }
    public MeshBuilder color(float[] c) { return color(c[0], c[1], c[2]); }
    public MeshBuilder color(float r, float g, float b, float a) { this.r = r; this.g = g; this.b = b; this.a = a; return this; }
    /** Magenta = replaced by the per-draw tint (car paint). */
    public MeshBuilder tint() { return color(1, 0, 1); }

    public void setTransform(float x, float y, float z, float rotY, float scale) {
        tx = x; ty = y; tz = z;
        cs = (float) Math.cos(rotY);
        sn = (float) Math.sin(rotY);
        sc = scale;
    }

    public void resetTransform() { setTransform(0, 0, 0, 0, 1); }

    private void ensure(int n) {
        if (size + n > data.length) {
            float[] d = new float[Math.max(data.length * 2, size + n)];
            System.arraycopy(data, 0, d, 0, size);
            data = d;
        }
    }

    public void v(float x, float y, float z, float nx, float ny, float nz, float u, float w) {
        ensure(12);
        float[] d = data;
        int i = size;
        // rotate about Y: x' = x cos + z sin, z' = -x sin + z cos
        float X = (x * cs + z * sn) * sc + tx, Z = (-x * sn + z * cs) * sc + tz, Y = y * sc + ty;
        float NX = nx * cs + nz * sn, NZ = -nx * sn + nz * cs;
        d[i] = X; d[i + 1] = Y; d[i + 2] = Z;
        d[i + 3] = NX; d[i + 4] = ny; d[i + 5] = NZ;
        d[i + 6] = r; d[i + 7] = g; d[i + 8] = b; d[i + 9] = a;
        d[i + 10] = uvU0 + u * uvSU; d[i + 11] = uvV0 + w * uvSV;
        size = i + 12;
    }

    private float uvU0 = 0, uvV0 = 0, uvSU = 1, uvSV = 1;

    /** Maps the primitives' 0..1 UVs into a sub-rectangle (texture atlases). */
    public void uvRect(float u0, float v0, float u1, float v1) { uvU0 = u0; uvV0 = v0; uvSU = u1 - u0; uvSV = v1 - v0; }

    /** All following vertices sample one texel. */
    public void uvPoint(float u, float v) { uvU0 = u; uvV0 = v; uvSU = 0; uvSV = 0; }

    public void uvReset() { uvU0 = 0; uvV0 = 0; uvSU = 1; uvSV = 1; }

    public void tri(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz,
                    float au, float av, float bu, float bv, float cu, float cv) {
        float ux = bx - ax, uy = by - ay, uz = bz - az, vx = cx - ax, vy = cy - ay, vz = cz - az;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1e-9f) { nx = 0; ny = 1; nz = 0; } else { nx /= l; ny /= l; nz /= l; }
        v(ax, ay, az, nx, ny, nz, au, av);
        v(bx, by, bz, nx, ny, nz, bu, bv);
        v(cx, cy, cz, nx, ny, nz, cu, cv);
    }

    /** Quad a-b-c-d (any winding), uv a=(u0,v0) b=(u1,v0) c=(u1,v1) d=(u0,v1). */
    public void quad(float ax, float ay, float az, float bx, float by, float bz,
                     float cx, float cy, float cz, float dx, float dy, float dz,
                     float u0, float v0, float u1, float v1) {
        tri(ax, ay, az, bx, by, bz, cx, cy, cz, u0, v0, u1, v0, u1, v1);
        tri(ax, ay, az, cx, cy, cz, dx, dy, dz, u0, v0, u1, v1, u0, v1);
    }

    /** Flat horizontal quad from world 2D points (x, north) at height y. */
    public void ground(float x0, float n0, float x1, float n1, float x2, float n2, float x3, float n3, float y,
                       float u0, float v0, float u1, float v1) {
        quad(x0, y, -n0, x1, y, -n1, x2, y, -n2, x3, y, -n3, u0, v0, u1, v1);
    }

    /** Horizontal rectangle given by a centre line from (x0,n0) to (x1,n1) and a half width. UV tiles per metre / tile. */
    public void strip(float x0, float n0, float x1, float n1, float hw, float y, float tile) {
        float dx = x1 - x0, dn = n1 - n0;
        float l = (float) Math.hypot(dx, dn);
        if (l < 1e-4f) return;
        float rx = dn / l * hw, rn = -dx / l * hw;   // right normal
        float uw = hw * 2 / tile, ul = l / tile;
        ground(x0 - rx, n0 - rn, x0 + rx, n0 + rn, x1 + rx, n1 + rn, x1 - rx, n1 - rn, y, 0, 0, uw, ul);
    }

    /** Axis-aligned (in the local transform) box centred at (cx, y0..y0+h, cz). Top/bottom optional. */
    public void box(float cx, float y0, float cz, float sx, float h, float sz, boolean bottom) {
        float x0 = cx - sx / 2, x1 = cx + sx / 2, z0 = cz - sz / 2, z1 = cz + sz / 2, y1 = y0 + h;
        quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, 1);
        quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, 1, 1);
        quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 0, 0, 1, 1);
        quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, 0, 0, 1, 1);
        quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 0, 1, 1);
        if (bottom) quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, 0, 1, 1);
    }

    /** Vertical cylinder. */
    public void cylinder(float cx, float y0, float cz, float r0, float r1, float h, int seg, boolean caps) {
        float y1 = y0 + h;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float u0 = i / (float) seg, u1 = (i + 1) / (float) seg;
            // smooth normals
            v(cx + c0 * r0, y0, cz + s0 * r0, c0, 0, s0, u0, 0);
            v(cx + c1 * r0, y0, cz + s1 * r0, c1, 0, s1, u1, 0);
            v(cx + c1 * r1, y1, cz + s1 * r1, c1, 0, s1, u1, 1);
            v(cx + c0 * r0, y0, cz + s0 * r0, c0, 0, s0, u0, 0);
            v(cx + c1 * r1, y1, cz + s1 * r1, c1, 0, s1, u1, 1);
            v(cx + c0 * r1, y1, cz + s0 * r1, c0, 0, s0, u0, 1);
            if (caps && r1 > 0) {
                v(cx, y1, cz, 0, 1, 0, 0.5f, 0.5f);
                v(cx + c0 * r1, y1, cz + s0 * r1, 0, 1, 0, 0.5f, 0.5f);
                v(cx + c1 * r1, y1, cz + s1 * r1, 0, 1, 0, 0.5f, 0.5f);
            }
        }
    }

    /** Cylinder lying along the local X axis (wheels). */
    public void wheel(float cx, float cy, float cz, float rad, float w, int seg) {
        float x0 = cx - w / 2, x1 = cx + w / 2;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            v(x0, cy + c0 * rad, cz + s0 * rad, 0, c0, s0, 0, 0);
            v(x1, cy + c0 * rad, cz + s0 * rad, 0, c0, s0, 1, 0);
            v(x1, cy + c1 * rad, cz + s1 * rad, 0, c1, s1, 1, 1);
            v(x0, cy + c0 * rad, cz + s0 * rad, 0, c0, s0, 0, 0);
            v(x1, cy + c1 * rad, cz + s1 * rad, 0, c1, s1, 1, 1);
            v(x0, cy + c1 * rad, cz + s1 * rad, 0, c1, s1, 0, 1);
            for (int side = 0; side < 2; side++) {
                float x = side == 0 ? x0 : x1, nx = side == 0 ? -1 : 1;
                v(x, cy, cz, nx, 0, 0, 0.5f, 0.5f);
                v(x, cy + c0 * rad, cz + s0 * rad, nx, 0, 0, 0.5f, 0.5f);
                v(x, cy + c1 * rad, cz + s1 * rad, nx, 0, 0, 0.5f, 0.5f);
            }
        }
    }

    public void sphere(float cx, float cy, float cz, float rx, float ry, float rz, int seg, int rings) {
        for (int j = 0; j < rings; j++) {
            double p0 = Math.PI * j / rings - Math.PI / 2, p1 = Math.PI * (j + 1) / rings - Math.PI / 2;
            for (int i = 0; i < seg; i++) {
                double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
                float[][] pts = {
                        sp(a0, p0), sp(a1, p0), sp(a1, p1), sp(a0, p1)};
                int[] order = {0, 1, 2, 0, 2, 3};
                for (int k : order) {
                    float[] q = pts[k];
                    v(cx + q[0] * rx, cy + q[1] * ry, cz + q[2] * rz, q[0], q[1], q[2], 0.5f, 0.5f);
                }
            }
        }
    }

    private static float[] sp(double a, double p) {
        return new float[]{(float) (Math.cos(p) * Math.cos(a)), (float) Math.sin(p), (float) (Math.cos(p) * Math.sin(a))};
    }

    /** Extrudes a side profile (z,y pairs, convex, in order) along X between -hw..+hw; hwTop used above yBelt. */
    public void profile(float[] zy, float hw, float hwTop, float yBelt) {
        int n = zy.length / 2;
        // sides (fan)
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i < n - 1; i++) {
                float h0 = zy[1] > yBelt ? hwTop : hw, h1 = zy[i * 2 + 1] > yBelt ? hwTop : hw, h2 = zy[i * 2 + 3] > yBelt ? hwTop : hw;
                tri(side * h0, zy[1], zy[0], side * h1, zy[i * 2 + 1], zy[i * 2], side * h2, zy[i * 2 + 3], zy[i * 2 + 2], 0, 0, 0, 0, 0, 0);
            }
        }
        // perimeter
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float za = zy[i * 2], ya = zy[i * 2 + 1], zb = zy[j * 2], yb = zy[j * 2 + 1];
            float ha = ya > yBelt ? hwTop : hw, hb = yb > yBelt ? hwTop : hw;
            quad(-ha, ya, za, ha, ya, za, hb, yb, zb, -hb, yb, zb, 0, 0, 1, 1);
        }
    }
}
