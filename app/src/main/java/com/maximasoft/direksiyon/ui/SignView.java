package com.maximasoft.direksiyon.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

import com.maximasoft.direksiyon.render.SignArt;

/** Draws one traffic sign. */
public final class SignView extends View {
    private final int id;

    public SignView(Context c, int id) {
        super(c);
        this.id = id;
    }

    @Override
    protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight());
        SignArt.draw(c, id, (getWidth() - s) / 2, (getHeight() - s) / 2, s);
    }
}
