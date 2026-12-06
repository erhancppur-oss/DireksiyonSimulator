package com.maximasoft.direksiyon.engine;

/**
 * Scripted scenes after serious accidents:
 * TOW – after too many crashes the learner gets out and a tow truck loads the car and takes it away;
 * AMBULANCE – after hitting a pedestrian an ambulance comes, the paramedics carry the injured person away.
 * The scripted vehicles are not part of the AI traffic; the renderer draws them from this object.
 */
public final class Incident {
    public static final int TOW = 1, AMBULANCE = 2;

    public final int type;
    public float t;
    public boolean done;

    /** Tow truck or ambulance (pose only). */
    public final Vehicle truck = new Vehicle();
    public boolean truckVisible;

    /** The learner walking out of the car. */
    public float driverX, driverY, driverHeading, driverPhase;
    public boolean driverVisible, driverMoving;

    /** Paramedics (ambulance scene) and the stretcher. */
    public final float[] medicX = new float[2], medicY = new float[2], medicHeading = new float[2];
    public boolean medicsVisible, medicsMoving, stretcherVisible;
    public float stretcherX, stretcherY, stretcherHeading;
    public float medicPhase;

    /** The injured pedestrian lying on the road. */
    public Pedestrian victim;
    public boolean victimVisible;
    public float victimX, victimY, victimHeading;

    /** Camera focus point. */
    public float focusX, focusY;

    // ---- reference frame (the stopped player car) ----
    private final Path path;
    private final float s0, lat0, carLen, carHw;
    private final float fx, fy;          // forward
    private final float px0, py0;        // car centre
    private float prevTx, prevTy;
    private final float[] tmp = new float[4];

    Incident(int type, Player p) {
        this.type = type;
        path = p.path;
        s0 = p.s;
        lat0 = p.lat;
        carLen = p.len;
        carHw = p.width / 2;
        fx = p.hx;
        fy = p.hy;
        px0 = p.x;
        py0 = p.y;
        CarSpec spec = CarSpec.ALL[type == TOW ? CarSpec.TOW : CarSpec.AMBULANCE];
        truck.model = spec.id;
        truck.len = spec.len;
        truck.width = spec.width;
        truck.color = spec.fixedColor;
        truck.emergency = type == AMBULANCE;
        truck.signal = type == TOW ? Vehicle.SIG_HAZARD : Vehicle.SIG_NONE;
        // the driver stands at the driver's door (left side)
        float lx = -fy, ly = fx;
        driverX = px0 + lx * (carHw + 0.35f) + fx * 0.3f;
        driverY = py0 + ly * (carHw + 0.35f) + fy * 0.3f;
        driverHeading = (float) Math.atan2(ly, lx);
        focusX = px0;
        focusY = py0;
    }

    void setVictim(Pedestrian ped) {
        victim = ped;
        victimVisible = true;
        float d = carLen / 2 + 1.6f;
        victimX = px0 + fx * d;
        victimY = py0 + fy * d;
        victimHeading = (float) Math.atan2(fy, fx) + 1.3f;
    }

    /** World position at distance s along the player's path (extrapolated past its ends) and lateral offset. */
    private void at(float s, float lat, float[] out) {
        path.sample(s, tmp);
        float rx = tmp[3], ry = -tmp[2];
        out[0] = tmp[0] + rx * lat;
        out[1] = tmp[1] + ry * lat;
        out[2] = tmp[2];
        out[3] = tmp[3];
    }

    private static float smooth(float x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    private static float seg(float t, float a, float b) { return (t - a) / (b - a); }

    /** Places the scripted truck; moving tells whether it drives (for the heading). */
    private void placeTruck(float s, float lat, boolean reversing) {
        float[] q = new float[4];
        at(s, lat, q);
        float dx = q[0] - truck.x, dy = q[1] - truck.y;
        if (!truckVisible) { dx = q[2]; dy = q[3]; }
        if (reversing) { dx = -dx; dy = -dy; }
        float l = (float) Math.hypot(dx, dy);
        truck.x = q[0];
        truck.y = q[1];
        if (l > 0.01f) {
            float k = truckVisible ? 0.25f : 1f;
            float hx = truck.hx + (dx / l - truck.hx) * k, hy = truck.hy + (dy / l - truck.hy) * k;
            float n = (float) Math.hypot(hx, hy);
            if (n > 1e-3f) { truck.hx = hx / n; truck.hy = hy / n; }
        } else if (!truckVisible) { truck.hx = q[2]; truck.hy = q[3]; }
        truck.heading = (float) Math.atan2(truck.hy, truck.hx);
        truckVisible = true;
    }

    private void walk(float[] from, float[] to, float k) {
        k = Math.max(0, Math.min(1, k));
        driverX = from[0] + (to[0] - from[0]) * k;
        driverY = from[1] + (to[1] - from[1]) * k;
        if (k < 1) driverHeading = (float) Math.atan2(to[1] - from[1], to[0] - from[0]);
    }

    /** Local point around the car: forward / right offsets. */
    private float[] local(float fwd, float right) {
        float rx = fy, ry = -fx;
        return new float[]{px0 + fx * fwd + rx * right, py0 + fy * fwd + ry * right};
    }

    void update(float dt, Player p) {
        t += dt;
        driverPhase += dt * 7f;
        medicPhase += dt * 7f;
        p.v = 0;
        p.signal = Vehicle.SIG_HAZARD;
        if (type == TOW) updateTow(p); else updateAmbulance(p);
    }

    // ---------------------------------------------------------------- tow truck
    private void updateTow(Player p) {
        // the learner gets out and walks to the pavement on the right
        float[] w0 = local(0.3f, -(carHw + 0.35f)), w1 = local(carLen / 2 + 1.3f, -(carHw + 0.9f)),
                w2 = local(carLen / 2 + 1.3f, carHw + 1.4f), w3 = local(carLen / 2 - 0.5f, 3.6f - lat0);
        if (t > 1.2f) {
            driverVisible = true;
            float wt = t - 1.4f;
            driverMoving = wt > 0 && wt < 6.5f;
            if (wt < 1.6f) walk(w0, w1, wt / 1.6f);
            else if (wt < 4.4f) walk(w1, w2, (wt - 1.6f) / 2.8f);
            else if (wt < 6.5f) walk(w2, w3, (wt - 4.4f) / 2.1f);
            else driverHeading = (float) Math.atan2(-fy, -fx);
        }
        float lt = truck.len;
        float front = s0 + carLen / 2 + lt / 2 + 12f;      // overtaking end point
        float stop = s0 + carLen / 2 + lt / 2 + 0.4f;      // bed ramp touching the car
        if (t > 2f) {
            float s, lat;
            boolean rev = false;
            if (t < 7f) {
                float m = seg(t, 2f, 7f);
                float k = 1 - (1 - m) * (1 - m);
                s = (s0 - 70) + (front - (s0 - 70)) * k;
                float out = smooth(m / 0.35f), in = smooth((m - 0.7f) / 0.3f);
                lat = lat0 - 3.2f * out * (1 - in);
            } else if (t < 9f) {
                float k = smooth(seg(t, 7f, 9f));
                s = front + (stop - front) * k;
                lat = lat0;
                rev = true;
            } else {
                s = stop;
                lat = lat0;
                if (t > 13f) {
                    float d = t - 13f;
                    s = stop + 0.9f * d * d;    // drives away, accelerating
                }
            }
            placeTruck(s, lat, rev);
        }
        // load the car onto the bed (t 9.5 .. 12.5), then ride on it
        float bedBack = -0.9f;   // bed centre relative to the truck centre
        if (t > 9.5f && truckVisible) {
            float k = smooth(seg(t, 9.5f, 12.5f));
            float bx = truck.x + truck.hx * bedBack, by = truck.y + truck.hy * bedBack;
            p.x = px0 + (bx - px0) * k;
            p.y = py0 + (by - py0) * k;
            p.hx = fx + (truck.hx - fx) * k;
            p.hy = fy + (truck.hy - fy) * k;
            float n = (float) Math.hypot(p.hx, p.hy);
            p.hx /= n;
            p.hy /= n;
            p.heading = (float) Math.atan2(p.hy, p.hx);
            p.lift = 1.05f * smooth(seg(t, 10.2f, 12.3f));
            p.pitch = (k > 0.05f && k < 0.95f) ? -11f * (float) Math.sin(Math.PI * k) : 0f;
        }
        focusX = truckVisible && t > 6f ? (p.x + truck.x) / 2 : p.x;
        focusY = truckVisible && t > 6f ? (p.y + truck.y) / 2 : p.y;
        if (t > 13f) { focusX = truck.x; focusY = truck.y; }
        if (t > 19f) done = true;
    }

    // ---------------------------------------------------------------- ambulance
    private void updateAmbulance(Player p) {
        // the learner gets out and goes to the injured person
        float[] w0 = local(0.3f, -(carHw + 0.35f)), w1 = local(carLen / 2 + 1.0f, -(carHw + 0.6f));
        if (t > 1.0f) {
            driverVisible = true;
            float wt = t - 1.2f;
            driverMoving = wt > 0 && wt < 1.8f;
            if (wt < 1.8f) walk(w0, w1, wt / 1.8f);
            else driverHeading = (float) Math.atan2(victimY - driverY, victimX - driverX);
        }
        float la = truck.len;
        float vS = s0 + carLen / 2 + 1.6f;
        float park = vS + la / 2 + 5f;
        if (t > 2.5f) {
            float s, lat;
            if (t < 8.5f) {
                float m = seg(t, 2.5f, 8.5f);
                float k = 1 - (1 - m) * (1 - m);
                s = (s0 - 90) + (park - (s0 - 90)) * k;
                float out = smooth(m / 0.3f), in = smooth((m - 0.8f) / 0.2f);
                lat = lat0 - 3.2f * out * (1 - in) - 0.8f * in;
            } else if (t < 16f) {
                s = park;
                lat = lat0 - 0.8f;
            } else {
                float d = t - 16f;
                s = park + 1.2f * d * d;
                lat = lat0 - 0.8f;
            }
            placeTruck(s, lat, false);
        }
        // paramedics: out of the back doors (t 9), to the victim, stretcher back (t 12.5 .. 15)
        if (t > 9f && t < 16f && truckVisible) {
            medicsVisible = true;
            float rx = truck.x - truck.hx * (la / 2 + 0.6f), ry = truck.y - truck.hy * (la / 2 + 0.6f);
            float k;
            if (t < 11f) k = smooth(seg(t, 9f, 11f));
            else if (t < 12.5f) k = 1;
            else k = 1 - smooth(seg(t, 12.5f, 15f));
            medicsMoving = (t < 11f) || (t > 12.5f && t < 15f);
            float cx = rx + (victimX - rx) * k, cy = ry + (victimY - ry) * k;
            float dirx = victimX - rx, diry = victimY - ry;
            float dl = Math.max(0.01f, (float) Math.hypot(dirx, diry));
            dirx /= dl; diry /= dl;
            float face = (float) Math.atan2(t < 12.5f ? diry : -diry, t < 12.5f ? dirx : -dirx);
            medicX[0] = cx + dirx * 1.15f; medicY[0] = cy + diry * 1.15f;
            medicX[1] = cx - dirx * 1.15f; medicY[1] = cy - diry * 1.15f;
            medicHeading[0] = medicHeading[1] = face;
            stretcherVisible = t > 9.5f;
            stretcherX = cx;
            stretcherY = cy;
            stretcherHeading = (float) Math.atan2(diry, dirx);
            if (t > 12.5f) {
                victimVisible = true;
                victimX = cx;
                victimY = cy;
                victimHeading = stretcherHeading;
            }
        } else if (t >= 16f) {
            medicsVisible = false;
            stretcherVisible = false;
            victimVisible = false;
        }
        focusX = truckVisible && t > 7f ? (victimX + truck.x) / 2 : victimX * 0.5f + p.x * 0.5f;
        focusY = truckVisible && t > 7f ? (victimY + truck.y) / 2 : victimY * 0.5f + p.y * 0.5f;
        if (t > 16f) { focusX = truck.x; focusY = truck.y; }
        if (t > 21f) done = true;
    }

    /** True while the victim lies on the stretcher (drawn at stretcher height). */
    public boolean onStretcher() { return t > 12.5f; }
}
