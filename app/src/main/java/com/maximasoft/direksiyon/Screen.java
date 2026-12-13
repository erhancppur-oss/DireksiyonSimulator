package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdView;

/**
 * Base for menu screens: header + content + an adaptive banner pinned to the bottom.
 * Banners only appear on menu/result screens, never while driving.
 */
public abstract class Screen extends AppCompatActivity {
    protected LinearLayout root;
    protected FrameLayout bannerBox;
    private AdView banner;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Prefs.init(this);
        root = Ui.vbox(this);
        root.setBackgroundColor(Ui.BG);
        setContentView(root);
    }

    /** Call after adding the content views. */
    /** Debug builds only: hide banners while taking store screenshots ("shots" extra on MainActivity). */
    public static boolean shots;

    protected void addBanner() {
        if (BuildConfig.DEBUG && shots) return;
        bannerBox = new FrameLayout(this);
        bannerBox.setBackgroundColor(0xFF0B1620);
        root.addView(bannerBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        banner = AdManager.loadBanner(this, bannerBox);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Ui.immersive(this);
        if (banner != null) banner.resume();
    }

    @Override
    protected void onPause() {
        if (banner != null) banner.pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (banner != null) banner.destroy();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) Ui.immersive(this);
    }
}
