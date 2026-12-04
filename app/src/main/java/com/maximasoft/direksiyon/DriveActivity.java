package com.maximasoft.direksiyon;

import android.content.Context;
import android.content.Intent;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdView;
import com.maximasoft.direksiyon.audio.Instructor;
import com.maximasoft.direksiyon.audio.SoundEngine;
import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.Lesson;
import com.maximasoft.direksiyon.engine.Rule;
import com.maximasoft.direksiyon.engine.Vehicle;
import com.maximasoft.direksiyon.engine.World;
import com.maximasoft.direksiyon.render.GameRenderer;
import com.maximasoft.direksiyon.ui.HudView;

import java.util.ArrayList;
import java.util.Locale;

/** The driving screen: 3D view + HUD. No ads are shown while driving. */
public class DriveActivity extends AppCompatActivity implements World.Listener, HudView.Host {
    private World world;
    private GLSurfaceView glView;
    private GameRenderer renderer;
    private HudView hud;
    private FrameLayout frame;
    private View overlay;
    private SoundEngine sound;
    private Instructor voice;
    private Lesson lesson;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean started, reported;
    private AdView reportBanner;

    private final Runnable audioTick = new Runnable() {
        @Override
        public void run() {
            updateAudio();
            main.postDelayed(this, 50);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Prefs.init(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        lesson = Lesson.byId(getIntent().getStringExtra("lesson"));
        int car = Prefs.carUnlocked(Prefs.car()) ? Prefs.car() : CarSpec.HATCH;
        int col = Prefs.colorUnlocked(Prefs.color()) ? Prefs.color() : 0;
        world = new World(lesson, car, CarSpec.PLAYER_COLORS[col], Prefs.manual() && CarSpec.ALL[car].id != CarSpec.EV);
        world.stopOnRed = Prefs.stopOnRed();
        world.praise = Prefs.praise();
        world.listener = this;

        frame = new FrameLayout(this);
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setEGLConfigChooser(new com.maximasoft.direksiyon.render.DepthConfig());
        renderer = new GameRenderer(world);
        renderer.camMode = Prefs.camera();
        renderer.mirrorOn = Prefs.mirror();
        renderer.paused = true;
        glView.setRenderer(renderer);
        frame.addView(glView);
        hud = new HudView(this, world, renderer, this);
        frame.addView(hud);
        setContentView(frame);

        sound = new SoundEngine();
        sound.enabled = Prefs.sfx();
        sound.electric = car == CarSpec.EV;
        sound.start();
        voice = new Instructor(this, Prefs.persona(), Prefs.dialect(), Prefs.speechSpeed(), Prefs.voiceName(), Prefs.toneFactor(), i -> main.post(() -> {
            if (overlay != null && !started) i.say(i.greeting(lesson.title, lesson.exam) + " " + lesson.brief, true);
        }));
        voice.enabled = Prefs.voice();
        voice.detailed = Prefs.detailed();

        showIntro();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (reported) { goBack(); return; }
                if (overlay == null) onPauseRequested();
                else if (started) resume();
                else finish();
            }
        });
        main.post(audioTick);
    }

    // ------------------------------------------------------------------ overlays
    private LinearLayout card() {
        LinearLayout c = Ui.vbox(this);
        c.setBackground(Ui.round(0xF0142232, Ui.dp(this, 18)));
        c.setPadding(Ui.dp(this, 22), Ui.dp(this, 16), Ui.dp(this, 22), Ui.dp(this, 16));
        return c;
    }

    private void setOverlay(View v, boolean dim) {
        if (overlay != null) frame.removeView(overlay);
        overlay = v;
        if (v != null) {
            FrameLayout holder = new FrameLayout(this);
            if (dim) holder.setBackgroundColor(0x99000000);
            holder.setClickable(true);
            holder.addView(v, new FrameLayout.LayoutParams(Math.min(Ui.dp(this, 620), getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 40)),
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            frame.addView(holder);
            overlay = holder;
        }
    }

    private void showIntro() {
        LinearLayout c = card();
        c.addView(Ui.text(this, lesson.icon + "  " + lesson.title, 22, Ui.TEXT, true));
        TextView brief = Ui.text(this, lesson.brief, 15, 0xFFCFD8DC, false);
        brief.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
        c.addView(brief);
        TextView tip = Ui.text(this, "💡 " + lesson.tip, 14, 0xFFFFE082, false);
        c.addView(tip);
        TextView how = Ui.text(this, "Kullanım: GAZ / FREN pedallarını basılı tutun. ◄ ► tuşları şerit değiştirir; kavşağa yaklaşınca dönüş yönünü seçer; "
                + "en sağ şeritte ► sağa yanaştırır, park halindeyken ◄ yola çıkarır. Sinyal, ayna ve korna alttaki tuşlardadır.", 12, Ui.SUB, false);
        how.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 10));
        c.addView(how);
        LinearLayout row = Ui.hbox(this);
        row.setGravity(Gravity.END);
        row.addView(Ui.button(this, "Vazgeç", Ui.CARD2, v -> finish()));
        View sp = new View(this);
        row.addView(sp, new LinearLayout.LayoutParams(Ui.dp(this, 12), 1));
        row.addView(Ui.button(this, lesson.exam ? "Sınava Başla ▶" : "Derse Başla ▶", lesson.exam ? Ui.RED : Ui.BLUE, v -> {
            started = true;
            voice.stop();
            if (lesson.exam) voice.say("Sınav başladı. Önce araca hazırlık yapın.", true);
            else if (lesson.ready) voice.say("Hazırsanız gaza basarak başlayın.", true);
            else voice.say("Önce kalkış öncesi kontrolleri yapın.", true);
            resume();
        }));
        c.addView(row);
        ScrollView sv = new ScrollView(this);
        sv.addView(c);
        setOverlay(sv, true);
    }

    private void resume() {
        setOverlay(null, false);
        renderer.paused = false;
        Ui.immersive(this);
    }

    @Override
    public void onPauseRequested() {
        if (reported) return;
        renderer.paused = true;
        LinearLayout c = card();
        c.addView(Ui.text(this, "Duraklatıldı", 22, Ui.TEXT, true));
        TextView info = Ui.text(this, "Puan: " + world.score + "   ·   Kırmızı " + world.reds + "  Sarı " + world.yellows + "  Mavi " + world.blues, 15, Ui.SUB, false);
        info.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        c.addView(info);
        LinearLayout row = Ui.hbox(this);
        row.addView(Ui.button(this, "▶ Devam", Ui.GREEN, v -> resume()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, "↻ Yeniden Başla", Ui.BLUE, v -> restart()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, "Çıkış", Ui.RED, v -> finish()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        c.addView(row);
        setOverlay(c, true);
    }

    private void restart() {
        startActivity(new Intent(this, DriveActivity.class).putExtra("lesson", lesson.id));
        finish();
    }

    @Override
    public void onCameraCycle() {
        int m = (renderer.camMode + 1) % 3;
        renderer.camMode = m;
        Prefs.setCamera(m);
    }

    @Override
    public void click() {
        sound.click();
    }

    // ------------------------------------------------------------------ world events (GL thread)
    @Override
    public void onSpeak(String text, int kind) {
        main.post(() -> {
            if (kind == World.SAY_PRAISE) {
                String t = voice.praiseText(text);
                hud.showPraise(text);
                sound.chime();
                voice.say(t, false);
            } else if (kind == World.SAY_INSTR) {
                voice.say(text, false);
            } else if (kind == World.SAY_HINT) {
                if (!lesson.exam) voice.say(text, false);
            } else {
                voice.say(text, false);
            }
        });
    }

    @Override
    public void onViolation(World.Event e) {
        main.post(() -> {
            hud.addToast(e.rule, e.detail);
            sound.buzz();
            vibrate(e.rule.sev == Rule.Sev.RED ? 450 : 160);
            voice.say(voice.errorText(e.rule, e.detail), true);
        });
    }

    @Override
    public void onFinished(World w) {
        main.post(this::showReport);
    }

    private void vibrate(long ms) {
        if (!Prefs.vibration()) return;
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null) return;
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            else v.vibrate(ms);
        } catch (Exception ignored) {}
    }

    private void updateAudio() {
        if (world == null || sound == null) return;
        boolean active = !renderer.paused;
        sound.rpm = active && world.player.engineOn ? world.player.rpm : 0;
        sound.load = world.player.throttle;
        sound.indicator = active && world.player.signal != Vehicle.SIG_NONE;
        sound.horn = active && world.player.hornDown;
        float siren = 0;
        for (int i = 0; i < world.traffic.cars.size(); i++) {
            Vehicle v;
            try { v = world.traffic.cars.get(i); } catch (Exception ex) { break; }
            if (v == null || !v.emergency) continue;
            float d = (float) Math.hypot(v.x - world.player.x, v.y - world.player.y);
            siren = Math.max(siren, Math.max(0, 1 - d / 220f));
        }
        sound.siren = active ? siren : 0;
        sound.bell = active && world.trainNear ? 0.8f : 0;
    }

    // ------------------------------------------------------------------ report
    private void showReport() {
        if (reported) return;
        reported = true;
        renderer.paused = true;
        Prefs.saveResult(lesson.id, world.score, world.passed);
        boolean pass = world.passed;
        voice.say(pass ? (lesson.exam ? "Tebrikler, sınavı geçtiniz! Puanınız " + world.score + "." : "Tebrikler, dersi başarıyla tamamladınız. Puanınız " + world.score + ".")
                : (lesson.exam ? "Maalesef bu sınavda başarısız oldunuz. Hatalarınızı inceleyip tekrar deneyin." : "Dersi tamamladınız ama hatalarınız var. Hata listesini inceleyin."), true);

        LinearLayout outer = Ui.vbox(this);
        outer.setBackgroundColor(0xF20E1824);
        LinearLayout c = Ui.vbox(this);
        c.setPadding(Ui.dp(this, 22), Ui.dp(this, 14), Ui.dp(this, 22), Ui.dp(this, 10));
        TextView title = Ui.text(this, pass ? "✅ BAŞARILI" : "❌ BAŞARISIZ", 26, pass ? 0xFF69F0AE : 0xFFFF5252, true);
        c.addView(title);
        c.addView(Ui.text(this, lesson.title + "  ·  Puan " + world.score + " / 100  ·  Kırmızı " + world.reds + "  ·  Sarı " + world.yellows + "  ·  Mavi " + world.blues, 15, Ui.TEXT, false));
        TextView rule = Ui.text(this, "Değerlendirme: kırmızı hata sınavı bitirir, iki sarı hata başarısızlıktır, mavi hatalar puan düşürür. 70 ve üzeri puan başarılıdır.", 12, Ui.SUB, false);
        rule.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        c.addView(rule);
        ArrayList<World.Event> log = world.logCopy();
        if (log.isEmpty()) {
            c.addView(Ui.text(this, "Hiç hata yapmadınız. Harika sürüş! 🎉", 16, 0xFFA5D6A7, true));
        }
        for (World.Event e : log) {
            LinearLayout row = Ui.hbox(this);
            row.setGravity(Gravity.TOP);
            row.setBackground(Ui.round(0xFF1C2F42, Ui.dp(this, 10)));
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
            View bar = new View(this);
            bar.setBackground(Ui.round(e.rule.sev.color, Ui.dp(this, 3)));
            row.addView(bar, new LinearLayout.LayoutParams(Ui.dp(this, 6), ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout col = Ui.vbox(this);
            col.setPadding(Ui.dp(this, 10), 0, 0, 0);
            int m = (int) (e.time / 60), s = (int) (e.time % 60);
            col.addView(Ui.text(this, String.format(Locale.US, "%02d:%02d  ", m, s) + e.rule.sev.label + " hata – " + e.rule.title, 15, Ui.TEXT, true));
            String ex = e.rule.explain + (e.detail != null && !e.detail.isEmpty() ? " " + e.detail : "");
            col.addView(Ui.text(this, ex, 13, 0xFFCFD8DC, false));
            col.addView(Ui.text(this, "Dayanak: " + e.rule.ref, 11, 0xFF90A4AE, false));
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(row, lp);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(c);
        outer.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        LinearLayout btns = Ui.hbox(this);
        btns.setPadding(Ui.dp(this, 22), Ui.dp(this, 6), Ui.dp(this, 22), Ui.dp(this, 6));
        Button again = Ui.button(this, "↻ Tekrar Dene", Ui.BLUE, v -> AdManager.onLevelEnd(this, Prefs.drives(), this::restart));
        Button back = Ui.button(this, "Listeye Dön", Ui.CARD2, v -> goBack());
        btns.addView(again, new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        btns.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 10), 1));
        btns.addView(back, new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        outer.addView(btns);
        FrameLayout bannerBox = new FrameLayout(this);
        outer.addView(bannerBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        reportBanner = AdManager.loadBanner(this, bannerBox);

        if (overlay != null) frame.removeView(overlay);
        overlay = outer;
        frame.addView(outer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void goBack() {
        AdManager.onLevelEnd(this, Prefs.drives(), this::finish);
    }

    // ------------------------------------------------------------------ lifecycle
    @Override
    protected void onResume() {
        super.onResume();
        glView.onResume();
        Ui.immersive(this);
    }

    @Override
    protected void onPause() {
        glView.onPause();
        if (started && overlay == null && !reported) onPauseRequested();
        if (voice != null) voice.stop();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        if (sound != null) sound.stop();
        if (voice != null) voice.shutdown();
        if (reportBanner != null) reportBanner.destroy();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) Ui.immersive(this);
    }
}
