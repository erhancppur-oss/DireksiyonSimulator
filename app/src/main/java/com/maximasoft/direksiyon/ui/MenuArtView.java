package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import com.maximasoft.direksiyon.render.SignArt;

/** Decorative menu illustration: a Turkish street with a STOP sign, traffic light and a learner car. */
public final class MenuArtView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float t;
    /** Draw the A2 motorcycle (rear view, rider with helmet) and course cones instead of the car. */
    public boolean moto;

    public MenuArtView(Context c) { super(c); }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        t += 0.016f;
        p.setShader(new LinearGradient(0, 0, 0, h * 0.55f, 0xFF4F86C6, 0xFFBFD8EC, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
        // hills
        p.setColor(0xFF6E9A54);
        Path hill = new Path();
        hill.moveTo(0, h * 0.55f);
        for (int i = 0; i <= 10; i++) hill.lineTo(w * i / 10f, h * 0.5f - (float) Math.sin(i * 1.3) * h * 0.04f);
        hill.lineTo(w, h);
        hill.lineTo(0, h);
        hill.close();
        c.drawPath(hill, p);
        // buildings
        int[] cols = {0xFFF2E6CF, 0xFFE8C4A4, 0xFFDCDCDC, 0xFFF6EFA8, 0xFFCFE3EE};
        for (int i = 0; i < 7; i++) {
            float bx = w * (i / 7f), bw = w / 7f - 6, bh = h * (0.12f + ((i * 37) % 5) * 0.03f);
            p.setColor(cols[i % cols.length]);
            c.drawRect(bx, h * 0.55f - bh, bx + bw, h * 0.56f, p);
            p.setColor(0xFFA4442C);
            Path r = new Path();
            r.moveTo(bx - 3, h * 0.55f - bh);
            r.lineTo(bx + bw / 2, h * 0.55f - bh - h * 0.04f);
            r.lineTo(bx + bw + 3, h * 0.55f - bh);
            r.close();
            c.drawPath(r, p);
            p.setColor(0xFF5D7A8C);
            for (int k = 0; k < 3; k++)
                for (int f = 0; f < 3; f++)
                    c.drawRect(bx + 6 + k * bw / 3, h * 0.55f - bh + 8 + f * bh / 3.4f, bx + bw / 3 + k * bw / 3 - 4, h * 0.55f - bh + 8 + f * bh / 3.4f + bh / 6, p);
        }
        // road in perspective
        p.setColor(0xFF4A4D52);
        Path road = new Path();
        road.moveTo(w * 0.42f, h * 0.56f);
        road.lineTo(w * 0.58f, h * 0.56f);
        road.lineTo(w * 1.05f, h);
        road.lineTo(-w * 0.05f, h);
        road.close();
        c.drawPath(road, p);
        p.setColor(0xFFF0F0F0);
        float off = (t * 0.6f) % 1f;
        for (int i = 0; i < 6; i++) {
            float a = ((i + off) / 6f), b = ((i + off + 0.45f) / 6f);
            float ya = h * 0.56f + (h * 0.44f) * a * a, yb = h * 0.56f + (h * 0.44f) * b * b;
            float wa = 1 + a * 6, wb = 1 + b * 6;
            Path d = new Path();
            d.moveTo(w / 2f - wa, ya);
            d.lineTo(w / 2f + wa, ya);
            d.lineTo(w / 2f + wb, yb);
            d.lineTo(w / 2f - wb, yb);
            d.close();
            c.drawPath(d, p);
        }
        // zebra crossing
        for (int i = 0; i < 9; i++) {
            float x0 = w * 0.17f + i * w * 0.075f;
            c.drawRect(x0, h * 0.83f, x0 + w * 0.04f, h * 0.88f, p);
        }
        // sign + traffic light
        p.setColor(0xFF8A9096);
        c.drawRect(w * 0.83f, h * 0.38f, w * 0.835f + 4, h * 0.86f, p);
        SignArt.draw(c, SignArt.DUR, w * 0.78f, h * 0.27f, w * 0.12f);
        c.drawRect(w * 0.13f, h * 0.3f, w * 0.13f + 6, h * 0.8f, p);
        p.setColor(0xFF15171A);
        c.drawRoundRect(new RectF(w * 0.1f, h * 0.18f, w * 0.17f, h * 0.38f), 10, 10, p);
        int phase = (int) (t / 2.5f) % 3;
        int[] on = {0xFFFF3B30, 0xFFFFC400, 0xFF34C759};
        for (int k = 0; k < 3; k++) {
            p.setColor(k == phase ? on[k] : 0xFF33363A);
            c.drawCircle(w * 0.135f, h * (0.215f + k * 0.06f), w * 0.022f, p);
        }
        if (moto) { motorcycle(c, w, h); postInvalidateOnAnimation(); return; }
        // learner car (rear view) with the "L" plate (DİREKSİYON EĞİTİM)
        float cx = w * 0.72f, cy = h * 0.8f, cw = w * 0.3f;
        p.setColor(0x55000000);
        c.drawOval(new RectF(cx - cw * 0.55f, cy + cw * 0.2f, cx + cw * 0.55f, cy + cw * 0.32f), p);
        p.setColor(0xFFD32F2F);
        c.drawRoundRect(new RectF(cx - cw / 2, cy - cw * 0.22f, cx + cw / 2, cy + cw * 0.22f), 16, 16, p);
        p.setColor(0xFF263238);
        Path cab = new Path();
        cab.moveTo(cx - cw * 0.36f, cy - cw * 0.2f);
        cab.lineTo(cx - cw * 0.28f, cy - cw * 0.45f);
        cab.lineTo(cx + cw * 0.28f, cy - cw * 0.45f);
        cab.lineTo(cx + cw * 0.36f, cy - cw * 0.2f);
        cab.close();
        c.drawPath(cab, p);
        p.setColor(0xFFFF5252);
        c.drawRect(cx - cw * 0.46f, cy - cw * 0.12f, cx - cw * 0.3f, cy - cw * 0.04f, p);
        c.drawRect(cx + cw * 0.3f, cy - cw * 0.12f, cx + cw * 0.46f, cy - cw * 0.04f, p);
        p.setColor(0xFFFAFAFA);
        c.drawRect(cx - cw * 0.14f, cy + cw * 0.02f, cx + cw * 0.14f, cy + cw * 0.12f, p);
        p.setColor(0xFF1565C0);
        c.drawRect(cx - cw * 0.14f, cy + cw * 0.02f, cx - cw * 0.11f, cy + cw * 0.12f, p);
        p.setColor(0xFF111111);
        p.setTextSize(cw * 0.07f);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText("34 DS 2026", cx + cw * 0.015f, cy + cw * 0.1f, p);
        p.setColor(0xFF111111);
        c.drawRect(cx - cw * 0.48f, cy + cw * 0.18f, cx - cw * 0.34f, cy + cw * 0.3f, p);
        c.drawRect(cx + cw * 0.34f, cy + cw * 0.18f, cx + cw * 0.48f, cy + cw * 0.3f, p);
        // learner sign on the roof
        p.setColor(0xFF1565C0);
        c.drawRoundRect(new RectF(cx - cw * 0.16f, cy - cw * 0.58f, cx + cw * 0.16f, cy - cw * 0.46f), 6, 6, p);
        p.setColor(0xFFFFFFFF);
        p.setTextSize(cw * 0.06f);
        c.drawText("SÜRÜCÜ KURSU", cx, cy - cw * 0.5f, p);
        postInvalidateOnAnimation();
    }

    private void cone(Canvas c, float x, float y, float s) {
        p.setColor(0xFFFF6D00);
        Path k = new Path();
        k.moveTo(x - s * 0.35f, y);
        k.lineTo(x - s * 0.08f, y - s);
        k.lineTo(x + s * 0.08f, y - s);
        k.lineTo(x + s * 0.35f, y);
        k.close();
        c.drawPath(k, p);
        p.setColor(0xFFFFFFFF);
        c.drawRect(x - s * 0.22f, y - s * 0.55f, x + s * 0.22f, y - s * 0.4f, p);
        p.setColor(0xFF222222);
        c.drawRect(x - s * 0.45f, y - s * 0.05f, x + s * 0.45f, y + s * 0.04f, p);
    }

    /** A2 bike from behind, gently leaning, with the rider in a white helmet. */
    private void motorcycle(Canvas c, int w, int h) {
        for (int i = 0; i < 5; i++) {
            float a = 0.15f + i * 0.17f;
            float y = h * 0.56f + h * 0.44f * a * a + h * 0.02f;
            float x = w / 2f + (i % 2 == 0 ? 1 : -1) * w * 0.05f * (1 + a * 3);
            cone(c, x, y, h * (0.02f + a * 0.06f));
        }
        float cx = w * 0.78f, cy = h * 0.9f, s = Math.min(h * 0.5f, w * 0.34f);
        p.setColor(0x55000000);
        c.drawOval(new RectF(cx - s * 0.22f, cy - s * 0.03f, cx + s * 0.22f, cy + s * 0.05f), p);
        c.save();
        c.rotate((float) Math.sin(t * 0.9f) * 6f, cx, cy);
        // rear tyre, mudguard, plate, tail light
        p.setColor(0xFF111214);
        c.drawRoundRect(new RectF(cx - s * 0.07f, cy - s * 0.3f, cx + s * 0.07f, cy), s * 0.05f, s * 0.05f, p);
        p.setColor(0xFFD32F2F);
        c.drawRoundRect(new RectF(cx - s * 0.12f, cy - s * 0.48f, cx + s * 0.12f, cy - s * 0.32f), s * 0.04f, s * 0.04f, p);
        p.setColor(0xFFFAFAFA);
        c.drawRect(cx - s * 0.09f, cy - s * 0.33f, cx + s * 0.09f, cy - s * 0.24f, p);
        p.setColor(0xFF1565C0);
        c.drawRect(cx - s * 0.09f, cy - s * 0.33f, cx - s * 0.07f, cy - s * 0.24f, p);
        p.setColor(0xFFFF1744);
        c.drawRect(cx - s * 0.05f, cy - s * 0.47f, cx + s * 0.05f, cy - s * 0.43f, p);
        p.setColor(0xFFFFA000);
        c.drawCircle(cx - s * 0.15f, cy - s * 0.42f, s * 0.018f, p);
        c.drawCircle(cx + s * 0.15f, cy - s * 0.42f, s * 0.018f, p);
        // exhaust
        p.setColor(0xFF9EA4AA);
        c.drawRoundRect(new RectF(cx + s * 0.1f, cy - s * 0.24f, cx + s * 0.17f, cy - s * 0.1f), s * 0.03f, s * 0.03f, p);
        // rider: legs, jacket with a reflective stripe, arms to the bars, helmet
        p.setColor(0xFF27324A);
        c.drawRoundRect(new RectF(cx - s * 0.2f, cy - s * 0.52f, cx - s * 0.1f, cy - s * 0.2f), s * 0.04f, s * 0.04f, p);
        c.drawRoundRect(new RectF(cx + s * 0.1f, cy - s * 0.52f, cx + s * 0.2f, cy - s * 0.2f), s * 0.04f, s * 0.04f, p);
        p.setColor(0xFF15161A);
        c.drawRoundRect(new RectF(cx - s * 0.22f, cy - s * 0.24f, cx - s * 0.1f, cy - s * 0.16f), s * 0.02f, s * 0.02f, p);
        c.drawRoundRect(new RectF(cx + s * 0.1f, cy - s * 0.24f, cx + s * 0.22f, cy - s * 0.16f), s * 0.02f, s * 0.02f, p);
        p.setColor(0xFF1E2126);
        Path body = new Path();
        body.moveTo(cx - s * 0.18f, cy - s * 0.5f);
        body.lineTo(cx - s * 0.2f, cy - s * 0.86f);
        body.quadTo(cx, cy - s * 0.94f, cx + s * 0.2f, cy - s * 0.86f);
        body.lineTo(cx + s * 0.18f, cy - s * 0.5f);
        body.close();
        c.drawPath(body, p);
        p.setColor(0xFFFF8F00);
        c.drawRect(cx - s * 0.195f, cy - s * 0.7f, cx + s * 0.195f, cy - s * 0.66f, p);
        p.setColor(0xFF1E2126);
        c.drawRoundRect(new RectF(cx - s * 0.33f, cy - s * 0.84f, cx - s * 0.17f, cy - s * 0.76f), s * 0.04f, s * 0.04f, p);
        c.drawRoundRect(new RectF(cx + s * 0.17f, cy - s * 0.84f, cx + s * 0.33f, cy - s * 0.76f), s * 0.04f, s * 0.04f, p);
        p.setColor(0xFF2B2E33);
        c.drawRect(cx - s * 0.42f, cy - s * 0.8f, cx + s * 0.42f, cy - s * 0.775f, p);
        p.setColor(0xFF111214);
        c.drawRoundRect(new RectF(cx - s * 0.48f, cy - s * 0.86f, cx - s * 0.38f, cy - s * 0.8f), s * 0.02f, s * 0.02f, p);
        c.drawRoundRect(new RectF(cx + s * 0.38f, cy - s * 0.86f, cx + s * 0.48f, cy - s * 0.8f), s * 0.02f, s * 0.02f, p);
        p.setColor(0xFFF4F5F7);
        c.drawOval(new RectF(cx - s * 0.12f, cy - s * 1.12f, cx + s * 0.12f, cy - s * 0.86f), p);
        p.setColor(0xFFD32F2F);
        c.drawRect(cx - s * 0.015f, cy - s * 1.12f, cx + s * 0.015f, cy - s * 0.88f, p);
        c.restore();
    }
}
