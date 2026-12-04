package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;

import com.maximasoft.direksiyon.engine.Player;
import com.maximasoft.direksiyon.engine.RoadNetwork;
import com.maximasoft.direksiyon.engine.Rule;
import com.maximasoft.direksiyon.engine.Vehicle;
import com.maximasoft.direksiyon.engine.World;
import com.maximasoft.direksiyon.render.GameRenderer;
import com.maximasoft.direksiyon.render.SignArt;

import java.util.ArrayList;

/** Dashboard, controls, mirror frame, mini map, instructions and error cards drawn over the 3D view. */
public final class HudView extends View {
    public interface Host {
        void onPauseRequested();
        void onCameraCycle();
        void click();
    }

    static final int B_STEER_L = 1, B_STEER_R = 2, B_GAS = 3, B_BRAKE = 4, B_CLUTCH = 5, B_SIG_L = 6, B_SIG_R = 7,
            B_MIRROR = 8, B_HORN = 9, B_BELT = 10, B_ENGINE = 11, B_HANDBRAKE = 12, B_LOW = 13, B_HIGH = 14,
            B_HAZARD = 15, B_PAUSE = 16, B_CAM = 17, B_SEAT = 18, B_MIRRORS = 19, B_GEAR = 100;

    static final class Btn {
        int id;
        String label;
        RectF r = new RectF();
        boolean hold, down, round, visible = true;
        Btn(int id, String label, boolean hold) { this.id = id; this.label = label; this.hold = hold; }
    }

    private final World world;
    private final GameRenderer renderer;
    private final Host host;
    private final ArrayList<Btn> btns = new ArrayList<>();
    private final SparseArray<Btn> pointers = new SparseArray<>();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float u = 10;
    private float throttle, brake;
    private long lastFrame;

    static final class Toast {
        Rule rule;
        String detail;
        long at;
    }

    private final ArrayList<Toast> toasts = new ArrayList<>();
    private String praise = "";
    private long praiseAt;
    private String lastHint = "";
    private long hintAt;

    public HudView(Context c, World w, GameRenderer r, Host host) {
        super(c);
        this.world = w;
        this.renderer = r;
        this.host = host;
        tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        Player pl = w.player;
        add(B_STEER_L, "◄", false).round = true;
        add(B_STEER_R, "►", false).round = true;
        add(B_GAS, "GAZ", true);
        add(B_BRAKE, "FREN", true);
        if (pl.manual) add(B_CLUTCH, "DEBRİYAJ", true);
        add(B_SIG_L, "◄ Sinyal", false);
        add(B_MIRROR, "Ayna", false);
        add(B_HORN, "Korna", true);
        add(B_SIG_R, "Sinyal ►", false);
        add(B_BELT, "Kemer", false);
        add(B_ENGINE, "Motor", false);
        add(B_HANDBRAKE, "El freni", false);
        add(B_LOW, "Far", false);
        add(B_HIGH, "Uzun far", false);
        add(B_HAZARD, "Dörtlü", false);
        add(B_PAUSE, "II", false);
        add(B_CAM, "Kamera", false);
        add(B_SEAT, "Ayarla", false);
        add(B_MIRRORS, "Ayarla", false);
        add(B_GEARBOX, "", false);
    }

    static final int B_GEARBOX = 99;
    private final float[] gateX = new float[7], gateY = new float[7];

    private Btn add(int id, String label, boolean hold) {
        Btn b = new Btn(id, label, hold);
        btns.add(b);
        return b;
    }

    private Btn get(int id) {
        for (Btn b : btns) if (b.id == id) return b;
        return null;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        u = Math.min(w, h) / 100f;
        layout(w, h);
    }

    private void layout(int w, int h) {
        set(B_STEER_L, u * 3, h - u * 25, u * 23, h - u * 5);
        set(B_STEER_R, u * 26, h - u * 25, u * 46, h - u * 5);
        set(B_GAS, w - u * 13, h - u * 40, w - u * 3, h - u * 4);
        set(B_BRAKE, w - u * 33, h - u * 22, w - u * 15, h - u * 4);
        set(B_CLUTCH, w - u * 52, h - u * 22, w - u * 35, h - u * 4);
        set(B_GEARBOX, w - u * 34, h - u * 62, w - u * 15, h - u * 26);
        float bw = u * 12, gap = u * 1.4f, total = bw * 4 + gap * 3;
        float x0 = w / 2f - total / 2 + (world.player.manual ? -u * 6 : 0);
        int[] row = {B_SIG_L, B_MIRROR, B_HORN, B_SIG_R};
        for (int i = 0; i < 4; i++) set(row[i], x0 + i * (bw + gap), h - u * 12.5f, x0 + i * (bw + gap) + bw, h - u * 3);
        int[] col = {B_BELT, B_ENGINE, B_HANDBRAKE, B_LOW, B_HIGH, B_HAZARD};
        for (int i = 0; i < col.length; i++) {
            int c = i % 2, r = i / 2;
            float x = u * 2 + c * u * 12.5f, y = u * 33 + r * u * 10f;
            set(col[i], x, y, x + u * 11.5f, y + u * 9f);
        }
        set(B_CAM, w - u * 20, u * 2, w - u * 12, u * 9);
        set(B_PAUSE, w - u * 10.5f, u * 2, w - u * 3, u * 9);
    }

    private void set(int id, float l, float t, float r, float b) {
        Btn x = get(id);
        if (x != null) x.r.set(l, t, r, b);
    }

    // -------------------------------------------------------------- events from the game
    public void addToast(Rule r, String detail) {
        Toast t = new Toast();
        t.rule = r;
        t.detail = detail;
        t.at = System.currentTimeMillis();
        synchronized (toasts) {
            toasts.add(0, t);
            while (toasts.size() > 3) toasts.remove(toasts.size() - 1);
        }
    }

    public void showPraise(String s) {
        praise = s;
        praiseAt = System.currentTimeMillis();
    }

    // -------------------------------------------------------------- touch
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        int idx = e.getActionIndex();
        switch (a) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                float x = e.getX(idx), y = e.getY(idx);
                Btn b = hit(x, y);
                if (b != null) {
                    if (b.hold) { b.down = true; pointers.put(e.getPointerId(idx), b); }
                    else press(b, x, y);
                    b.down = true;
                    if (!b.hold) postDelayed(() -> b.down = false, 140);
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    Btn b = pointers.get(e.getPointerId(i));
                    if (b == null) continue;
                    // allow sliding between gas and brake
                    Btn now = hit(e.getX(i), e.getY(i));
                    if (now != null && now != b && now.hold && (now.id == B_GAS || now.id == B_BRAKE)) {
                        b.down = false;
                        now.down = true;
                        pointers.put(e.getPointerId(i), now);
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (a == MotionEvent.ACTION_CANCEL) {
                    for (int i = 0; i < pointers.size(); i++) pointers.valueAt(i).down = false;
                    pointers.clear();
                } else {
                    int id = e.getPointerId(idx);
                    Btn b = pointers.get(id);
                    if (b != null) { b.down = false; pointers.remove(id); }
                }
                return true;
            }
            default:
                return true;
        }
    }

    private Btn hit(float x, float y) {
        boolean check = checklistVisible();
        for (Btn b : btns) {
            if (!b.visible) continue;
            if ((b.id == B_SEAT || b.id == B_MIRRORS) && !check) continue;
            if (b.id == B_CLUTCH && !world.player.manual) continue;
            RectF r = b.r;
            float pad = u * 0.8f;
            if (x >= r.left - pad && x <= r.right + pad && y >= r.top - pad && y <= r.bottom + pad) return b;
        }
        return null;
    }

    private void press(Btn b, float tx, float ty) {
        Player pl = world.player;
        host.click();
        switch (b.id) {
            case B_STEER_L: pl.pendingSteer = -1; break;
            case B_STEER_R: pl.pendingSteer = 1; break;
            case B_SIG_L: world.cmdSignal(Vehicle.SIG_LEFT); break;
            case B_SIG_R: world.cmdSignal(Vehicle.SIG_RIGHT); break;
            case B_HAZARD: world.cmdSignal(Vehicle.SIG_HAZARD); break;
            case B_MIRROR: world.cmdMirror(); break;
            case B_BELT: world.cmdBelt(); break;
            case B_ENGINE: world.cmdEngine(); break;
            case B_HANDBRAKE: world.cmdHandbrake(); break;
            case B_LOW: world.cmdLowBeam(); break;
            case B_HIGH: world.cmdHighBeam(); break;
            case B_PAUSE: host.onPauseRequested(); break;
            case B_CAM: host.onCameraCycle(); break;
            case B_SEAT: world.cmdSeat(); break;
            case B_MIRRORS: world.cmdMirrors(); break;
            case B_GEARBOX: {
                int n = pl.manual ? 7 : 4, best = -1;
                float bd = Float.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    float gx = pl.manual ? gateX[i] : b.r.centerX();
                    float d = (gx - tx) * (gx - tx) + (gateY[i] - ty) * (gateY[i] - ty);
                    if (d < bd) { bd = d; best = i; }
                }
                if (best >= 0) world.cmdGear(pl.manual ? best - 1 : best);
                break;
            }
            default:
                break;
        }
    }

    private boolean checklistVisible() {
        return !world.lesson.ready && !world.movedOnce;
    }

    // -------------------------------------------------------------- drawing
    @Override
    protected void onDraw(Canvas c) {
        long now = System.currentTimeMillis();
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        Player pl = world.player;
        // pedal ramps
        Btn gas = get(B_GAS), brk = get(B_BRAKE), clu = get(B_CLUTCH), horn = get(B_HORN);
        throttle = approach(throttle, gas.down ? 1f : 0f, dt * (gas.down ? 1.6f : 4f));
        brake = approach(brake, brk.down ? 1f : 0f, dt * (brk.down ? 2.5f : 6f));
        pl.throttle = throttle;
        pl.brake = brake;
        pl.clutch = clu != null && clu.down;
        pl.hornDown = horn.down;

        int w = getWidth(), h = getHeight();
        if (renderer.camMode == GameRenderer.CAM_COCKPIT) cockpit(c, w, h, pl);
        mirrorFrame(c, w, h);
        instruction(c, w, h);
        speedo(c, pl);
        miniMap(c, w, pl);
        scoreCard(c, w);
        drawButtons(c, pl, now);
        if (checklistVisible()) checklist(c, w, h, pl);
        toasts(c, w, now);
        hints(c, w, h, now);
        postInvalidateOnAnimation();
    }

    private static float approach(float v, float t, float step) {
        if (Math.abs(t - v) <= step) return t;
        return v + Math.signum(t - v) * step;
    }

    private void panel(Canvas c, RectF r, int color, float rad) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawRoundRect(r, rad, rad, p);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align al) {
        tp.setTextSize(size);
        tp.setColor(color);
        tp.setTextAlign(al);
        c.drawText(s, x, y, tp);
    }

    private void cockpit(Canvas c, int w, int h, Player pl) {
        if (pl != null) return;   // the 3D interior is rendered by GameRenderer
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF15181C);
        Path d = new Path();
        d.moveTo(0, h);
        d.lineTo(0, h - u * 20);
        d.quadTo(w / 2f, h - u * 34, w, h - u * 20);
        d.lineTo(w, h);
        d.close();
        c.drawPath(d, p);
        float cx = w / 2f, cy = h + u * 6, r = u * 26;
        float rot = -pl.lat * 25 + (pl.path != null && pl.path.kind == 1 ? (pl.path.turn == 1 ? -60 : pl.path.turn == 2 ? 60 : 0) : 0);
        c.save();
        c.rotate(rot, cx, cy);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(u * 3.2f);
        p.setColor(0xFF22262B);
        c.drawCircle(cx, cy, r, p);
        p.setStrokeWidth(u * 2.2f);
        c.drawLine(cx - r, cy, cx + r, cy, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF2C3238);
        c.drawCircle(cx, cy, u * 6, p);
        c.restore();
    }

    private void mirrorFrame(Canvas c, int w, int h) {
        if (!renderer.mirrorOn || renderer.camMode == GameRenderer.CAM_TOP) return;
        int[] r = GameRenderer.mirrorRect(w, h);
        RectF rr = new RectF(r[0], r[1], r[0] + r[2], r[1] + r[3]);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(u * 1.1f);
        p.setColor(world.mirrorFlash > 0 ? 0xFFFFC400 : 0xFF1B1E22);
        c.drawRoundRect(rr, u * 2, u * 2, p);
        if (world.mirrorFlash > 0) text(c, "AYNA KONTROLÜ ✓", rr.centerX(), rr.bottom + u * 3.5f, u * 2.6f, 0xFFFFC400, Paint.Align.CENTER);
    }

    private void instruction(Canvas c, int w, int h) {
        int[] r = GameRenderer.mirrorRect(w, h);
        float top = (renderer.mirrorOn && renderer.camMode != GameRenderer.CAM_TOP) ? r[1] + r[3] + u * 5 : u * 2;
        String ins = world.instruction;
        if (ins == null || ins.isEmpty()) return;
        float cw = w * 0.4f;
        RectF box = new RectF(w / 2f - cw / 2, top, w / 2f + cw / 2, top + u * 9);
        panel(c, box, 0xCC0D47A1, u * 2);
        int t = world.instrTurn;
        float ix = box.left + u * 5, iy = box.centerY();
        arrowIcon(c, ix, iy, u * 3.2f, t);
        text(c, ins, box.left + u * 10, iy + u * 1.4f, u * 3.1f, 0xFFFFFFFF, Paint.Align.LEFT);
        if (t >= 0 && world.instrDist < 400) text(c, Math.round(world.instrDist) + " m", box.right - u * 2, iy + u * 1.4f, u * 3f, 0xFFFFE082, Paint.Align.RIGHT);
    }

    private void arrowIcon(Canvas c, float x, float y, float s, int t) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.35f);
        p.setColor(0xFFFFFFFF);
        p.setStrokeCap(Paint.Cap.ROUND);
        Path a = new Path();
        if (t >= 10) {
            c.drawCircle(x, y, s * 0.7f, p);
            text(c, String.valueOf(t - 10), x, y + s * 0.4f, s * 1.1f, 0xFFFFFFFF, Paint.Align.CENTER);
            p.setStrokeCap(Paint.Cap.BUTT);
            return;
        }
        if (t == 1) { a.moveTo(x + s * 0.4f, y + s); a.lineTo(x + s * 0.4f, y - s * 0.1f); a.lineTo(x - s * 0.7f, y - s * 0.1f); }
        else if (t == 2) { a.moveTo(x - s * 0.4f, y + s); a.lineTo(x - s * 0.4f, y - s * 0.1f); a.lineTo(x + s * 0.7f, y - s * 0.1f); }
        else { a.moveTo(x, y + s); a.lineTo(x, y - s * 0.8f); }
        c.drawPath(a, p);
        p.setStyle(Paint.Style.FILL);
        Path hd = new Path();
        if (t == 1) { hd.moveTo(x - s, y - s * 0.1f); hd.lineTo(x - s * 0.55f, y - s * 0.5f); hd.lineTo(x - s * 0.55f, y + s * 0.3f); }
        else if (t == 2) { hd.moveTo(x + s, y - s * 0.1f); hd.lineTo(x + s * 0.55f, y - s * 0.5f); hd.lineTo(x + s * 0.55f, y + s * 0.3f); }
        else { hd.moveTo(x, y - s * 1.1f); hd.lineTo(x - s * 0.4f, y - s * 0.6f); hd.lineTo(x + s * 0.4f, y - s * 0.6f); }
        hd.close();
        c.drawPath(hd, p);
        p.setStrokeCap(Paint.Cap.BUTT);
    }

    private void speedo(Canvas c, Player pl) {
        float cx = u * 14, cy = u * 14, r = u * 11.5f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xDD101418);
        c.drawCircle(cx, cy, r + u, p);
        float limit = pl.path != null ? pl.path.limit : 50;
        float kmh = Math.abs(pl.kmh());
        // ticks 0..160 over 240 degrees
        p.setStyle(Paint.Style.STROKE);
        for (int v = 0; v <= 160; v += 10) {
            double a = Math.toRadians(150 + v * 1.5);
            float ri = v % 20 == 0 ? r * 0.8f : r * 0.88f;
            p.setStrokeWidth(v % 20 == 0 ? u * 0.5f : u * 0.25f);
            p.setColor(v > limit ? 0xFFFF6E6E : 0xFFCFD8DC);
            c.drawLine(cx + (float) Math.cos(a) * ri, cy + (float) Math.sin(a) * ri, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, p);
        }
        double na = Math.toRadians(150 + Math.min(165, kmh) * 1.5);
        p.setStrokeWidth(u * 0.7f);
        p.setColor(0xFFFF5252);
        c.drawLine(cx, cy, cx + (float) Math.cos(na) * r * 0.85f, cy + (float) Math.sin(na) * r * 0.85f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, u * 1.2f, p);
        boolean over = kmh > limit + 1;
        text(c, String.valueOf(Math.round(kmh)), cx, cy + r * 0.62f, u * 5.5f, over ? 0xFFFF5252 : 0xFFFFFFFF, Paint.Align.CENTER);
        text(c, "km/s", cx, cy + r * 0.9f, u * 2f, 0xFFB0BEC5, Paint.Align.CENTER);
        // gear + rpm
        text(c, pl.gearLabel(), cx + r * 0.55f, cy - r * 0.1f, u * 4f, 0xFF80DEEA, Paint.Align.CENTER);
        float rpmFrac = Math.min(1f, pl.rpm / 6500f);
        p.setColor(0xFF37474F);
        c.drawRect(cx - r * 0.7f, cy - r * 0.42f, cx - r * 0.1f, cy - r * 0.32f, p);
        p.setColor(rpmFrac > 0.8f ? 0xFFFF7043 : 0xFF4FC3F7);
        c.drawRect(cx - r * 0.7f, cy - r * 0.42f, cx - r * 0.7f + r * 0.6f * rpmFrac, cy - r * 0.32f, p);
        // limit sign
        int id = limit <= 30 ? SignArt.SPEED30 : limit >= 70 ? SignArt.SPEED70 : SignArt.SPEED50;
        SignArt.draw(c, id, cx + r + u * 2, u * 2, u * 9);
        // indicators and warning lamps
        boolean blink = (System.currentTimeMillis() / 320) % 2 == 0;
        boolean l = pl.signal == Vehicle.SIG_LEFT || pl.signal == Vehicle.SIG_HAZARD, rr = pl.signal == Vehicle.SIG_RIGHT || pl.signal == Vehicle.SIG_HAZARD;
        tri(c, cx - r - u * 0.5f, cy + r + u * 1.5f, u * 2.2f, true, l && blink ? 0xFF00E676 : 0x5537474F);
        tri(c, cx + r + u * 0.5f, cy + r + u * 1.5f, u * 2.2f, false, rr && blink ? 0xFF00E676 : 0x5537474F);
        float ly = cy + r + u * 3f;
        float lx = cx - u * 6;
        lamp(c, lx, ly, "KEMER", pl.belt ? 0x5537474F : 0xFFFF5252);
        lamp(c, lx + u * 6, ly, "(P)", pl.handbrake ? 0xFFFF5252 : 0x5537474F);
        lamp(c, lx + u * 12, ly, pl.highBeam ? "UZUN" : "FAR", pl.highBeam ? 0xFF448AFF : pl.lowBeam ? 0xFF00E676 : 0x5537474F);
        if (!pl.engineOn) lamp(c, lx + u * 18, ly, "MOTOR", 0xFFFFB300);
    }

    private void lamp(Canvas c, float x, float y, String s, int color) {
        text(c, s, x, y, u * 1.9f, color, Paint.Align.CENTER);
    }

    private void tri(Canvas c, float x, float y, float s, boolean left, int color) {
        Path t = new Path();
        float d = left ? -1 : 1;
        t.moveTo(x + d * s, y);
        t.lineTo(x, y - s * 0.7f);
        t.lineTo(x, y + s * 0.7f);
        t.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(t, p);
    }

    private void miniMap(Canvas c, int w, Player pl) {
        float cx = w - u * 15, cy = u * 23.5f, R = u * 11.5f;
        float scale = R / 140f;
        c.save();
        Path clip = new Path();
        clip.addCircle(cx, cy, R, Path.Direction.CW);
        c.clipPath(clip);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xE0263238);
        c.drawCircle(cx, cy, R, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        float hx = pl.hx, hy = pl.hy;
        for (RoadNetwork.Segment s : world.net.segments) {
            p.setStrokeWidth(s.hw * 2 * scale + 1);
            p.setColor(s.avenue ? 0xFF90A4AE : 0xFF78909C);
            float[] a = map(s.a.x, s.a.y, pl, cx, cy, scale), b = map(s.b.x, s.b.y, pl, cx, cy, scale);
            c.drawLine(a[0], a[1], b[0], b[1], p);
        }
        // route
        p.setColor(0xFFFFD54F);
        p.setStrokeWidth(u * 0.9f);
        float[] prev = {cx, cy};
        for (int i = world.routeIdx; i < world.route.size(); i++) {
            World.Decision d = world.route.get(i);
            float[] q = map(d.node.x, d.node.y, pl, cx, cy, scale);
            c.drawLine(prev[0], prev[1], q[0], q[1], p);
            prev = q;
            if (i == world.route.size() - 1) {
                float[] e = map(d.out.other.x * 0.5f + d.node.x * 0.5f, d.out.other.y * 0.5f + d.node.y * 0.5f, pl, cx, cy, scale);
                c.drawLine(prev[0], prev[1], e[0], e[1], p);
            }
        }
        p.setStrokeCap(Paint.Cap.BUTT);
        // other cars
        p.setStyle(Paint.Style.FILL);
        for (Vehicle v : world.traffic.cars) {
            float[] q = map(v.x, v.y, pl, cx, cy, scale);
            p.setColor(v.emergency ? 0xFFFF1744 : 0xFFECEFF1);
            c.drawCircle(q[0], q[1], v.emergency ? u * 0.8f : u * 0.45f, p);
        }
        c.restore();
        // player arrow
        Path a = new Path();
        a.moveTo(cx, cy - u * 1.8f);
        a.lineTo(cx - u * 1.2f, cy + u * 1.2f);
        a.lineTo(cx + u * 1.2f, cy + u * 1.2f);
        a.close();
        p.setColor(0xFF00E5FF);
        c.drawPath(a, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(u * 0.5f);
        p.setColor(0xFF0B1620);
        c.drawCircle(cx, cy, R, p);
    }

    private static float[] map(float x, float y, Player pl, float cx, float cy, float scale) {
        float dx = x - pl.x, dy = y - pl.y;
        float f = dx * pl.hx + dy * pl.hy, r = dx * pl.hy - dy * pl.hx;
        return new float[]{cx + r * scale, cy - f * scale};
    }

    private void scoreCard(Canvas c, int w) {
        RectF r = new RectF(w - u * 45, u * 2, w - u * 28, u * 15);
        panel(c, r, 0xCC101418, u * 2);
        int sc = world.score;
        text(c, "PUAN", r.centerX(), r.top + u * 3.2f, u * 2.2f, 0xFFB0BEC5, Paint.Align.CENTER);
        text(c, String.valueOf(sc), r.centerX(), r.top + u * 8.2f, u * 5f, sc >= 70 ? 0xFF69F0AE : 0xFFFF5252, Paint.Align.CENTER);
        float y = r.bottom - u * 1.6f;
        dot(c, r.left + u * 3, y, 0xFFE53935, world.reds);
        dot(c, r.centerX(), y, 0xFFFFB300, world.yellows);
        dot(c, r.right - u * 3, y, 0xFF1E88E5, world.blues);
    }

    private void dot(Canvas c, float x, float y, int color, int n) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawCircle(x - u * 1.2f, y - u * 0.7f, u * 0.9f, p);
        text(c, String.valueOf(n), x + u * 0.8f, y, u * 2.2f, 0xFFFFFFFF, Paint.Align.CENTER);
    }

    private void drawButtons(Canvas c, Player pl, long now) {
        boolean blink = (now / 320) % 2 == 0;
        boolean check = checklistVisible();
        for (Btn b : btns) {
            if (b.id == B_SEAT || b.id == B_MIRRORS) continue;
            if (b.id == B_CLUTCH && !pl.manual) continue;
            switch (b.id) {
                case B_GAS: Icons.pedal(c, b.r, b.down, 0xFF43A047, u); continue;
                case B_BRAKE: Icons.pedal(c, b.r, b.down, 0xFFE53935, u); continue;
                case B_CLUTCH: Icons.pedal(c, b.r, b.down, 0xFF90A4AE, u); continue;
                case B_GEARBOX:
                    if (pl.manual) Icons.manualGate(c, b.r, pl.gear, u, gateX, gateY);
                    else Icons.autoGate(c, b.r, pl.gear, u, gateY);
                    continue;
                default: break;
            }
            int bg = 0xA0101418;
            int ic = 0xFFECEFF1;
            int icon = 0;
            switch (b.id) {
                case B_SIG_L: icon = Icons.SIGNAL_L; if (pl.signal == Vehicle.SIG_LEFT) ic = blink ? 0xFF00E676 : 0xFF1B5E20; break;
                case B_SIG_R: icon = Icons.SIGNAL_R; if (pl.signal == Vehicle.SIG_RIGHT) ic = blink ? 0xFF00E676 : 0xFF1B5E20; break;
                case B_HAZARD: icon = Icons.HAZARD; ic = pl.signal == Vehicle.SIG_HAZARD ? (blink ? 0xFFFF1744 : 0xFF7F0000) : 0xFFFF8A80; break;
                case B_MIRROR: icon = Icons.MIRROR; if (world.mirrorFlash > 0) { bg = 0xEEFFA000; ic = 0xFF101418; } break;
                case B_HORN: icon = Icons.HORN; break;
                case B_BELT: icon = Icons.BELT; ic = pl.belt ? 0xFF69F0AE : (check || blink ? 0xFFFF5252 : 0xFF8A2C2C); break;
                case B_ENGINE: icon = Icons.ENGINE; ic = pl.engineOn ? 0xFF69F0AE : 0xFFFFB300; break;
                case B_HANDBRAKE: icon = Icons.HANDBRAKE; ic = pl.handbrake ? 0xFFFF5252 : 0xFF78909C; break;
                case B_LOW: icon = Icons.LOW_BEAM; ic = pl.lowBeam ? 0xFF69F0AE : 0xFF78909C; break;
                case B_HIGH: icon = Icons.HIGH_BEAM; ic = pl.highBeam ? 0xFF448AFF : 0xFF78909C; break;
                case B_PAUSE: icon = Icons.PAUSE; break;
                case B_CAM: icon = Icons.CAMERA; break;
                case B_STEER_L: icon = Icons.STEER_L; if (pl.turnChoice == 1) bg = 0xEEFF8F00; break;
                case B_STEER_R: icon = Icons.STEER_R; if (pl.turnChoice == 2) bg = 0xEEFF8F00; break;
                default: break;
            }
            if (b.down) bg = 0xEE455A64;
            if (b.round) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(bg);
                c.drawCircle(b.r.centerX(), b.r.centerY(), b.r.width() / 2, p);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(u * 0.4f);
                p.setColor(0x66FFFFFF);
                c.drawCircle(b.r.centerX(), b.r.centerY(), b.r.width() / 2, p);
                Icons.draw(c, icon, b.r.centerX(), b.r.centerY(), b.r.height() * 0.55f, ic);
            } else {
                panel(c, b.r, bg, u * 1.6f);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(u * 0.25f);
                p.setColor(0x33FFFFFF);
                c.drawRoundRect(b.r, u * 1.6f, u * 1.6f, p);
                Icons.draw(c, icon, b.r.centerX(), b.r.centerY(), Math.min(b.r.width(), b.r.height()) * 0.6f, ic);
            }
        }
    }

    private void checklist(Canvas c, int w, int h, Player pl) {
        RectF r = new RectF(w * 0.36f, u * 31, w * 0.36f + u * 52, u * 85);
        panel(c, r, 0xE6101820, u * 2);
        text(c, "Kalkış Öncesi Kontroller", r.left + u * 3, r.top + u * 5, u * 3.2f, 0xFFFFD54F, Paint.Align.LEFT);
        String[] items = {"Koltuğu ayarla", "Aynaları ayarla", "Emniyet kemerini tak", "Motoru çalıştır (vites P/N)",
                "El frenini indir", pl.manual ? "Debriyaja bas, 1. vitese al" : "Vitesi D'ye al", "Sola sinyal ver", "Aynadan kontrol et (Ayna)", "Fren bırak / gaz: kalkış"};
        boolean[] ok = {pl.seatSet, pl.mirrorsSet, pl.belt, pl.engineOn, !pl.handbrake, pl.inDrive(),
                pl.signal == Vehicle.SIG_LEFT, pl.sinceMirror < 6f, false};
        float y = r.top + u * 10;
        for (int i = 0; i < items.length; i++) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(ok[i] ? 0xFF2E7D32 : 0xFF37474F);
            c.drawCircle(r.left + u * 4, y - u * 1, u * 1.7f, p);
            if (ok[i]) text(c, "✓", r.left + u * 4, y - u * 0.1f, u * 2.4f, 0xFFFFFFFF, Paint.Align.CENTER);
            else text(c, String.valueOf(i + 1), r.left + u * 4, y - u * 0.1f, u * 2f, 0xFFFFFFFF, Paint.Align.CENTER);
            text(c, items[i], r.left + u * 7.5f, y, u * 2.6f, ok[i] ? 0xFFA5D6A7 : 0xFFECEFF1, Paint.Align.LEFT);
            int[] hintIcons = {0, 0, Icons.BELT, Icons.ENGINE, Icons.HANDBRAKE, 0, Icons.SIGNAL_L, Icons.MIRROR, 0};
            if (hintIcons[i] != 0) Icons.draw(c, hintIcons[i], r.right - u * 8.5f, y - u * 1f, u * 3.6f, ok[i] ? 0xFF69F0AE : 0xFFB0BEC5);
            y += u * 5.6f;
        }
        Btn seat = get(B_SEAT), mir = get(B_MIRRORS);
        seat.r.set(r.right - u * 14, r.top + u * 7, r.right - u * 3, r.top + u * 11.6f);
        mir.r.set(r.right - u * 14, r.top + u * 12.6f, r.right - u * 3, r.top + u * 17.2f);
        if (!pl.seatSet) { panel(c, seat.r, 0xEE1565C0, u); Icons.draw(c, Icons.SEAT, seat.r.centerX(), seat.r.centerY(), seat.r.height() * 0.7f, 0xFFFFFFFF); }
        if (!pl.mirrorsSet) { panel(c, mir.r, 0xEE1565C0, u); Icons.draw(c, Icons.MIRROR, mir.r.centerX(), mir.r.centerY(), mir.r.height() * 0.7f, 0xFFFFFFFF); }
    }

    private void toasts(Canvas c, int w, long now) {
        ArrayList<Toast> list;
        synchronized (toasts) { list = new ArrayList<>(toasts); }
        float y = u * 31;
        float x0 = u * 31, width = Math.min(w * 0.36f, u * 70);
        for (Toast t : list) {
            long age = now - t.at;
            if (age > 7000) continue;
            float alpha = age > 6000 ? 1 - (age - 6000) / 1000f : 1;
            float slide = age < 200 ? (1 - age / 200f) * u * 10 : 0;
            RectF r = new RectF(x0 - slide, y, x0 - slide + width, y + u * 11);
            int base = t.rule.sev.color;
            int a = (int) (alpha * 0xE6);
            panel(c, r, (a << 24) | 0x101418, u * 1.6f);
            p.setColor((((int) (alpha * 255)) << 24) | (base & 0xFFFFFF));
            c.drawRoundRect(new RectF(r.left, r.top, r.left + u * 1.4f, r.bottom), u, u, p);
            text(c, t.rule.sev.label.toUpperCase(new java.util.Locale("tr")) + " HATA · " + t.rule.title, r.left + u * 3, r.top + u * 4, u * 2.6f, (((int) (alpha * 255)) << 24) | (base & 0xFFFFFF), Paint.Align.LEFT);
            String ex = t.detail != null && !t.detail.isEmpty() ? t.detail : t.rule.explain;
            drawWrapped(c, ex, r.left + u * 3, r.top + u * 7.2f, width - u * 5, u * 2.1f, (((int) (alpha * 230)) << 24) | 0xECEFF1, 2);
            y += u * 12;
        }
        if (now - praiseAt < 3500 && !praise.isEmpty()) {
            RectF r = new RectF(x0, y, x0 + width, y + u * 7);
            panel(c, r, 0xDD1B5E20, u * 1.6f);
            text(c, "✓ " + praise, r.left + u * 3, r.centerY() + u * 1.1f, u * 2.6f, 0xFFFFFFFF, Paint.Align.LEFT);
        }
    }

    private void drawWrapped(Canvas c, String s, float x, float y, float maxW, float size, int color, int maxLines) {
        tp.setTextSize(size);
        String[] words = s.split(" ");
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String wd : words) {
            String test = line.length() == 0 ? wd : line + " " + wd;
            if (tp.measureText(test) > maxW && line.length() > 0) {
                text(c, line.toString(), x, y, size, color, Paint.Align.LEFT);
                y += size * 1.25f;
                if (++lines >= maxLines) return;
                line = new StringBuilder(wd);
            } else line = new StringBuilder(test);
        }
        if (line.length() > 0) text(c, line.toString(), x, y, size, color, Paint.Align.LEFT);
    }

    private void hints(Canvas c, int w, int h, long now) {
        String hnt = world.hint;
        if (hnt != null && !hnt.equals(lastHint)) { lastHint = hnt; hintAt = now; }
        if (lastHint.isEmpty() || now - hintAt > 6000) return;
        tp.setTextSize(u * 2.6f);
        float tw = Math.min(tp.measureText(lastHint) + u * 4, w * 0.5f);
        RectF r = new RectF(w / 2f - tw / 2, h - u * 20, w / 2f + tw / 2, h - u * 14.5f);
        panel(c, r, 0xCC263238, u * 1.4f);
        drawWrapped(c, lastHint, r.left + u * 2, r.top + u * 3.7f, tw - u * 3, u * 2.6f, 0xFFFFF59D, 1);
    }
}
