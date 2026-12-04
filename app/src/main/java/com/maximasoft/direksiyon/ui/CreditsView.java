package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import com.maximasoft.direksiyon.render.SignArt;

/** Text that scrolls upwards like film credits (loops). Touch and drag to scrub. */
public final class CreditsView extends View {
    private final String[] lines;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float offset = -1;
    private long last;
    private float dragY;
    private boolean dragging;

    public CreditsView(Context c, String[] lines) {
        super(c);
        this.lines = lines;
        p.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float u = Math.min(w, h) / 100f;
        long now = System.currentTimeMillis();
        if (offset < 0) offset = 0;
        if (!dragging && last != 0) offset += (now - last) / 1000f * u * 5.5f;
        last = now;
        float lh = u * 6.2f;
        float total = lines.length * lh + h + u * 40;
        if (offset > total) offset = 0;
        // road-sign badge at the start
        float y0 = h + u * 18 - offset;
        SignArt.draw(c, SignArt.DUR, w / 2f - u * 9, y0 - u * 18, u * 18);
        float y = h + u * 34 - offset;
        for (String s : lines) {
            if (y > -lh && y < h + lh) {
                if (s.startsWith("#")) {
                    p.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
                    p.setTextSize(u * 4.6f);
                    p.setColor(0xFFFFC400);
                    c.drawText(s.substring(1), w / 2f, y, p);
                } else if (s.startsWith("*")) {
                    p.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC));
                    p.setTextSize(u * 5.2f);
                    p.setColor(0xFFFFFFFF);
                    c.drawText(s.substring(1), w / 2f, y, p);
                } else {
                    p.setTypeface(Typeface.DEFAULT);
                    p.setTextSize(u * 3.8f);
                    p.setColor(0xFFCFD8DC);
                    c.drawText(s, w / 2f, y, p);
                }
            }
            y += lh;
        }
        // fade edges
        p.setShader(new LinearGradient(0, 0, 0, u * 14, 0xFF12202E, 0x0012202E, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, u * 14, p);
        p.setShader(new LinearGradient(0, h - u * 14, 0, h, 0x0012202E, 0xFF12202E, Shader.TileMode.CLAMP));
        c.drawRect(0, h - u * 14, w, h, p);
        p.setShader(null);
        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: dragging = true; dragY = e.getY(); return true;
            case MotionEvent.ACTION_MOVE: offset = Math.max(0, offset + (dragY - e.getY())); dragY = e.getY(); return true;
            default: dragging = false; return true;
        }
    }
}
