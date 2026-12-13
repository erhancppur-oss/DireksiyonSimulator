package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Line icons for the main menu (drawn in code so they stay crisp at any size). */
public final class MenuIcon extends View {
    public static final int EXAM = 0, LESSONS = 1, FREE = 2, QUIZ = 3, SIGNS = 4, CAR = 5, INFO = 6, SETTINGS = 7,
            CONE = 8, ROUTE = 9, GUIDE = 10, HELMET = 11, MOTO = 12;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int type, color;

    public MenuIcon(Context c, int type, int color) {
        super(c);
        this.type = type;
        this.color = color;
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), s = Math.min(w, h) * 0.62f;
        float x = w / 2, y = h / 2, k = s / 2;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(s * 0.085f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        Path a = new Path();
        switch (type) {
            case EXAM: {
                c.drawRoundRect(new RectF(x - k * 0.75f, y - k * 0.85f, x + k * 0.75f, y + k), k * 0.15f, k * 0.15f, p);
                c.drawRoundRect(new RectF(x - k * 0.3f, y - k * 1.0f, x + k * 0.3f, y - k * 0.7f), k * 0.08f, k * 0.08f, p);
                a.moveTo(x - k * 0.38f, y + k * 0.15f);
                a.lineTo(x - k * 0.08f, y + k * 0.45f);
                a.lineTo(x + k * 0.42f, y - k * 0.2f);
                c.drawPath(a, p);
                break;
            }
            case LESSONS: {
                a.moveTo(x, y - k * 0.6f);
                a.cubicTo(x - k * 0.4f, y - k * 0.9f, x - k * 0.8f, y - k * 0.85f, x - k, y - k * 0.7f);
                a.lineTo(x - k, y + k * 0.75f);
                a.cubicTo(x - k * 0.8f, y + k * 0.6f, x - k * 0.4f, y + k * 0.6f, x, y + k * 0.9f);
                a.cubicTo(x + k * 0.4f, y + k * 0.6f, x + k * 0.8f, y + k * 0.6f, x + k, y + k * 0.75f);
                a.lineTo(x + k, y - k * 0.7f);
                a.cubicTo(x + k * 0.8f, y - k * 0.85f, x + k * 0.4f, y - k * 0.9f, x, y - k * 0.6f);
                a.lineTo(x, y + k * 0.9f);
                c.drawPath(a, p);
                break;
            }
            case FREE:
            case ROUTE: {
                a.moveTo(x - k * 0.9f, y + k);
                a.lineTo(x - k * 0.25f, y - k);
                a.moveTo(x + k * 0.9f, y + k);
                a.lineTo(x + k * 0.25f, y - k);
                c.drawPath(a, p);
                c.drawLine(x, y + k * 0.75f, x, y + k * 0.4f, p);
                c.drawLine(x, y + k * 0.05f, x, y - k * 0.2f, p);
                c.drawLine(x, y - k * 0.5f, x, y - k * 0.65f, p);
                if (type == ROUTE) {
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(x + k * 0.75f, y - k * 0.6f, k * 0.28f, p);
                    p.setColor(0xFF101820);
                    c.drawCircle(x + k * 0.75f, y - k * 0.6f, k * 0.1f, p);
                }
                break;
            }
            case QUIZ: {
                c.drawRoundRect(new RectF(x - k, y - k * 0.85f, x + k, y + k * 0.55f), k * 0.3f, k * 0.3f, p);
                a.moveTo(x - k * 0.45f, y + k * 0.55f);
                a.lineTo(x - k * 0.6f, y + k);
                a.lineTo(x, y + k * 0.55f);
                c.drawPath(a, p);
                Path q = new Path();
                q.moveTo(x - k * 0.28f, y - k * 0.38f);
                q.cubicTo(x - k * 0.25f, y - k * 0.75f, x + k * 0.35f, y - k * 0.72f, x + k * 0.3f, y - k * 0.38f);
                q.cubicTo(x + k * 0.27f, y - k * 0.15f, x, y - k * 0.18f, x, y + k * 0.05f);
                c.drawPath(q, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y + k * 0.28f, s * 0.05f, p);
                break;
            }
            case SIGNS: {
                a.moveTo(x, y - k);
                a.lineTo(x + k, y + k * 0.75f);
                a.lineTo(x - k, y + k * 0.75f);
                a.close();
                c.drawPath(a, p);
                c.drawLine(x, y - k * 0.3f, x, y + k * 0.18f, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y + k * 0.45f, s * 0.05f, p);
                break;
            }
            case CAR: {
                a.moveTo(x - k, y + k * 0.35f);
                a.lineTo(x - k, y - k * 0.05f);
                a.lineTo(x - k * 0.65f, y - k * 0.15f);
                a.lineTo(x - k * 0.4f, y - k * 0.6f);
                a.lineTo(x + k * 0.4f, y - k * 0.6f);
                a.lineTo(x + k * 0.65f, y - k * 0.15f);
                a.lineTo(x + k, y - k * 0.05f);
                a.lineTo(x + k, y + k * 0.35f);
                a.close();
                c.drawPath(a, p);
                c.drawCircle(x - k * 0.55f, y + k * 0.45f, k * 0.22f, p);
                c.drawCircle(x + k * 0.55f, y + k * 0.45f, k * 0.22f, p);
                break;
            }
            case INFO: {
                c.drawCircle(x, y, k, p);
                c.drawLine(x, y - k * 0.1f, x, y + k * 0.5f, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(x, y - k * 0.45f, s * 0.055f, p);
                break;
            }
            case SETTINGS: {
                c.drawCircle(x, y, k * 0.32f, p);
                for (int i = 0; i < 8; i++) {
                    double ang = Math.PI * 2 * i / 8;
                    float cx = (float) Math.cos(ang), sy = (float) Math.sin(ang);
                    c.drawLine(x + cx * k * 0.62f, y + sy * k * 0.62f, x + cx * k * 0.95f, y + sy * k * 0.95f, p);
                }
                c.drawCircle(x, y, k * 0.62f, p);
                break;
            }
            case CONE: {
                p.setStyle(Paint.Style.FILL);
                a.moveTo(x - k * 0.55f, y + k * 0.7f);
                a.lineTo(x - k * 0.14f, y - k);
                a.lineTo(x + k * 0.14f, y - k);
                a.lineTo(x + k * 0.55f, y + k * 0.7f);
                a.close();
                c.drawPath(a, p);
                c.drawRoundRect(new RectF(x - k * 0.95f, y + k * 0.66f, x + k * 0.95f, y + k * 0.92f), k * 0.1f, k * 0.1f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(x - k * 0.34f, y - k * 0.2f, x + k * 0.34f, y + k * 0.08f, p);
                break;
            }
            case GUIDE: {
                c.drawRoundRect(new RectF(x - k * 0.75f, y - k, x + k * 0.75f, y + k), k * 0.12f, k * 0.12f, p);
                c.drawLine(x - k * 0.4f, y - k * 0.45f, x + k * 0.4f, y - k * 0.45f, p);
                c.drawLine(x - k * 0.4f, y - k * 0.05f, x + k * 0.4f, y - k * 0.05f, p);
                c.drawLine(x - k * 0.4f, y + k * 0.35f, x + k * 0.1f, y + k * 0.35f, p);
                break;
            }
            case HELMET: {
                a.moveTo(x - k * 0.9f, y + k * 0.6f);
                a.cubicTo(x - k * 1.05f, y - k * 0.7f, x - k * 0.2f, y - k * 1.05f, x + k * 0.35f, y - k * 0.9f);
                a.cubicTo(x + k * 0.9f, y - k * 0.75f, x + k, y - k * 0.1f, x + k * 0.95f, y + k * 0.3f);
                a.lineTo(x + k * 0.55f, y + k * 0.75f);
                a.lineTo(x - k * 0.6f, y + k * 0.75f);
                a.close();
                c.drawPath(a, p);
                Path v = new Path();
                v.moveTo(x - k * 0.05f, y - k * 0.35f);
                v.lineTo(x + k * 0.9f, y - k * 0.3f);
                v.moveTo(x + k * 0.85f, y + k * 0.1f);
                v.lineTo(x + k * 0.05f, y + k * 0.08f);
                c.drawPath(v, p);
                break;
            }
            case MOTO: {
                c.drawCircle(x - k * 0.62f, y + k * 0.45f, k * 0.36f, p);
                c.drawCircle(x + k * 0.62f, y + k * 0.45f, k * 0.36f, p);
                a.moveTo(x - k * 0.62f, y + k * 0.45f);
                a.lineTo(x - k * 0.15f, y - k * 0.05f);
                a.lineTo(x + k * 0.3f, y - k * 0.05f);
                a.lineTo(x + k * 0.62f, y + k * 0.45f);
                a.moveTo(x + k * 0.3f, y - k * 0.05f);
                a.lineTo(x + k * 0.42f, y - k * 0.5f);
                a.lineTo(x + k * 0.7f, y - k * 0.55f);
                a.moveTo(x - k * 0.45f, y - k * 0.12f);
                a.lineTo(x + k * 0.05f, y - k * 0.12f);
                c.drawPath(a, p);
                break;
            }
            default: break;
        }
    }
}
