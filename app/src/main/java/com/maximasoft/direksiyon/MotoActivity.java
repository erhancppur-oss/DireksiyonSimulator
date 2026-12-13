package com.maximasoft.direksiyon;

import android.content.Intent;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

import com.maximasoft.direksiyon.audio.Instructor;
import com.maximasoft.direksiyon.audio.SoundEngine;
import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.MotoTrack;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.render.MotoTrackRenderer;
import com.maximasoft.direksiyon.ui.MotoHud;

import java.util.ArrayList;
import java.util.Collections;

/**
 * A2 motorcycle course (pist): protective gear, vehicle-knowledge questions, then the manoeuvres.
 * Extras: "stage" = practise one manoeuvre (-1 or absent = the full exam course).
 */
public class MotoActivity extends AppCompatActivity implements MotoTrack.Listener, MotoHud.Host {
    private MotoTrack track;
    private MotoTrackRenderer renderer;
    private MotoHud hud;
    private GLSurfaceView glView;
    private FrameLayout frame;
    private View overlay;
    private SoundEngine sound;
    private Instructor voice;
    private boolean started, reported;
    private int only;
    private int knowledgeWrong;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable audioTick = new Runnable() {
        @Override
        public void run() {
            if (sound != null && track != null) {
                boolean active = started && !reported && !renderer.paused;
                sound.rpm = active && track.engineOn ? track.rpm : 0;
                sound.load = track.throttle;
            }
            main.postDelayed(this, 50);
        }
    };

    public static String resultId(int stage) { return stage < 0 ? "a2_pist" : "a2_pist" + stage; }

    private int bike;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Prefs.init(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        only = getIntent().getIntExtra("stage", -1);
        track = new MotoTrack(only < 0, only);
        bike = Prefs.carUnlocked(Prefs.motoModel()) ? Prefs.motoModel() : CarSpec.MOTO;
        track.auto = !Prefs.motoManual() || CarSpec.autoOnly(bike);
        track.listener = this;
        frame = new FrameLayout(this);
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setEGLConfigChooser(new com.maximasoft.direksiyon.render.DepthConfig());
        renderer = new MotoTrackRenderer(track, CarSpec.PLAYER_COLORS[Prefs.motoColor()], bike);
        renderer.camMode = Prefs.motoCamera();
        renderer.guide = only >= 0;
        glView.setRenderer(renderer);
        frame.addView(glView);
        hud = new MotoHud(this, track, renderer, this);
        frame.addView(hud);
        setContentView(frame);
        sound = new SoundEngine();
        sound.enabled = Prefs.sfx();
        sound.moto = true;
        sound.start();
        voice = new Instructor(this, Prefs.persona(), Prefs.dialect(), Prefs.speechSpeed(), Prefs.voiceName(), Prefs.toneFactor(), i -> { });
        voice.enabled = Prefs.voice();
        voice.name = Prefs.name();
        showGear();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (reported || !started) finish();
                else if (overlay == null) showPause();
                else resume();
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

    private void setOverlay(View v) {
        if (overlay != null) frame.removeView(overlay);
        overlay = null;
        if (v == null) return;
        FrameLayout holder = new FrameLayout(this);
        holder.setBackgroundColor(0x99000000);
        holder.setClickable(true);
        ScrollView sv = new ScrollView(this);
        sv.addView(v);
        holder.addView(sv, new FrameLayout.LayoutParams(Math.min(Ui.dp(this, 640), getResources().getDisplayMetrics().widthPixels - Ui.dp(this, 40)),
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        frame.addView(holder);
        overlay = holder;
    }

    private void speak(String tr, String en, boolean flush) {
        main.post(() -> voice.say(voice.pick(tr, en), flush));
    }

    /** Step 1: protective gear (without it the candidate is not examined). */
    private void showGear() {
        LinearLayout c = card();
        c.addView(Ui.text(this, T.t("🏍️  A2 Pist Sınavı – Koruyucu Donanım", "🏍️  A2 Course – Protective Gear"), 21, Ui.TEXT, true));
        TextView info = Ui.text(this, T.t("Sınav alanına tam donanımla çıkılır; kaskı olmayan aday sınava alınmaz. Hepsini giyin:",
                "Riders enter the test area fully equipped; a candidate without a helmet is not examined. Put everything on:"), 14, 0xFFCFD8DC, false);
        info.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 8));
        c.addView(info);
        String[][] items = {
                {"⛑️", T.t("Kask + kask kamerası", "Helmet + helmet camera")},
                {"🧤", T.t("Eldiven", "Gloves")},
                {"🧥", T.t("Korumalı mont", "Armoured jacket")},
                {"🦵", T.t("Dizlik", "Knee pads")},
                {"💪", T.t("Dirseklik", "Elbow pads")},
                {"🥾", T.t("Bilekleri kapatan bot", "Boots covering the ankles")}};
        boolean[] on = new boolean[items.length];
        Button go = Ui.button(this, T.t("Devam ▶", "Continue ▶"), Ui.CARD2, v -> { });
        LinearLayout grid = Ui.vbox(this);
        LinearLayout row = null;
        for (int i = 0; i < items.length; i++) {
            if (i % 2 == 0) { row = Ui.hbox(this); grid.addView(row); }
            final int k = i;
            Button chip = Ui.button(this, items[i][0] + "  " + items[i][1], Ui.CARD, v -> { });
            chip.setTextSize(14);
            chip.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            chip.setOnClickListener(v -> {
                on[k] = !on[k];
                chip.setText((on[k] ? "✔ " : "") + items[k][0] + "  " + items[k][1]);
                chip.setBackground(Ui.round(on[k] ? 0xFF2E7D32 : Ui.CARD, Ui.dp(this, 14)));
                boolean all = true;
                for (boolean x : on) all &= x;
                go.setBackground(Ui.round(all ? Ui.GREEN : Ui.CARD2, Ui.dp(this, 14)));
                go.setTag(all);
                sound.click();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1);
            lp.setMargins(Ui.dp(this, 3), Ui.dp(this, 3), Ui.dp(this, 3), Ui.dp(this, 3));
            row.addView(chip, lp);
        }
        c.addView(grid);
        LinearLayout bottom = Ui.hbox(this);
        bottom.setGravity(Gravity.END);
        bottom.setPadding(0, Ui.dp(this, 12), 0, 0);
        bottom.addView(Ui.button(this, T.t("Vazgeç", "Cancel"), Ui.CARD2, v -> finish()));
        bottom.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 10), 1));
        go.setOnClickListener(v -> {
            if (!Boolean.TRUE.equals(go.getTag())) {
                speak("Önce tüm koruyucu donanımı giyin.", "Put on all of the protective gear first.", true);
                return;
            }
            track.helmet = true;
            track.gearOn = true;
            if (track.exam) showKnowledge(0, pickQuestions());
            else showBrief();
        });
        bottom.addView(go);
        c.addView(bottom);
        setOverlay(c);
        speak("A2 motosiklet sınavına hoş geldiniz. Önce koruyucu donanımınızı giyin.", "Welcome to the A2 motorcycle test. First put on your protective gear.", true);
    }

    // vehicle knowledge (araç bilgisi): {question, correct, wrong, wrong} in TR and EN
    static final String[][] KNOW_TR = {
            {"Ön fren hangi kumandayla kullanılır?", "Sağ eldeki fren koluyla", "Sol eldeki kolla", "Sol ayak pedalıyla"},
            {"Debriyaj kolu nerededir?", "Sol elde", "Sağ elde", "Sağ ayakta"},
            {"Vites nasıl değiştirilir?", "Sol ayak pedalıyla: 1. vites aşağı, diğerleri yukarı", "Sağ eldeki düğmeyle", "Sağ ayak pedalıyla"},
            {"Arka fren hangi kumandadır?", "Sağ ayak pedalı", "Sol el kolu", "Sol ayak pedalı"},
            {"Acil durumda motoru hemen durdurmak için ne kullanılır?", "Sağ eldeki kırmızı motor kesme düğmesi", "Korna düğmesi", "Selektör"},
            {"Lastik basıncı ne zaman kontrol edilir?", "Sürüşten önce, lastikler soğukken", "Uzun sürüşten hemen sonra", "Yalnız muayenede"},
            {"Göstergedeki yeşil N ışığı neyi gösterir?", "Vitesin boşta olduğunu", "Yakıtın azaldığını", "Yağ basıncının düştüğünü"},
            {"Yan sehpa açıkken vitese takılırsa ne olur?", "Güvenlik şalteri motoru durdurur", "Motosiklet daha hızlı kalkar", "Hiçbir şey olmaz"},
            {"Zincir için doğru olan hangisidir?", "Üreticinin önerdiği boşlukta, yağlı ve temiz olmalı", "Tamamen gergin olmalı", "Hiç yağlanmamalı"},
            {"Otomatik vitesli scooterda arka fren nerededir?", "Sol eldeki fren kolunda", "Sağ ayak pedalında", "Sol ayak pedalında"},
            {"Otomatik vitesli motosiklette kalkış nasıl yapılır?", "Sehpa kalkık ve D seçiliyken fren bırakılıp gaz verilir", "Debriyaj bırakılarak", "Vites pedalına basılarak"}};
    static final String[][] KNOW_EN = {
            {"Which control works the front brake?", "The lever at the right hand", "The lever at the left hand", "The left foot pedal"},
            {"Where is the clutch lever?", "At the left hand", "At the right hand", "At the right foot"},
            {"How do you change gear?", "With the left foot lever: 1st down, the others up", "With a button at the right hand", "With the right foot pedal"},
            {"Which control is the rear brake?", "The right foot pedal", "The left hand lever", "The left foot lever"},
            {"How do you stop the engine at once in an emergency?", "The red engine kill switch at the right hand", "The horn button", "The headlight flasher"},
            {"When do you check the tyre pressure?", "Before riding, with cold tyres", "Right after a long ride", "Only at the inspection"},
            {"What does the green N light show?", "The gearbox is in neutral", "Low fuel", "Low oil pressure"},
            {"What happens if you select a gear with the side stand down?", "The safety switch stops the engine", "The bike pulls away faster", "Nothing"},
            {"Which is right for the chain?", "Slack as specified by the maker, clean and oiled", "As tight as possible", "Never oiled"},
            {"Where is the rear brake on an automatic scooter?", "The lever at the left hand", "The right foot pedal", "The left foot pedal"},
            {"How do you move off on an automatic motorcycle?", "Stand up and D selected: release the brake and open the throttle", "By releasing the clutch", "By pressing the gear pedal"}};

    private int[] pickQuestions() {
        ArrayList<Integer> l = new ArrayList<>();
        int[] pool = track.auto ? new int[]{0, 4, 5, 7, 9, 10} : new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
        for (int i : pool) l.add(i);
        Collections.shuffle(l);
        return new int[]{l.get(0), l.get(1), l.get(2)};
    }

    /** Step 2 (exam): three vehicle-knowledge questions, as the examiner asks at the start. */
    private void showKnowledge(int n, int[] qs) {
        if (n >= qs.length) { showBrief(); return; }
        String[] q = T.en ? KNOW_EN[qs[n]] : KNOW_TR[qs[n]];
        LinearLayout c = card();
        c.addView(Ui.text(this, T.t("Araç Bilgisi ", "Vehicle Knowledge ") + (n + 1) + "/3", 14, 0xFFFFD54F, true));
        TextView qt = Ui.text(this, q[0], 19, Ui.TEXT, true);
        qt.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 10));
        c.addView(qt);
        ArrayList<Integer> order = new ArrayList<>();
        order.add(1); order.add(2); order.add(3);
        Collections.shuffle(order);
        for (int k : order) {
            Button o = Ui.button(this, q[k], Ui.CARD2, v -> {
                boolean ok = k == 1;
                if (!ok) knowledgeWrong++;
                sound.click();
                say(ok ? "Doğru." : "Yanlış. Doğrusu: " + KNOW_TR[qs[n]][1] + ".", ok ? "Correct." : "Wrong. The answer is: " + KNOW_EN[qs[n]][1] + ".", true);
                main.postDelayed(() -> showKnowledge(n + 1, qs), ok ? 600 : 1800);
                v.setBackground(Ui.round(ok ? Ui.GREEN : Ui.RED, Ui.dp(this, 14)));
            });
            o.setTextSize(15);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(o, lp);
        }
        setOverlay(c);
        if (n == 0) speak("Sınav görevlisi önce araç bilgisi soruyor. " + KNOW_TR[qs[0]][0], "The examiner first asks about the vehicle. " + KNOW_EN[qs[0]][0], true);
        else say(KNOW_TR[qs[n]][0], KNOW_EN[qs[n]][0], false);
    }

    /** Step 3: what to do; controls. */
    private void showBrief() {
        LinearLayout c = card();
        if (only >= 0) {
            c.addView(Ui.text(this, "🏍️  " + MotoTrack.name(only), 22, Ui.TEXT, true));
            TextView b = Ui.text(this, MotoTrack.brief(only, T.en), 15, 0xFFCFD8DC, false);
            b.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
            c.addView(b);
            c.addView(Ui.text(this, T.t("💡 Çalışma modunda yerdeki mavi noktalar ideal çizgiyi gösterir.", "💡 In practice mode the blue dots on the ground show the ideal line."), 13, 0xFFFFE082, false));
        } else {
            c.addView(Ui.text(this, T.t("🏍️  A2 Pist Sınavı", "🏍️  A2 Course Test"), 22, Ui.TEXT, true));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < MotoTrack.STAGES; i++) sb.append(i + 1).append(". ").append(MotoTrack.name(i)).append(i < MotoTrack.STAGES - 1 ? "   " : "");
            TextView b = Ui.text(this, sb.toString(), 14, 0xFFFFE082, true);
            b.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));
            c.addView(b);
            c.addView(Ui.text(this, T.t("Koniye çarpmak, ayağı yere koymak, çizgi ya da alan dışına çıkmak o manevrayı başarısız yapar; pist bölümünü geçemeyen aday trafiğe çıkamaz.",
                    "Hitting a cone, putting a foot down or leaving a line or area fails that manoeuvre; a candidate who fails the course does not go on to the road section."), 14, 0xFFCFD8DC, false));
            if (knowledgeWrong > 0) c.addView(Ui.text(this, T.t("Araç bilgisi: ", "Vehicle knowledge: ") + (3 - knowledgeWrong) + "/3 " + T.t("doğru", "correct"), 13, 0xFFFFB74D, true));
        }
        TextView how = track.auto ? Ui.text(this, T.t("Kontroller (otomatik vites): sol başparmak GİDON çubuğunu kaydırır; ARKA FREN (sol el), MARŞ ve SEHPA solda. Sağda GAZ, ÖN FREN ve D / N düğmesi. "
                + "Kalkış: N konumunda MARŞ → SEHPA'yı kaldır → ▲ ile D → freni bırak, gaz ver.",
                "Controls (automatic): the left thumb slides the HANDLEBAR bar; REAR BRAKE (left hand), START and STAND on the left. On the right: THROTTLE, FRONT BRAKE and the D / N switch. "
                + "Move off: START in N → fold the STAND → press ▲ for D → release the brake and open the throttle."), 12, Ui.SUB, false)
                : Ui.text(this, T.t("Kontroller: sol başparmak GİDON çubuğunu kaydırır; DEBRİYAJ (sol el), MARŞ ve SEHPA solda. Sağda GAZ, ÖN FREN, ARKA FREN ve VİTES (▲ yukarı / ▼ aşağı: 1-N-2-3-4-5-6). "
                + "Kalkış: boşta MARŞ → SEHPA'yı kaldır → DEBRİYAJ'ı basılı tutup ▼ ile 1. vites → debriyajı bırak, gaz ver.",
                "Controls: the left thumb slides the HANDLEBAR bar; CLUTCH (left hand), START and STAND on the left. On the right: THROTTLE, FRONT BRAKE, REAR BRAKE and GEAR (▲ up / ▼ down: 1-N-2-3-4-5-6). "
                + "Move off: START in neutral → fold the STAND → hold the CLUTCH and press ▼ for 1st → release the clutch and open the throttle."), 12, Ui.SUB, false);
        how.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        c.addView(how);
        LinearLayout row = Ui.hbox(this);
        row.setGravity(Gravity.END);
        row.addView(Ui.button(this, T.t("Vazgeç", "Cancel"), Ui.CARD2, v -> finish()));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 10), 1));
        row.addView(Ui.button(this, only < 0 ? T.t("Sınava Başla ▶", "Start the Test ▶") : T.t("Başla ▶", "Start ▶"), only < 0 ? Ui.RED : Ui.BLUE, v -> {
            started = true;
            track.start();
            resume();
        }));
        c.addView(row);
        setOverlay(c);
    }

    private void resume() {
        setOverlay(null);
        renderer.paused = false;
        Ui.immersive(this);
    }

    // ------------------------------------------------------------------ HUD host
    @Override
    public void onPauseRequested() { if (started && !reported && overlay == null) showPause(); }

    @Override
    protected void onPause() {
        glView.onPause();
        if (started && !reported && overlay == null) showPause();
        if (voice != null) voice.stop();
        super.onPause();
    }

    private void showPause() {
        renderer.paused = true;
        LinearLayout c = card();
        c.addView(Ui.text(this, T.t("Duraklatıldı", "Paused"), 22, Ui.TEXT, true));
        LinearLayout row = Ui.hbox(this);
        row.setPadding(0, Ui.dp(this, 12), 0, 0);
        row.addView(Ui.button(this, T.t("▶ Devam", "▶ Resume"), Ui.GREEN, v -> resume()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("↻ Yeniden Başla", "↻ Restart"), Ui.BLUE, v -> restart()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("Çıkış", "Quit"), Ui.RED, v -> finish()), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        c.addView(row);
        setOverlay(c);
    }

    private void restart() {
        startActivity(new Intent(this, MotoActivity.class).putExtra("stage", only));
        finish();
    }

    @Override
    public void onCamera() {
        renderer.camMode = (renderer.camMode + 1) % 3;
        Prefs.setMotoCamera(renderer.camMode);
    }

    @Override
    public void click() { sound.click(); }

    // ------------------------------------------------------------------ track events (GL thread)
    @Override
    public void say(String tr, String en, boolean flush) { speak(tr, en, flush); }

    @Override
    public void fault(MotoTrack.Fault f) {
        main.post(() -> {
            hud.toast(f);
            sound.buzz();
            voice.say(voice.pick(f.tr, f.en), true);
        });
    }

    @Override
    public void stageChanged(int stage) {
        main.post(() -> {
            String tr = (only < 0 ? (stage + 1) + ". aşama: " : "") + MotoTrack.name(stage, false) + ". " + MotoTrack.brief(stage, false);
            String en = (only < 0 ? "Stage " + (stage + 1) + ": " : "") + MotoTrack.name(stage, true) + ". " + MotoTrack.brief(stage, true);
            voice.say(voice.pick(tr, en), true);
        });
    }

    @Override
    public void finished() {
        main.post(this::showReport);
    }

    private void showReport() {
        if (reported) return;
        reported = true;
        renderer.paused = true;
        int minor = 0;
        for (MotoTrack.Fault f : track.faults) if (!f.fail) minor++;
        int score = Math.max(0, 100 - track.failedCount() * 25 - minor * 5 - knowledgeWrong * 5);
        boolean pass = track.passed;
        Prefs.saveResult(resultId(only), score, pass);
        LinearLayout c = card();
        c.addView(Ui.text(this, pass ? T.t("✔ Pist bölümünü geçtiniz!", "✔ You passed the course!") : T.t("✘ Pist bölümü başarısız", "✘ Course failed"), 23, pass ? 0xFF81C784 : 0xFFFF8A80, true));
        c.addView(Ui.text(this, T.t("Puan: ", "Score: ") + score + "   ·   " + T.t("Süre: ", "Time: ") + (int) track.time / 60 + ":" + String.format(java.util.Locale.US, "%02d", (int) track.time % 60), 15, Ui.SUB, false));
        int from = only < 0 ? 0 : only, to = only < 0 ? MotoTrack.STAGES - 1 : only;
        for (int i = from; i <= to; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append(track.stageFailed[i] ? "✘ " : track.stageDone[i] ? "✔ " : "– ").append(MotoTrack.name(i));
            for (MotoTrack.Fault f : track.faults) if (f.stage == i) sb.append("\n     • ").append(f.text(T.en));
            if (i == MotoTrack.ACCEL && track.speedAt30 >= 0) sb.append(T.t("\n     30 m'deki hız: ", "\n     Speed at 30 m: ")).append(Math.round(track.speedAt30)).append(T.t(" km/s", " km/h"));
            if (i == MotoTrack.BRAKE && track.stopDistance >= 0) sb.append(T.t("\n     Durma mesafesi: ", "\n     Stopping distance: ")).append(String.format(java.util.Locale.US, "%.1f m", track.stopDistance));
            TextView t = Ui.text(this, sb.toString(), 14, track.stageFailed[i] ? 0xFFFF8A80 : 0xFFECEFF1, false);
            t.setPadding(0, Ui.dp(this, 5), 0, 0);
            c.addView(t);
        }
        if (only < 0) c.addView(padded(Ui.text(this, pass ? T.t("Gerçek sınavda şimdi akan trafik bölümüne geçilir: menüden \"A2 Trafik Sınavı\"nı deneyin.",
                "In the real test you would now ride in traffic: try the \"A2 Road Test\" from the menu.")
                : T.t("Gerçek sınavda pist bölümünü geçemeyen aday trafiğe çıkamaz. Manevraları \"Pist Çalışması\"nda tek tek çalışın.",
                "In the real test a candidate who fails the course does not ride in traffic. Practise the manoeuvres one by one in \"Course Practice\"."), 13, 0xFFFFE082, false)));
        LinearLayout row = Ui.hbox(this);
        row.setPadding(0, Ui.dp(this, 12), 0, 0);
        row.addView(Ui.button(this, T.t("↻ Tekrar Dene", "↻ Try Again"), Ui.BLUE, v -> AdManager.onLevelEnd(this, Prefs.drives(), this::restart)), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        row.addView(new View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("Menü", "Menu"), Ui.CARD2, v -> AdManager.onLevelEnd(this, Prefs.drives(), this::finish)), new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1));
        c.addView(row);
        setOverlay(c);
        voice.say(voice.pick(pass ? "Tebrikler, pist bölümünü geçtiniz." : "Pist bölümü başarısız. Hatalı manevraları çalışıp tekrar deneyin.",
                pass ? "Well done, you passed the course." : "Course failed. Practise the manoeuvres you missed and try again."), true);
    }

    private View padded(View v) {
        v.setPadding(0, Ui.dp(this, 10), 0, 0);
        return v;
    }

    // ------------------------------------------------------------------ lifecycle
    @Override
    protected void onResume() {
        super.onResume();
        glView.onResume();
        Ui.immersive(this);
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        if (sound != null) sound.stop();
        if (voice != null) voice.shutdown();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) Ui.immersive(this);
    }
}
