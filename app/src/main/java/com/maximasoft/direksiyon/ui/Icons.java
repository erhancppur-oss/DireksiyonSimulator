package com.maximasoft.direksiyon.ui;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/** Vector icons (ISO-style dashboard symbols), pedals and gear selectors drawn with Canvas. */
public final class Icons {
    public static final int SIGNAL_L = 1, SIGNAL_R = 2, MIRROR = 3, HORN = 4, BELT = 5, ENGINE = 6, HANDBRAKE = 7,
            LOW_BEAM = 8, HIGH_BEAM = 9, HAZARD = 10, CAMERA = 11, PAUSE = 12, STEER_L = 13, STEER_R = 14, SEAT = 15,
            HELMET = 16, STAND = 17, GLOVE = 18;

    private static final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);

    static {
        t.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        t.setTextAlign(Paint.Align.CENTER);
    }

    private static void stroke(int c, float w) {
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(c);
    }

    private static void fill(int c) {
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(c);
    }

    /** Draws an icon centred at (x,y), s = icon size (about the height). */
    public static void draw(Canvas c, int type, float x, float y, float s, int color) {
        float h = s / 2;
        switch (type) {
            case SIGNAL_L:
            case SIGNAL_R: {
                float d = type == SIGNAL_L ? -1 : 1;
                fill(color);
                Path a = new Path();
                a.moveTo(x + d * h, y);
                a.lineTo(x + d * h * 0.05f, y - h * 0.8f);
                a.lineTo(x + d * h * 0.05f, y - h * 0.35f);
                a.lineTo(x - d * h * 0.85f, y - h * 0.35f);
                a.lineTo(x - d * h * 0.85f, y + h * 0.35f);
                a.lineTo(x + d * h * 0.05f, y + h * 0.35f);
                a.lineTo(x + d * h * 0.05f, y + h * 0.8f);
                a.close();
                c.drawPath(a, p);
                break;
            }
            case MIRROR: {
                // rear-view mirror with a small car inside
                stroke(color, s * 0.08f);
                RectF r = new RectF(x - h, y - h * 0.5f, x + h, y + h * 0.35f);
                c.drawRoundRect(r, h * 0.35f, h * 0.35f, p);
                c.drawLine(x, y - h * 0.5f, x, y - h * 0.85f, p);
                fill(color);
                c.drawRoundRect(new RectF(x - h * 0.4f, y - h * 0.15f, x + h * 0.4f, y + h * 0.1f), h * 0.1f, h * 0.1f, p);
                c.drawRect(x - h * 0.25f, y - h * 0.3f, x + h * 0.25f, y - h * 0.1f, p);
                break;
            }
            case HORN: {
                fill(color);
                Path a = new Path();
                a.moveTo(x - h * 0.9f, y - h * 0.25f);
                a.lineTo(x - h * 0.3f, y - h * 0.25f);
                a.lineTo(x + h * 0.45f, y - h * 0.8f);
                a.lineTo(x + h * 0.45f, y + h * 0.8f);
                a.lineTo(x - h * 0.3f, y + h * 0.25f);
                a.lineTo(x - h * 0.9f, y + h * 0.25f);
                a.close();
                c.drawPath(a, p);
                stroke(color, s * 0.07f);
                c.drawArc(new RectF(x + h * 0.3f, y - h * 0.5f, x + h * 0.8f, y + h * 0.5f), -50, 100, false, p);
                c.drawArc(new RectF(x + h * 0.35f, y - h * 0.85f, x + h * 1.05f, y + h * 0.85f), -50, 100, false, p);
                break;
            }
            case BELT: {
                // seated person with a diagonal belt
                fill(color);
                c.drawCircle(x - h * 0.05f, y - h * 0.7f, h * 0.22f, p);
                Path b = new Path();
                b.moveTo(x - h * 0.4f, y - h * 0.4f);
                b.lineTo(x + h * 0.3f, y - h * 0.4f);
                b.lineTo(x + h * 0.35f, y + h * 0.25f);
                b.lineTo(x + h * 0.8f, y + h * 0.3f);
                b.lineTo(x + h * 0.8f, y + h * 0.9f);
                b.lineTo(x - h * 0.15f, y + h * 0.9f);
                b.lineTo(x - h * 0.4f, y + h * 0.3f);
                b.close();
                c.drawPath(b, p);
                stroke(0xFF101418, s * 0.09f);
                c.drawLine(x + h * 0.3f, y - h * 0.4f, x - h * 0.3f, y + h * 0.5f, p);
                stroke(color, s * 0.05f);
                c.drawLine(x + h * 0.38f, y - h * 0.5f, x - h * 0.35f, y + h * 0.6f, p);
                break;
            }
            case ENGINE: {
                // START/STOP button: power symbol in a ring
                stroke(color, s * 0.08f);
                c.drawCircle(x, y, h * 0.95f, p);
                c.drawArc(new RectF(x - h * 0.5f, y - h * 0.5f, x + h * 0.5f, y + h * 0.5f), -60, 300, false, p);
                c.drawLine(x, y - h * 0.62f, x, y - h * 0.05f, p);
                break;
            }
            case HANDBRAKE: {
                // (P) in a circle with brackets
                stroke(color, s * 0.08f);
                c.drawCircle(x, y, h * 0.62f, p);
                c.drawArc(new RectF(x - h, y - h * 0.85f, x - h * 0.4f, y + h * 0.85f), 120, 120, false, p);
                c.drawArc(new RectF(x + h * 0.4f, y - h * 0.85f, x + h, y + h * 0.85f), -60, 120, false, p);
                t.setColor(color);
                t.setTextSize(s * 0.62f);
                c.drawText("P", x, y + s * 0.22f, t);
                break;
            }
            case LOW_BEAM:
            case HIGH_BEAM: {
                // headlamp (D shape) with beams
                fill(color);
                Path d = new Path();
                d.moveTo(x + h * 0.05f, y - h * 0.6f);
                d.cubicTo(x + h * 0.95f, y - h * 0.6f, x + h * 0.95f, y + h * 0.6f, x + h * 0.05f, y + h * 0.6f);
                d.close();
                c.drawPath(d, p);
                stroke(color, s * 0.08f);
                for (int i = -1; i <= 1; i++) {
                    float yy = y + i * h * 0.38f;
                    if (type == HIGH_BEAM) c.drawLine(x - h * 0.9f, yy, x - h * 0.25f, yy, p);
                    else c.drawLine(x - h * 0.9f, yy + h * 0.3f, x - h * 0.25f, yy, p);
                }
                break;
            }
            case HAZARD: {
                stroke(color, s * 0.09f);
                Path a = new Path();
                a.moveTo(x, y - h * 0.9f);
                a.lineTo(x + h * 0.95f, y + h * 0.7f);
                a.lineTo(x - h * 0.95f, y + h * 0.7f);
                a.close();
                c.drawPath(a, p);
                Path b = new Path();
                b.moveTo(x, y - h * 0.3f);
                b.lineTo(x + h * 0.45f, y + h * 0.42f);
                b.lineTo(x - h * 0.45f, y + h * 0.42f);
                b.close();
                c.drawPath(b, p);
                break;
            }
            case CAMERA: {
                fill(color);
                c.drawRoundRect(new RectF(x - h * 0.9f, y - h * 0.5f, x + h * 0.4f, y + h * 0.55f), h * 0.15f, h * 0.15f, p);
                Path a = new Path();
                a.moveTo(x + h * 0.4f, y - h * 0.05f);
                a.lineTo(x + h * 0.95f, y - h * 0.45f);
                a.lineTo(x + h * 0.95f, y + h * 0.5f);
                a.lineTo(x + h * 0.4f, y + h * 0.1f);
                a.close();
                c.drawPath(a, p);
                fill(0xFF101418);
                c.drawCircle(x - h * 0.25f, y, h * 0.22f, p);
                break;
            }
            case PAUSE: {
                fill(color);
                c.drawRoundRect(new RectF(x - h * 0.55f, y - h * 0.7f, x - h * 0.15f, y + h * 0.7f), h * 0.1f, h * 0.1f, p);
                c.drawRoundRect(new RectF(x + h * 0.15f, y - h * 0.7f, x + h * 0.55f, y + h * 0.7f), h * 0.1f, h * 0.1f, p);
                break;
            }
            case STEER_L:
            case STEER_R: {
                // steering wheel with a curved arrow
                float d = type == STEER_L ? -1 : 1;
                c.save();
                c.rotate(d * 25, x, y + h * 0.15f);
                stroke(color, s * 0.09f);
                c.drawCircle(x, y + h * 0.15f, h * 0.55f, p);
                c.drawLine(x - h * 0.55f, y + h * 0.15f, x + h * 0.55f, y + h * 0.15f, p);
                c.drawLine(x, y + h * 0.15f, x, y + h * 0.7f, p);
                fill(color);
                c.drawCircle(x, y + h * 0.15f, h * 0.16f, p);
                c.restore();
                stroke(color, s * 0.08f);
                RectF arc = new RectF(x - h * 0.95f, y - h * 0.95f, x + h * 0.95f, y + h * 0.95f);
                c.drawArc(arc, d < 0 ? 200 : 290, 50, false, p);
                double a = Math.toRadians(d < 0 ? 200 : 340);
                float ax = x + (float) Math.cos(a) * h * 0.95f, ay = y + (float) Math.sin(a) * h * 0.95f;
                fill(color);
                Path hd = new Path();
                float tx = (float) -Math.sin(a) * -d, ty = (float) Math.cos(a) * -d;
                hd.moveTo(ax + tx * h * 0.35f, ay + ty * h * 0.35f);
                hd.lineTo(ax + (float) Math.cos(a) * h * 0.22f, ay + (float) Math.sin(a) * h * 0.22f);
                hd.lineTo(ax - (float) Math.cos(a) * h * 0.22f, ay - (float) Math.sin(a) * h * 0.22f);
                hd.close();
                c.drawPath(hd, p);
                break;
            }
            case SEAT: {
                fill(color);
                Path a = new Path();
                a.moveTo(x - h * 0.55f, y - h * 0.9f);
                a.lineTo(x - h * 0.15f, y - h * 0.9f);
                a.lineTo(x - h * 0.05f, y + h * 0.25f);
                a.lineTo(x + h * 0.75f, y + h * 0.25f);
                a.lineTo(x + h * 0.75f, y + h * 0.6f);
                a.lineTo(x - h * 0.4f, y + h * 0.6f);
                a.close();
                c.drawPath(a, p);
                stroke(color, s * 0.07f);
                c.drawLine(x - h * 0.6f, y + h * 0.9f, x + h * 0.8f, y + h * 0.9f, p);
                c.drawLine(x + h * 0.4f, y - h * 0.4f, x + h * 0.9f, y - h * 0.4f, p);
                c.drawLine(x + h * 0.75f, y - h * 0.55f, x + h * 0.9f, y - h * 0.4f, p);
                c.drawLine(x + h * 0.75f, y - h * 0.25f, x + h * 0.9f, y - h * 0.4f, p);
                break;
            }
            case HELMET: {
                // full-face helmet seen from the side, visor and chin bar
                fill(color);
                Path a = new Path();
                a.moveTo(x - h * 0.85f, y + h * 0.55f);
                a.cubicTo(x - h * 1.0f, y - h * 0.6f, x - h * 0.2f, y - h * 1.0f, x + h * 0.35f, y - h * 0.85f);
                a.cubicTo(x + h * 0.85f, y - h * 0.7f, x + h * 0.95f, y - h * 0.1f, x + h * 0.9f, y + h * 0.3f);
                a.lineTo(x + h * 0.55f, y + h * 0.75f);
                a.lineTo(x - h * 0.6f, y + h * 0.75f);
                a.close();
                c.drawPath(a, p);
                fill(0xFF101418);
                Path v = new Path();
                v.moveTo(x - h * 0.05f, y - h * 0.35f);
                v.lineTo(x + h * 0.85f, y - h * 0.3f);
                v.lineTo(x + h * 0.82f, y + h * 0.1f);
                v.lineTo(x + h * 0.05f, y + h * 0.08f);
                v.close();
                c.drawPath(v, p);
                break;
            }
            case STAND: {
                // side stand: wheel + leg touching the ground
                stroke(color, s * 0.08f);
                c.drawCircle(x - h * 0.45f, y - h * 0.15f, h * 0.38f, p);
                c.drawLine(x - h * 0.1f, y - h * 0.3f, x + h * 0.55f, y + h * 0.75f, p);
                c.drawLine(x + h * 0.35f, y + h * 0.75f, x + h * 0.8f, y + h * 0.75f, p);
                c.drawLine(x - h * 0.95f, y + h * 0.9f, x + h * 0.95f, y + h * 0.9f, p);
                break;
            }
            case GLOVE: {
                fill(color);
                RectF palm = new RectF(x - h * 0.55f, y - h * 0.15f, x + h * 0.45f, y + h * 0.85f);
                c.drawRoundRect(palm, h * 0.25f, h * 0.25f, p);
                for (int i = 0; i < 4; i++) {
                    float fx = x - h * 0.45f + i * h * 0.26f;
                    c.drawRoundRect(new RectF(fx, y - h * 0.85f + (i == 0 || i == 3 ? h * 0.15f : 0), fx + h * 0.2f, y), h * 0.1f, h * 0.1f, p);
                }
                c.drawRoundRect(new RectF(x + h * 0.35f, y - h * 0.1f, x + h * 0.85f, y + h * 0.2f), h * 0.12f, h * 0.12f, p);
                break;
            }
            default:
                break;
        }
        p.setShader(null);
    }

    /** A car pedal: metal arm + ribbed rubber pad. kind 0 = gas (tall), 1 = brake/clutch (wide). */
    public static void pedal(Canvas c, RectF r, boolean pressed, int accent, float u) {
        RectF pad = new RectF(r);
        if (pressed) pad.inset(r.width() * 0.04f, r.height() * 0.04f);
        float rad = Math.min(pad.width(), pad.height()) * 0.18f;
        // shadow
        fill(0x66000000);
        c.drawRoundRect(new RectF(pad.left + u * 0.5f, pad.top + u * 0.8f, pad.right + u * 0.5f, pad.bottom + u * 0.8f), rad, rad, p);
        // metal frame
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(pad.left, pad.top, pad.right, pad.bottom, 0xFFB0B6BC, 0xFF4A5056, Shader.TileMode.CLAMP));
        c.drawRoundRect(pad, rad, rad, p);
        // rubber
        RectF rub = new RectF(pad);
        rub.inset(u * 0.8f, u * 0.8f);
        int top = pressed ? 0xFF1A1C1F : 0xFF2C3035, bot = pressed ? 0xFF0E0F11 : 0xFF17191C;
        p.setShader(new LinearGradient(0, rub.top, 0, rub.bottom, top, bot, Shader.TileMode.CLAMP));
        c.drawRoundRect(rub, rad * 0.8f, rad * 0.8f, p);
        p.setShader(null);
        // ribs
        stroke(pressed ? 0xFF2A2D31 : 0xFF41464C, u * 0.55f);
        int ribs = (int) (rub.height() / (u * 2.4f));
        for (int i = 1; i < ribs; i++) {
            float yy = rub.top + rub.height() * i / ribs;
            c.drawLine(rub.left + u * 1.2f, yy, rub.right - u * 1.2f, yy, p);
        }
        // coloured edge (green gas / red brake / grey clutch)
        stroke(accent, u * 0.5f);
        c.drawRoundRect(pad, rad, rad, p);
        if (pressed) {
            fill((accent & 0x00FFFFFF) | 0x40000000);
            c.drawRoundRect(pad, rad, rad, p);
        }
    }

    /** Automatic gear selector: slot with P R N D detents and a lever knob. Returns detent centres in out[]. */
    public static void autoGate(Canvas c, RectF r, int gear, float u, float[] outY) {
        console(c, r, u);
        float cx = r.centerX();
        float top = r.top + r.height() * 0.14f, bot = r.bottom - r.height() * 0.14f;
        String[] lab = {"P", "R", "N", "D"};
        // slot
        fill(0xFF050607);
        c.drawRoundRect(new RectF(cx - u * 0.9f, top, cx + u * 0.9f, bot), u, u, p);
        for (int i = 0; i < 4; i++) {
            float yy = top + (bot - top) * i / 3f;
            outY[i] = yy;
            t.setTextSize(u * 3.4f);
            t.setColor(i == gear ? 0xFFFFFFFF : 0xFF8A949E);
            c.drawText(lab[i], cx - u * 5.2f, yy + u * 1.2f, t);
            if (i == gear) {
                fill(0xFF00E5FF);
                c.drawCircle(cx - u * 8.2f, yy, u * 0.7f, p);
            }
        }
        knob(c, cx, outY[gear], u);
    }

    /** Manual H-pattern gate. positions: index 0=R,1=N,2..6 = gears 1..5. Returns centres. */
    public static void manualGate(Canvas c, RectF r, int gear, float u, float[] outX, float[] outY) {
        console(c, r, u);
        float x0 = r.left + r.width() * 0.22f, x1 = r.centerX(), x2 = r.right - r.width() * 0.22f;
        float yt = r.top + r.height() * 0.2f, ym = r.centerY(), yb = r.bottom - r.height() * 0.2f;
        stroke(0xFF050607, u * 1.8f);
        c.drawLine(x0, ym, x2, ym, p);
        c.drawLine(x0, yt, x0, yb, p);
        c.drawLine(x1, yt, x1, yb, p);
        c.drawLine(x2, yt, x2, yb, p);
        // R(0) N(1) 1..5
        float[][] pos = {{x2, yb}, {x1, ym}, {x0, yt}, {x0, yb}, {x1, yt}, {x1, yb}, {x2, yt}};
        String[] lab = {"R", "N", "1", "2", "3", "4", "5"};
        int sel = gear + 1;
        for (int i = 0; i < pos.length; i++) {
            outX[i] = pos[i][0];
            outY[i] = pos[i][1];
            if (i == 1) continue;
            t.setTextSize(u * 2.8f);
            t.setColor(i == sel ? 0xFFFFFFFF : 0xFF8A949E);
            float ty = pos[i][1] < ym ? pos[i][1] - u * 2.4f : pos[i][1] + u * 4.2f;
            c.drawText(lab[i], pos[i][0], ty, t);
        }
        knob(c, outX[sel], outY[sel], u);
    }

    private static void console(Canvas c, RectF r, float u) {
        fill(0x55000000);
        c.drawRoundRect(new RectF(r.left + u * 0.6f, r.top + u * 0.8f, r.right + u * 0.6f, r.bottom + u * 0.8f), u * 2, u * 2, p);
        p.setShader(new LinearGradient(0, r.top, 0, r.bottom, 0xEE2A2F35, 0xEE15181C, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, u * 2, u * 2, p);
        p.setShader(null);
        stroke(0x55FFFFFF, u * 0.3f);
        c.drawRoundRect(r, u * 2, u * 2, p);
    }

    private static void knob(Canvas c, float x, float y, float u) {
        fill(0x66000000);
        c.drawCircle(x + u * 0.5f, y + u * 0.7f, u * 2.9f, p);
        p.setShader(new RadialGradient(x - u, y - u, u * 4f, 0xFF5E666F, 0xFF101215, Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(x, y, u * 2.8f, p);
        p.setShader(null);
        stroke(0xFF9AA3AD, u * 0.25f);
        c.drawCircle(x, y, u * 2.8f, p);
        fill(0xFF00E5FF);
        c.drawCircle(x, y, u * 0.5f, p);
    }
}
