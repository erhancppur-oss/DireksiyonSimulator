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
import com.maximasoft.direksiyon.engine.Incident;
import com.maximasoft.direksiyon.engine.Rule;
import com.maximasoft.direksiyon.engine.T;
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
        int car = lesson.moto ? (Prefs.carUnlocked(Prefs.motoModel()) ? Prefs.motoModel() : CarSpec.MOTO)
                : Prefs.carUnlocked(Prefs.car()) ? Prefs.car() : CarSpec.HATCH;
        int col = lesson.moto ? Prefs.motoColor() : Prefs.colorUnlocked(Prefs.color()) ? Prefs.color() : 0;
        boolean manual = lesson.moto ? Prefs.motoManual() && !CarSpec.autoOnly(car) : Prefs.manual() && !CarSpec.autoOnly(car);
        world = new World(lesson, car, CarSpec.PLAYER_COLORS[col], manual);
        world.stopOnRed = Prefs.stopOnRed();
        world.praise = Prefs.praise();
        world.driverName = Prefs.name();
        world.listener = this;
        int dbg = BuildConfig.DEBUG ? getIntent().getIntExtra("debugIncident", 0) : 0;
        if (dbg > 0) main.postDelayed(() -> world.debugIncident(dbg == 2), 4000);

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
        sound.moto = CarSpec.isMoto(car);
        sound.start();
        voice = new Instructor(this, Prefs.persona(), Prefs.dialect(), Prefs.speechSpeed(), Prefs.voiceName(), Prefs.toneFactor(), i -> main.post(() -> {
            if (overlay != null && !started) i.say(i.greeting(lesson.title(i.english), lesson.exam) + " " + lesson.brief(i.english), true);
        }));
        voice.enabled = Prefs.voice();
        voice.detailed = Prefs.detailed();
        voice.name = Prefs.name();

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
        c.addView(Ui.text(this, lesson.icon + "  " + lesson.title(), 22, Ui.TEXT, true));
        TextView brief = Ui.text(this, lesson.brief(), 15, 0xFFCFD8DC, false);
        brief.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
        c.addView(brief);
        TextView tip = Ui.text(this, "💡 " + lesson.tip(), 14, 0xFFFFE082, false);
        c.addView(tip);
        TextView how = Ui.text(this, T.t("Kullanım: GAZ / FREN pedallarını basılı tutun. ◄ ► tuşları şerit değiştirir; kavşağa yaklaşınca dönüş yönünü seçer; "
                + "en sağ şeritte ► sağa yanaştırır, park halindeyken ◄ yola çıkarır. SİNYAL KOLU: yukarı it = sağa sinyal, aşağı çek = sola sinyal, ortaya getir = kapat. "
                + "Kurallar Türkiye trafik kurallarıdır.",
                "How to drive: hold the GAS / BRAKE pedals. ◄ ► change lanes and choose the turn near a junction; "
                + "in the right lane ► pulls over, when parked ◄ pulls out. INDICATOR STALK: push up = right signal, pull down = left signal, back to the middle = off. "
                + "The rules are the Turkish traffic rules."), 12, Ui.SUB, false);
        how.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 10));
        c.addView(how);
        LinearLayout row = Ui.hbox(this);
        row.setGravity(Gravity.END);
        row.addView(Ui.button(this, T.t("Vazgeç", "Cancel"), Ui.CARD2, v -> finish()));
        View sp = new View(this);
        row.addView(sp, new LinearLayout.LayoutParams(Ui.dp(this, 12), 1));
        boolean free = lesson.goal == Lesson.GOAL_FREE;
        row.addView(Ui.button(this, lesson.exam ? T.t("Sınava Başla ▶", "Start Exam ▶") : free ? T.t("Sürüşe Başla ▶", "Start Driving ▶") : T.t("Derse Başla ▶", "Start Lesson ▶"),
                lesson.exam ? Ui.RED : Ui.BLUE, v -> {
            started = true;
            voice.stop();
            String n = Prefs.name();
            String sTr, sEn;
            if (lesson.exam) { sTr = (n.isEmpty() ? "" : n + ", ") + "sınav başladı. Önce araca hazırlık yapın."; sEn = (n.isEmpty() ? "" : n + ", ") + "the exam has started. Begin with your cockpit checks."; }
            else if (lesson.ready) { sTr = "Hazırsanız gaza basarak başlayın."; sEn = "When you are ready, press the gas to start."; }
            else { sTr = "Önce kalkış öncesi kontrolleri yapın."; sEn = "First do the pre-drive checks."; }
            voice.say(voice.pick(sTr, sEn), true);
            hud.showSubtitle(T.t(sTr, sEn));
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
        c.addView(Ui.text(this, T.t("Duraklatıldı", "Paused"), 22, Ui.TEXT, true));
        TextView info = Ui.text(this, T.t("Puan: ", "Score: ") + world.score + "   ·   " + T.t("Kırmızı ", "Red ") + world.reds + "  " + T.t("Sarı ", "Yellow ") + world.yellows + "  " + T.t("Mavi ", "Blue ") + world.blues, 15, Ui.SUB, false);
        info.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12));
        c.addView(info);
        LinearLayout row = Ui.hbox(this);
        row.addView(Ui.button(this, T.t("▶ Devam", "▶ Resume"), Ui.GREEN, v -> resume()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("↻ Yeniden Başla", "↻ Restart"), Ui.BLUE, v -> restart()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("Çıkış", "Quit"), Ui.RED, v -> finish()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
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
    public void onSpeak(String tr, String en, int kind) {
        main.post(() -> {
            String spoken = capFirst(voice.pick(tr, en));
            String shown = capFirst(T.t(tr, en));
            if (kind == World.SAY_PRAISE) {
                hud.showPraise(shown);
                sound.chime();
                voice.say(voice.praiseText(spoken), false);
            } else if (kind == World.SAY_INSTR) {
                hud.showSubtitle(shown);
                voice.say(spoken, false);
            } else if (kind == World.SAY_HINT) {
                if (!lesson.exam) voice.say(spoken, false);
            } else {
                hud.showSubtitle(shown);
                voice.say(spoken, world.incident != null);
            }
        });
    }

    @Override
    public void onViolation(World.Event e) {
        main.post(() -> {
            hud.addToast(e.rule, e.detail, e.detailEn);
            sound.buzz();
            vibrate(e.rule.sev == Rule.Sev.RED ? 450 : 160);
            voice.say(voice.errorText(e.rule, e.detail, e.detailEn), true);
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
        Incident inc = world.incident;
        sound.rpm = active && world.player.engineOn && inc == null ? world.player.rpm : 0;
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
        if (inc != null && inc.truckVisible && inc.truck.emergency) {
            float d = (float) Math.hypot(inc.truck.x - world.player.x, inc.truck.y - world.player.y);
            siren = Math.max(siren, Math.max(0, 1 - d / 160f));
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
        voice.say(voice.resultText(pass, lesson.exam, world.score), true);

        LinearLayout outer = Ui.vbox(this);
        outer.setBackgroundColor(0xF20E1824);
        LinearLayout c = Ui.vbox(this);
        c.setPadding(Ui.dp(this, 22), Ui.dp(this, 14), Ui.dp(this, 22), Ui.dp(this, 10));
        String nm = Prefs.name();
        TextView title = Ui.text(this, pass ? T.t("✅ BAŞARILI", "✅ PASSED") + (nm.isEmpty() ? "" : " – " + nm) : T.t("❌ BAŞARISIZ", "❌ FAILED"), 26, pass ? 0xFF69F0AE : 0xFFFF5252, true);
        c.addView(title);
        if (world.incident != null) {
            c.addView(Ui.text(this, world.incident.type == Incident.TOW
                    ? T.t("🚛 Çok fazla kaza yapıldığı için araç çekiciyle götürüldü.", "🚛 The car was towed away after too many crashes.")
                    : T.t("🚑 Yayaya çarpıldı; yaralı ambulansla hastaneye götürüldü.", "🚑 A pedestrian was hit and taken to hospital by ambulance."), 15, 0xFFFFB74D, true));
        }
        c.addView(Ui.text(this, lesson.title() + "  ·  " + T.t("Puan ", "Score ") + world.score + " / 100  ·  " + T.t("Kırmızı ", "Red ") + world.reds + "  ·  " + T.t("Sarı ", "Yellow ") + world.yellows + "  ·  " + T.t("Mavi ", "Blue ") + world.blues, 15, Ui.TEXT, false));
        TextView rule = Ui.text(this, T.t("Değerlendirme: kırmızı hata sınavı bitirir, iki sarı hata başarısızlıktır, mavi hatalar puan düşürür. 70 ve üzeri puan başarılıdır.",
                "Scoring: a red fault ends the exam, two yellow faults fail it, blue faults cost points. 70 points or more passes."), 12, Ui.SUB, false);
        rule.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        c.addView(rule);
        ArrayList<World.Event> log = world.logCopy();
        if (log.isEmpty() && world.incident == null) {
            c.addView(Ui.text(this, T.t("Hiç hata yapmadınız. Harika sürüş! 🎉", "No faults at all. Great driving! 🎉"), 16, 0xFFA5D6A7, true));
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
            col.addView(Ui.text(this, String.format(Locale.US, "%02d:%02d  ", m, s) + e.rule.sev.label() + T.t(" hata – ", " fault – ") + e.rule.uiTitle(), 15, Ui.TEXT, true));
            String det = e.detail(T.en);
            String ex = e.rule.uiExplain() + (det != null && !det.isEmpty() ? " " + det : "");
            col.addView(Ui.text(this, ex, 13, 0xFFCFD8DC, false));
            col.addView(Ui.text(this, T.t("Dayanak: ", "Legal basis (Türkiye): ") + e.rule.ref, 11, 0xFF90A4AE, false));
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
        Button again = Ui.button(this, T.t("↻ Tekrar Dene", "↻ Try Again"), Ui.BLUE, v -> AdManager.onLevelEnd(this, Prefs.drives(), this::restart));
        Button back = Ui.button(this, T.t("Listeye Dön", "Back to List"), Ui.CARD2, v -> goBack());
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

    private static String capFirst(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase(T.locale()) + s.substring(1);
    }
}
