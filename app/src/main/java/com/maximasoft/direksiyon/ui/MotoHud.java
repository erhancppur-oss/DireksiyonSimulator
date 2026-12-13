package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;

import com.maximasoft.direksiyon.engine.MotoTrack;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.render.MotoTrackRenderer;

import java.util.ArrayList;

/**
 * Controls and instruments of the A2 course: handlebar slider (left thumb), clutch lever, engine and side
 * stand; throttle, front brake, rear brake and the sequential shifter (right thumb).
 */
public final class MotoHud extends View {
    public interface Host { void onPauseRequested(); void onCamera(); void click(); }

    static final int B_CLUTCH = 1, B_ENGINE = 2, B_STAND = 3, B_GAS = 4, B_FRONT = 5, B_REAR = 6, B_SHIFT = 7, B_CAM = 8, B_PAUSE = 9;

    private static final class Btn {
        final int id;
        final boolean hold;
        final RectF r = new RectF();
        boolean down;
        Btn(int id, boolean hold) { this.id = id; this.hold = hold; }
    }

    private final MotoTrack track;
    private final MotoTrackRenderer renderer;
    private final Host host;
    private final ArrayList<Btn> btns = new ArrayList<>();
    private final SparseArray<Btn> pointers = new SparseArray<>();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG), tp = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bar = new RectF();
    private int barPointer = -1;
    private float barX, knob;              // knob: -1..1
    private float u;
    private float gas, front, rear;
    private long last;
    private final ArrayList<Object[]> toasts = new ArrayList<>();

    public MotoHud(Context c, MotoTrack t, MotoTrackRenderer r, Host h) {
        super(c);
        track = t;
        renderer = r;
        host = h;
        tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        int[] ids = {B_CLUTCH, B_ENGINE, B_STAND, B_GAS, B_FRONT, B_REAR, B_SHIFT, B_CAM, B_PAUSE};
        for (int id : ids) btns.add(new Btn(id, id == B_CLUTCH || id == B_GAS || id == B_FRONT || id == B_REAR));
    }

    private Btn get(int id) {
        for (Btn b : btns) if (b.id == id) return b;
        return null;
    }

    public void toast(MotoTrack.Fault f) {
        synchronized (toasts) {
            toasts.add(0, new Object[]{f, System.currentTimeMillis()});
            while (toasts.size() > 3) toasts.remove(toasts.size() - 1);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        u = Math.min(w, h) / 100f;
        bar.set(u * 3, h - u * 17, u * 56, h - u * 4);
        get(B_CLUTCH).r.set(u * 3, h - u * 44, u * 19, h - u * 21);
        get(B_ENGINE).r.set(u * 22, h - u * 31, u * 33, h - u * 21);
        get(B_STAND).r.set(u * 35, h - u * 31, u * 46, h - u * 21);
        get(B_GAS).r.set(w - u * 14, h - u * 44, w - u * 3, h - u * 4);
        get(B_FRONT).r.set(w - u * 31, h - u * 24, w - u * 16, h - u * 4);
        get(B_REAR).r.set(w - u * 48, h - u * 18, w - u * 33, h - u * 4);
        get(B_SHIFT).r.set(w - u * 30, h - u * 62, w - u * 17, h - u * 28);
        if (track.auto) {
            // scooter: rear brake lever at the left hand, no clutch
            get(B_REAR).r.set(u * 3, h - u * 44, u * 19, h - u * 21);
            get(B_CLUTCH).r.setEmpty();
        }
        get(B_CAM).r.set(w - u * 20, u * 2, w - u * 12, u * 9);
        get(B_PAUSE).r.set(w - u * 10.5f, u * 2, w - u * 3, u * 9);
    }

    private Btn hit(float x, float y) {
        for (Btn b : btns) {
            if (b.r.isEmpty()) continue;
            float pad = u;
            if (x >= b.r.left - pad && x <= b.r.right + pad && y >= b.r.top - pad && y <= b.r.bottom + pad) return b;
        }
        return null;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(), idx = e.getActionIndex();
        switch (a) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                float x = e.getX(idx), y = e.getY(idx);
                if (x < bar.right + u * 4 && y > bar.top - u * 4) {
                    barPointer = e.getPointerId(idx);
                    barX = x;
                    return true;
                }
                Btn b = hit(x, y);
                if (b == null) return true;
                b.down = true;
                if (b.hold) pointers.put(e.getPointerId(idx), b);
                else {
                    press(b, y);
                    postDelayed(() -> b.down = false, 140);
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    int id = e.getPointerId(i);
                    if (id == barPointer) { barX = e.getX(i); continue; }
                    Btn b = pointers.get(id);
                    if (b == null) continue;
                    Btn now = hit(e.getX(i), e.getY(i));
                    if (now != null && now != b && now.hold && b.id != B_CLUTCH && now.id != B_CLUTCH) {
                        b.down = false;
                        now.down = true;
                        pointers.put(id, now);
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
                    barPointer = -1;
                    return true;
                }
                int id = e.getPointerId(idx);
                if (id == barPointer) { barPointer = -1; return true; }
                Btn b = pointers.get(id);
                if (b != null) { b.down = false; pointers.remove(id); }
                return true;
            }
            default:
                return true;
        }
    }

    private void press(Btn b, float y) {
        host.click();
        switch (b.id) {
            case B_ENGINE: track.cmdEngine(); break;
            case B_STAND: track.cmdStand(); break;
            case B_SHIFT: track.cmdShift(y < b.r.centerY()); break;
            case B_CAM: host.onCamera(); break;
            case B_PAUSE: host.onPauseRequested(); break;
            default: break;
        }
    }

    private static float approach(float v, float t, float d) {
        if (Math.abs(t - v) <= d) return t;
        return v + Math.signum(t - v) * d;
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = System.currentTimeMillis();
        float dt = last == 0 ? 0.016f : Math.min(0.1f, (now - last) / 1000f);
        last = now;
        int w = getWidth(), h = getHeight();
        // inputs
        if (barPointer >= 0) {
            float half = bar.width() / 2 - u * 6;
            knob = Math.max(-1, Math.min(1, (barX - bar.centerX()) / half));
        } else knob = approach(knob, 0, dt * 3.5f);
        float s = knob;
        track.steer = Math.signum(s) * s * s * 0.35f + s * 0.65f;   // finer control near the centre
        gas = approach(gas, get(B_GAS).down ? 1 : 0, dt * (get(B_GAS).down ? 1.4f : 4f));
        front = approach(front, get(B_FRONT).down ? 1 : 0, dt * (get(B_FRONT).down ? 2.4f : 6f));
        rear = approach(rear, get(B_REAR).down ? 1 : 0, dt * (get(B_REAR).down ? 2.4f : 6f));
        track.throttle = gas;
        track.frontBrake = front;
        track.rearBrake = rear;
        track.clutch = get(B_CLUTCH).down;

        if (renderer.camMode == MotoTrackRenderer.CAM_HELMET) visor(c, w, h, now);
        stagePanel(c, w);
        speedo(c);
        handlebar(c);
        for (Btn b : btns) if (!b.r.isEmpty()) button(c, b);
        toasts(c, w, now);
        postInvalidateOnAnimation();
    }

    private void text(Canvas c, String s, float x, float y, float size, int color, Paint.Align al) {
        tp.setTextSize(size);
        tp.setColor(color);
        tp.setTextAlign(al);
        c.drawText(s, x, y, tp);
    }

    private void panel(Canvas c, RectF r, int color, float rad) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawRoundRect(r, rad, rad, p);
    }

    private void visor(Canvas c, int w, int h, long now) {
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(w / 2f, h * 0.45f, Math.max(w, h) * 0.62f,
                new int[]{0x00000000, 0x00000000, 0xCC05070A}, new float[]{0f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        float x = u * 30, y = u * 26;
        if ((now / 600) % 2 == 0) { p.setColor(0xFFFF1744); c.drawCircle(x, y - u * 0.7f, u * 1.0f, p); }
        text(c, T.t("REC  KASK KAMERASI", "REC  HELMET CAM"), x + u * 2, y, u * 2.1f, 0xCCFFFFFF, Paint.Align.LEFT);
    }

    private void stagePanel(Canvas c, int w) {
        float pw = Math.min(w * 0.46f, u * 96);
        RectF r = new RectF(w / 2f - pw / 2, u * 2, w / 2f + pw / 2, u * 17);
        panel(c, r, 0xD9101820, u * 2);
        int st = Math.max(0, track.stage);
        String title = track.only >= 0 ? T.t("Pist çalışması · ", "Course practice · ") + MotoTrack.name(st)
                : T.t("Aşama ", "Stage ") + (st + 1) + "/" + MotoTrack.STAGES + " · " + MotoTrack.name(st);
        text(c, title, r.left + u * 3, r.top + u * 5.2f, u * 3.1f, 0xFFFFD54F, Paint.Align.LEFT);
        text(c, track.hint, r.left + u * 3, r.top + u * 10.6f, u * 2.7f, 0xFFECEFF1, Paint.Align.LEFT);
        if (track.only < 0) {
            for (int i = 0; i < MotoTrack.STAGES; i++) {
                int col = track.stageFailed[i] ? 0xFFE53935 : track.stageDone[i] ? 0xFF43A047 : i == track.stage ? 0xFFFFC400 : 0xFF455A64;
                p.setColor(col);
                p.setStyle(Paint.Style.FILL);
                float x = r.left + u * 4 + i * u * 4.2f;
                c.drawCircle(x, r.bottom - u * 2.5f, u * 1.3f, p);
            }
        }
        text(c, String.format(java.util.Locale.US, "%d:%02d", (int) track.time / 60, (int) track.time % 60), r.right - u * 3, r.top + u * 5.2f, u * 2.8f, 0xFFB0BEC5, Paint.Align.RIGHT);
    }

    private void speedo(Canvas c) {
        RectF r = new RectF(u * 2, u * 2, u * 26, u * 22);
        panel(c, r, 0xD9101418, u * 2);
        int kmh = Math.round(track.v * 3.6f);
        text(c, String.valueOf(kmh), r.left + u * 3, r.top + u * 11, u * 8, 0xFFFFFFFF, Paint.Align.LEFT);
        text(c, T.t("km/s", "km/h"), r.left + u * 3, r.top + u * 14.5f, u * 2.2f, 0xFFB0BEC5, Paint.Align.LEFT);
        String g = track.gear == 0 ? "N" : track.auto ? "D" : String.valueOf(track.gear);
        text(c, g, r.right - u * 4, r.top + u * 11, u * 7.5f, track.gear == 0 ? 0xFF69F0AE : 0xFF80DEEA, Paint.Align.RIGHT);
        float frac = Math.min(1, track.rpm / 11000f);
        p.setColor(0xFF37474F);
        c.drawRect(r.left + u * 3, r.top + u * 16, r.right - u * 3, r.top + u * 17.4f, p);
        p.setColor(frac > 0.82f ? 0xFFFF7043 : 0xFF4FC3F7);
        c.drawRect(r.left + u * 3, r.top + u * 16, r.left + u * 3 + (r.width() - u * 6) * frac, r.top + u * 17.4f, p);
        // status line: engine off and/or side stand down (joined so they never overlap)
        String st = (track.engineOn ? "" : T.t("MOTOR KAPALI", "ENGINE OFF")) + (track.standDown ? (track.engineOn ? "" : " · ") + T.t("SEHPA", "STAND") : "");
        text(c, st, r.left + u * 3, r.bottom - u * 1.2f, u * 1.7f, track.standDown ? 0xFFFF8A65 : 0xFFFFB300, Paint.Align.LEFT);
    }

    private void handlebar(Canvas c) {
        panel(c, bar, 0xB0101418, bar.height() / 2);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(u * 0.3f);
        p.setColor(0x44FFFFFF);
        c.drawRoundRect(bar, bar.height() / 2, bar.height() / 2, p);
        c.drawLine(bar.centerX(), bar.top + u * 2, bar.centerX(), bar.bottom - u * 2, p);
        float half = bar.width() / 2 - u * 6;
        float kx = bar.centerX() + knob * half;
        // handlebar drawing that turns with the knob
        c.save();
        c.rotate(knob * 22, kx, bar.centerY());
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, bar.top, 0, bar.bottom, 0xFFECEFF1, 0xFF90A4AE, Shader.TileMode.CLAMP));
        RectF k = new RectF(kx - u * 9, bar.centerY() - u * 1.1f, kx + u * 9, bar.centerY() + u * 1.1f);
        c.drawRoundRect(k, u, u, p);
        p.setShader(null);
        p.setColor(0xFF1C1F24);
        c.drawRoundRect(new RectF(kx - u * 10, bar.centerY() - u * 1.8f, kx - u * 6, bar.centerY() + u * 1.8f), u, u, p);
        c.drawRoundRect(new RectF(kx + u * 6, bar.centerY() - u * 1.8f, kx + u * 10, bar.centerY() + u * 1.8f), u, u, p);
        p.setColor(0xFF263238);
        c.drawCircle(kx, bar.centerY(), u * 2.2f, p);
        c.restore();
        text(c, T.t("◄  GİDON  ►", "◄  HANDLEBAR  ►"), bar.centerX(), bar.top - u * 1.2f, u * 2.1f, 0xCCFFFFFF, Paint.Align.CENTER);
    }

    private void button(Canvas c, Btn b) {
        RectF r = b.r;
        switch (b.id) {
            case B_GAS: Icons.pedal(c, r, b.down, 0xFF43A047, u); label(c, r, T.t("GAZ", "THROTTLE")); return;
            case B_FRONT: Icons.pedal(c, r, b.down, 0xFFFF7043, u); label(c, r, T.t("ÖN FREN", "FRONT BRAKE")); return;
            case B_REAR: Icons.pedal(c, r, b.down, 0xFFE53935, u); label(c, r, track.auto ? T.t("ARKA FREN (sol el)", "REAR BRAKE (left)") : T.t("ARKA FREN", "REAR BRAKE")); return;
            case B_CLUTCH: {
                panel(c, r, b.down ? 0xEE546E7A : 0xA0101418, u * 2);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(u * 1.4f);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setColor(b.down ? 0xFFFFFFFF : 0xFFB0BEC5);
                float y0 = r.top + u * 6, y1 = b.down ? r.bottom - u * 6 : r.top + u * 12;
                c.drawLine(r.centerX() + u * 4, y0, r.centerX() - u * 3, y1, p);
                text(c, T.t("DEBRİYAJ", "CLUTCH"), r.centerX(), r.bottom - u * 2, u * 2.1f, 0xFFECEFF1, Paint.Align.CENTER);
                return;
            }
            case B_SHIFT: {
                if (track.auto) {
                    panel(c, r, 0xA0101418, u * 1.6f);
                    float hh = (r.height() - u * 4) / 2;
                    for (int i = 0; i < 2; i++) {
                        RectF k = new RectF(r.left + u * 2, r.top + u * 2 + i * hh, r.right - u * 2, r.top + u * 2 + (i + 1) * hh - u);
                        boolean cur = track.gear == (i == 0 ? 1 : 0);
                        if (cur) panel(c, k, i == 0 ? 0xFF1565C0 : 0xFF2E7D32, u);
                        text(c, i == 0 ? "D" : "N", k.centerX(), k.centerY() + u * 1.3f, u * (cur ? 4f : 3.2f), cur ? 0xFFFFFFFF : 0xFF90A4AE, Paint.Align.CENTER);
                    }
                    label(c, r, T.t("OTOMATİK", "AUTOMATIC"));
                    return;
                }
                panel(c, r, 0xA0101418, u * 1.6f);
                String[] g = {"6", "5", "4", "3", "2", "N", "1"};
                int[] val = {6, 5, 4, 3, 2, 0, 1};
                float step = (r.height() - u * 9) / g.length;
                for (int i = 0; i < g.length; i++) {
                    float y = r.top + u * 5 + step * (i + 0.75f);
                    boolean cur = track.gear == val[i];
                    if (cur) panel(c, new RectF(r.left + u * 2, y - step * 0.75f, r.right - u * 2, y + step * 0.25f), val[i] == 0 ? 0xFF2E7D32 : 0xFF1565C0, u);
                    text(c, g[i], r.centerX(), y, u * (cur ? 2.8f : 2.2f), cur ? 0xFFFFFFFF : 0xFF90A4AE, Paint.Align.CENTER);
                }
                text(c, "▲", r.centerX(), r.top + u * 3.6f, u * 2.6f, 0xFF80DEEA, Paint.Align.CENTER);
                text(c, "▼", r.centerX(), r.bottom - u * 1.4f, u * 2.6f, 0xFF80DEEA, Paint.Align.CENTER);
                label(c, r, T.t("VİTES", "GEAR"));
                return;
            }
            default: break;
        }
        int ic = 0xFFECEFF1, icon = 0;
        switch (b.id) {
            case B_ENGINE: icon = Icons.ENGINE; ic = track.engineOn ? 0xFF69F0AE : 0xFFFFB300; break;
            case B_STAND: icon = Icons.STAND; ic = track.standDown ? 0xFFFF5252 : 0xFF78909C; break;
            case B_CAM: icon = Icons.CAMERA; break;
            case B_PAUSE: icon = Icons.PAUSE; break;
            default: break;
        }
        panel(c, r, b.down ? 0xEE455A64 : 0xA0101418, u * 1.6f);
        Icons.draw(c, icon, r.centerX(), r.centerY(), Math.min(r.width(), r.height()) * 0.6f, ic);
        if (b.id == B_ENGINE) label(c, r, T.t("MARŞ", "START"));
        if (b.id == B_STAND) label(c, r, T.t("SEHPA", "STAND"));
    }

    private void label(Canvas c, RectF r, String s) {
        text(c, s, r.centerX(), r.top - u * 1.2f, u * 2.0f, 0xDDFFFFFF, Paint.Align.CENTER);
    }

    private void toasts(Canvas c, int w, long now) {
        ArrayList<Object[]> list;
        synchronized (toasts) { list = new ArrayList<>(toasts); }
        float y = u * 24;
        for (Object[] t : list) {
            long age = now - (long) t[1];
            if (age > 6000) continue;
            MotoTrack.Fault f = (MotoTrack.Fault) t[0];
            RectF r = new RectF(w / 2f - u * 40, y, w / 2f + u * 40, y + u * 7);
            panel(c, r, f.fail ? 0xE6B71C1C : 0xE6E65100, u * 1.6f);
            text(c, (f.fail ? "✘ " : "! ") + f.text(T.en), r.left + u * 2.5f, r.top + u * 4.6f, u * 2.6f, 0xFFFFFFFF, Paint.Align.LEFT);
            y += u * 8;
        }
    }
}
