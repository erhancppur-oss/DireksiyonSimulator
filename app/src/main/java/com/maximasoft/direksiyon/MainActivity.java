package com.maximasoft.direksiyon;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.Lesson;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.ui.MenuIcon;

/**
 * Main menu: top bar (logo, learner, language, settings), the licence switch (B car / A2 motorcycle),
 * a hero card for the exam of the chosen class and a 2 x 3 grid of the other modes.
 */
public class MainActivity extends Screen {
    static final int SURFACE = 0xFF142030, BORDER = 0xFF22324A, MUTED = 0xFF8EA0B5;
    private TextView hello;
    private boolean builtEn;
    private LinearLayout body;
    private android.opengl.GLSurfaceView heroGl;
    static final int HERO = 0xFF0F1C2B;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (BuildConfig.DEBUG && getIntent().getBooleanExtra("shots", false)) shots = true;
        AdManager.gatherConsent(this);
        builtEn = T.en;
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF08111C, 0xFF0D1A29, 0xFF111A2E}));

        // ---- top bar
        LinearLayout bar = Ui.hbox(this);
        bar.setPadding(dp(16), dp(8), dp(12), dp(4));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        bar.addView(logo, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout tcol = Ui.vbox(this);
        tcol.setPadding(dp(10), 0, 0, 0);
        TextView title = Ui.text(this, T.t("Direksiyon Sınavı Simülatörü", "Driving Test Simulator TR"), 17, Color.WHITE, true);
        title.setSingleLine(true);
        tcol.addView(title);
        TextView sub = Ui.text(this, T.t("B otomobil ve A2 motosiklet · Türkiye trafik kuralları", "Class B car and A2 motorcycle · Turkish traffic rules"), 11, MUTED, false);
        sub.setSingleLine(true);
        tcol.addView(sub);
        bar.addView(tcol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        hello = chip("");
        hello.setOnClickListener(v -> askName(false));
        bar.addView(hello);
        bar.addView(space(8));
        String[] langs = {T.t("Sistem", "System"), "Türkçe", "English"};
        TextView lang = chip("🌐  " + langs[Prefs.uiLang()]);
        lang.setOnClickListener(v -> { Prefs.setUiLang((Prefs.uiLang() + 1) % 3); recreate(); });
        bar.addView(lang);
        bar.addView(space(8));
        bar.addView(iconButton(MenuIcon.SETTINGS, v -> startActivity(new Intent(this, SettingsActivity.class))));
        root.addView(bar);

        body = Ui.hbox(this);
        body.setGravity(Gravity.TOP);
        body.setPadding(dp(16), dp(6), dp(16), dp(10));
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        build();
        addBanner();

        if (!Prefs.nameAsked()) root.post(() -> askName(true));
        int dbg = BuildConfig.DEBUG ? getIntent().getIntExtra("debugIncident", 0) : 0;
        if (dbg > 0) startActivity(new Intent(this, DriveActivity.class).putExtra("lesson", getIntent().getStringExtra("lesson")).putExtra("debugIncident", dbg));
        if (BuildConfig.DEBUG && getIntent().hasExtra("open")) open(getIntent().getStringExtra("open"));
    }

    private int dp(float v) { return Ui.dp(this, v); }

    private View space(int w) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(w), 1));
        return v;
    }

    /** Builds the licence switch, the hero card and the grid for the selected class. */
    private void build() {
        body.removeAllViews();
        boolean a2 = Prefs.license() == 1;
        int accent = a2 ? 0xFFFF8F00 : 0xFF2F80ED;

        // ---- left: licence switch + hero card
        LinearLayout left = Ui.vbox(this);
        body.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        LinearLayout seg = Ui.hbox(this);
        GradientDrawable sg = Ui.round(0xFF0E1826, dp(22));
        sg.setStroke(dp(1), BORDER);
        seg.setBackground(sg);
        seg.setPadding(dp(4), dp(4), dp(4), dp(4));
        seg.addView(segment(T.t("B  Otomobil", "B  Car"), MenuIcon.CAR, !a2, 0xFF2F80ED, () -> setLicense(0)), new LinearLayout.LayoutParams(0, dp(36), 1));
        seg.addView(segment(T.t("A2  Motosiklet", "A2  Motorcycle"), MenuIcon.MOTO, a2, 0xFFFF8F00, () -> setLicense(1)), new LinearLayout.LayoutParams(0, dp(36), 1));
        left.addView(seg, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        hp.setMargins(0, dp(8), 0, 0);
        left.addView(hero(a2, accent), hp);

        // ---- right: 2 x 3 grid
        LinearLayout grid = Ui.vbox(this);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.3f);
        gp.setMargins(dp(12), 0, 0, 0);
        body.addView(grid, gp);
        Object[][] items = a2 ? new Object[][]{
                {MenuIcon.CONE, T.t("Pist Çalışması", "Course Practice"), T.t("Slalom, sekiz, denge, U dönüşü, fren", "Slalom, figure 8, balance, U-turn, braking"), 0xFFFF8F00, "pist"},
                {MenuIcon.ROUTE, T.t("A2 Trafik Sınavı", "A2 Road Test"), T.t(Lesson.examCount() + " güzergâh · kask kamerası", Lesson.examCount() + " routes · helmet camera"), 0xFFE53935, "a2exam"},
                {MenuIcon.LESSONS, T.t("Trafikte Dersler", "Lessons in Traffic"), T.t(Lesson.LESSONS.length + " ders motosikletle", Lesson.LESSONS.length + " lessons on the bike"), 0xFF2F80ED, "a2lessons"},
                {MenuIcon.MOTO, T.t("Serbest Sürüş", "Free Ride"), T.t("Şehirde motosikletle dolaşın", "Ride around town"), 0xFF00A88F, "a2free"},
                {MenuIcon.QUIZ, T.t("A2 Teori Soruları", "A2 Theory Quiz"), T.t("Motosiklete özel · rekor ", "Motorcycle questions · best ") + Prefs.quizBestA2() + "/20", 0xFF9B51E0, "a2quiz"},
                {MenuIcon.GUIDE, T.t("A2 Ehliyet Rehberi", "A2 Licence Guide"), T.t("Şartlar, sınav aşamaları, donanım", "Requirements, test stages, gear"), 0xFFF2C94C, "a2guide"}}
                : new Object[][]{
                {MenuIcon.LESSONS, T.t("Derslerle Öğren", "Learn with Lessons"), T.t(Lesson.LESSONS.length + " ders · sesli eğitmen", Lesson.LESSONS.length + " lessons · voice instructor"), 0xFF2F80ED, "lessons"},
                {MenuIcon.FREE, T.t("Serbest Sürüş", "Free Drive"), T.t("Şehirde dilediğiniz gibi sürün", "Drive around town as you like"), 0xFF00A88F, "free"},
                {MenuIcon.QUIZ, T.t("Teori Soruları", "Theory Quiz"), T.t("e-Sınav tarzı · rekor ", "e-exam style · best ") + Prefs.quizBest() + "/20", 0xFF9B51E0, "quiz"},
                {MenuIcon.SIGNS, T.t("Levha Rehberi", "Road Sign Guide"), T.t("Türkiye trafik işaretleri", "Turkish traffic signs"), 0xFFF2994A, "signs"},
                {MenuIcon.CAR, T.t("Araç Seçimi", "Vehicle"), CarSpec.ALL[Prefs.car()].name() + (Prefs.manual() ? T.t(" · manuel", " · manual") : T.t(" · otomatik", " · automatic")), 0xFFE53935, "car"},
                {MenuIcon.INFO, T.t("Hakkında", "About"), T.t("Kaynaklar, mevzuat, sürüm", "Sources, regulations, version"), 0xFF7F8C9D, "sources"}};
        for (int r = 0; r < 3; r++) {
            LinearLayout row = Ui.hbox(this);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
            rp.setMargins(0, r == 0 ? 0 : dp(8), 0, 0);
            grid.addView(row, rp);
            for (int c = 0; c < 2; c++) {
                Object[] it = items[r * 2 + c];
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                cp.setMargins(c == 0 ? 0 : dp(8), 0, 0, 0);
                row.addView(card((int) it[0], (String) it[1], (String) it[2], (int) it[3], (String) it[4]), cp);
            }
        }
    }

    private void setLicense(int v) {
        if (Prefs.license() == v) return;
        Prefs.setLicense(v);
        build();
    }

    private View segment(String label, int icon, boolean on, int accent, Runnable click) {
        LinearLayout s = Ui.hbox(this);
        s.setGravity(Gravity.CENTER);
        if (on) s.setBackground(Ui.round(accent, dp(18)));
        s.addView(new MenuIcon(this, icon, on ? Color.WHITE : MUTED), new LinearLayout.LayoutParams(dp(24), dp(24)));
        TextView t = Ui.text(this, label, 13.5f, on ? Color.WHITE : MUTED, true);
        t.setPadding(dp(6), 0, 0, 0);
        t.setSingleLine(true);
        s.addView(t);
        s.setOnClickListener(v -> click.run());
        return s;
    }

    private View hero(boolean a2, int accent) {
        FrameLayout f = new FrameLayout(this);
        f.setBackground(Ui.round(HERO, dp(20)));
        f.setClipToOutline(true);
        // the selected car / motorcycle turning on a turntable (live 3D)
        if (heroGl != null) heroGl.onPause();
        heroGl = new android.opengl.GLSurfaceView(this);
        heroGl.setEGLContextClientVersion(2);
        heroGl.setEGLConfigChooser(new com.maximasoft.direksiyon.render.DepthConfig());
        com.maximasoft.direksiyon.render.ShowroomRenderer sr = new com.maximasoft.direksiyon.render.ShowroomRenderer();
        int veh = a2 ? (Prefs.carUnlocked(Prefs.motoModel()) ? Prefs.motoModel() : CarSpec.MOTO) : (Prefs.carUnlocked(Prefs.car()) ? Prefs.car() : CarSpec.HATCH);
        sr.model = veh;
        sr.color = CarSpec.PLAYER_COLORS[a2 ? Prefs.motoColor() : Prefs.colorUnlocked(Prefs.color()) ? Prefs.color() : 0];
        sr.bg = new float[]{0x0F / 255f, 0x1C / 255f, 0x2B / 255f};
        sr.floorColor = new float[]{0.13f, 0.18f, 0.25f};
        sr.rimColor = a2 ? new float[]{0.6f, 0.3f, 0.02f} : new float[]{0.1f, 0.3f, 0.6f};
        sr.hero = true;
        heroGl.setRenderer(sr);
        LinearLayout glRow = Ui.hbox(this);
        glRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 0.42f));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.58f);
        gp.setMargins(0, dp(12), dp(12), dp(12));
        glRow.addView(heroGl, gp);
        f.addView(glRow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xFF0F1C2B, 0xE60F1C2B, 0x000F1C2B, 0x000F1C2B}));
        f.addView(shade);
        // vehicle chip: opens the vehicle selection on the matching tab
        boolean manual = a2 ? Prefs.motoManual() && !CarSpec.autoOnly(veh) : Prefs.manual() && !CarSpec.autoOnly(veh);
        TextView chip = Ui.text(this, (a2 ? "🏍  " : "🚗  ") + CarSpec.ALL[veh].name() + (manual ? T.t(" · manuel", " · manual") : T.t(" · otomatik", " · automatic")) + "   ›", 11.5f, Color.WHITE, true);
        chip.setSingleLine(true);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        GradientDrawable cg = Ui.round(0xCC0B1520, dp(14));
        cg.setStroke(dp(1), (accent & 0x00FFFFFF) | 0x99000000);
        chip.setBackground(cg);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));
        FrameLayout.LayoutParams chp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        chp.setMargins(dp(12), 0, dp(14), dp(14));
        chip.setOnClickListener(v -> { press(v); startActivity(new Intent(this, VehicleActivity.class).putExtra("moto", a2)); });
        LinearLayout split = Ui.hbox(this);
        LinearLayout col = Ui.vbox(this);
        col.setGravity(Gravity.CENTER_VERTICAL);
        col.setPadding(dp(16), dp(10), dp(4), dp(10));
        split.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.56f));
        split.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 0.44f));
        TextView tag = Ui.text(this, a2 ? T.t("A2 SINIFI · SINAV ALANI", "CLASS A2 · TEST AREA") : T.t("B SINIFI · MEB SINAVI", "CLASS B · DRIVING TEST"), 10, Color.WHITE, true);
        tag.setLetterSpacing(0.08f);
        tag.setSingleLine(true);
        tag.setBackground(Ui.round(accent, dp(8)));
        tag.setPadding(dp(8), dp(3), dp(8), dp(3));
        LinearLayout tagRow = Ui.hbox(this);
        tagRow.addView(tag);
        col.addView(tagRow);
        TextView t = Ui.text(this, a2 ? T.t("A2 Pist Sınavı", "A2 Course Test") : T.t("Direksiyon Sınavı", "Driving Test"), 22, Color.WHITE, true);
        t.setPadding(0, dp(6), 0, dp(2));
        col.addView(t);
        TextView s = Ui.text(this, a2 ? T.t("Donanım, araç bilgisi ve 7 manevra · kask kamerası",
                "Gear, vehicle check and 7 manoeuvres · helmet camera")
                : T.t(Lesson.examCount() + " sınav senaryosu, resmî değerlendirme formuna göre puanlama", Lesson.examCount() + " exam scenarios scored on the official form"), 11.5f, 0xFFCFD8DC, false);
        s.setMaxLines(3);
        s.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(s);
        TextView stat = Ui.text(this, heroStat(a2), 11.5f, a2 ? 0xFFFFCC80 : 0xFF90CAF9, true);
        stat.setPadding(0, dp(6), 0, dp(8));
        stat.setSingleLine(true);
        stat.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(stat);
        TextView go = Ui.text(this, T.t("Başla  →", "Start  →"), 15, Color.WHITE, true);
        go.setGravity(Gravity.CENTER);
        go.setBackground(Ui.round(a2 ? 0xFFEF6C00 : 0xFFD32F2F, dp(22)));
        go.setPadding(dp(20), dp(8), dp(20), dp(8));
        LinearLayout foot = Ui.hbox(this);
        foot.addView(go);
        col.addView(foot);
        f.addView(split, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        f.addView(chip, chp);
        f.setOnClickListener(v -> { press(v); open(a2 ? "a2pist" : "exam"); });
        return f;
    }

    private String heroStat(boolean a2) {
        if (a2) {
            int best = Prefs.bestScore(MotoActivity.resultId(-1));
            if (best < 0) return T.t("Henüz denenmedi", "Not tried yet");
            return (Prefs.passed(MotoActivity.resultId(-1)) ? T.t("✔ Geçildi", "✔ Passed") : T.t("✘ Geçilmedi", "✘ Not passed yet")) + T.t("  ·  en iyi ", "  ·  best ") + best;
        }
        int passed = 0;
        for (int i = 0; i < Lesson.examCount(); i++) if (Prefs.passed("sinav" + i)) passed++;
        return T.t("Geçilen sınav: ", "Exams passed: ") + passed + "/" + Lesson.examCount() + "   ·   " + T.t("Sürüş: ", "Drives: ") + Prefs.drives();
    }

    private View card(int icon, String title, String sub, int accent, String key) {
        LinearLayout t = Ui.hbox(this);
        GradientDrawable g = Ui.round(SURFACE, dp(16));
        g.setStroke(dp(1), BORDER);
        t.setBackground(g);
        t.setPadding(dp(12), dp(6), dp(8), dp(6));
        FrameLayout ib = new FrameLayout(this);
        ib.setBackground(Ui.round((accent & 0x00FFFFFF) | 0x2E000000, dp(12)));
        ib.addView(new MenuIcon(this, icon, accent));
        t.addView(ib, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout col = Ui.vbox(this);
        col.setPadding(dp(12), 0, dp(4), 0);
        TextView tt = Ui.text(this, title, 14.5f, Color.WHITE, true);
        tt.setSingleLine(true);
        tt.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(tt);
        TextView st = Ui.text(this, sub, 11.5f, MUTED, false);
        st.setMaxLines(2);
        st.setEllipsize(TextUtils.TruncateAt.END);
        st.setTypeface(Typeface.DEFAULT);
        col.addView(st);
        t.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        t.addView(Ui.text(this, "›", 22, 0xFF5B6B7E, true));
        t.setOnClickListener(v -> { press(v); open(key); });
        return t;
    }

    private void press(View v) {
        v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(60)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()).start();
    }

    private TextView chip(String s) {
        TextView t = Ui.text(this, s, 12.5f, Ui.TEXT, true);
        GradientDrawable g = Ui.round(0x14FFFFFF, dp(18));
        g.setStroke(dp(1), BORDER);
        t.setBackground(g);
        t.setPadding(dp(12), dp(7), dp(12), dp(7));
        t.setSingleLine(true);
        return t;
    }

    private View iconButton(int icon, View.OnClickListener l) {
        FrameLayout f = new FrameLayout(this);
        GradientDrawable g = Ui.round(0x14FFFFFF, dp(20));
        g.setStroke(dp(1), BORDER);
        f.setBackground(g);
        f.addView(new MenuIcon(this, icon, Ui.TEXT));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        f.setOnClickListener(l);
        return f;
    }

    @Override
    protected void onPause() {
        if (heroGl != null) heroGl.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (builtEn != T.en) { recreate(); return; }
        String n = Prefs.name();
        hello.setText(n.isEmpty() ? T.t("👤  Adınızı ekleyin", "👤  Add your name") : "👤  " + n);
        if (body != null) build();
    }

    /** Asks for the learner's name; the instructor uses it to address them. */
    private void askName(boolean first) {
        EditText in = new EditText(this);
        in.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        in.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
        in.setText(Prefs.name());
        in.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI | android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        in.setSingleLine(true);
        in.setHint(T.t("Adınız", "Your name"));
        in.setTextColor(Ui.TEXT);
        in.setHintTextColor(Ui.SUB);
        LinearLayout box = Ui.vbox(this);
        box.setPadding(dp(20), dp(4), dp(20), 0);
        box.addView(Ui.text(this, T.t("Eğitmeniniz size adınızla hitap edecek.", "Your instructor will call you by your name."), 14, Ui.SUB, false));
        box.addView(in);
        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(first ? T.t("Hoş geldiniz! Adınız nedir?", "Welcome! What's your name?") : T.t("Adınız", "Your name"))
                .setView(box)
                .setPositiveButton(T.t("Kaydet", "Save"), (d, w) -> {
                    Prefs.setName(in.getText().toString());
                    onResume();
                })
                .setNegativeButton(first ? T.t("Atla", "Skip") : T.t("Vazgeç", "Cancel"), (d, w) -> Prefs.setNameAsked())
                .create();
        dlg.setOnDismissListener(d -> { Prefs.setNameAsked(); Ui.immersive(this); });
        dlg.show();
    }

    private void open(String key) {
        Intent i;
        switch (key) {
            case "lessons": i = new Intent(this, LessonsActivity.class); break;
            case "exam": i = new Intent(this, LessonsActivity.class).putExtra("exam", true); break;
            case "free": i = new Intent(this, DriveActivity.class).putExtra("lesson", "serbest"); break;
            case "quiz": i = new Intent(this, QuizActivity.class); break;
            case "signs": i = new Intent(this, SignsActivity.class); break;
            case "car": i = new Intent(this, VehicleActivity.class).putExtra("moto", false); break;
            case "moto": i = new Intent(this, VehicleActivity.class).putExtra("moto", true); break;
            case "settings": i = new Intent(this, SettingsActivity.class); break;
            case "a2pist": i = new Intent(this, MotoActivity.class); break;
            case "pist": i = new Intent(this, LessonsActivity.class).putExtra("pist", true); break;
            case "a2exam": i = new Intent(this, LessonsActivity.class).putExtra("moto", true).putExtra("exam", true); break;
            case "a2lessons": i = new Intent(this, LessonsActivity.class).putExtra("moto", true); break;
            case "a2free": i = new Intent(this, DriveActivity.class).putExtra("lesson", "a2_serbest"); break;
            case "a2quiz": i = new Intent(this, QuizActivity.class).putExtra("moto", true); break;
            case "a2guide": i = new Intent(this, A2GuideActivity.class); break;
            default: i = new Intent(this, SourcesActivity.class); break;
        }
        startActivity(i);
    }
}
