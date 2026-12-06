package com.maximasoft.direksiyon;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.engine.Lesson;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.ui.MenuArtView;

/** Main menu: greeting, language chip, two hero cards and a grid of tiles. */
public class MainActivity extends Screen {
    private TextView hello;
    private boolean builtEn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        AdManager.gatherConsent(this);
        builtEn = T.en;

        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF0B1826, 0xFF12263D, 0xFF1A1F3A});
        root.setBackground(bg);

        LinearLayout content = Ui.hbox(this);
        content.setGravity(Gravity.TOP);
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout left = Ui.vbox(this);
        left.setPadding(Ui.dp(this, 20), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 8));
        scroll.addView(left);
        content.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.45f));

        // ---- top bar: title + greeting, language + settings chips
        LinearLayout top = Ui.hbox(this);
        LinearLayout titles = Ui.vbox(this);
        hello = Ui.text(this, "", 13, 0xFF80CBC4, true);
        hello.setOnClickListener(v -> askName(false));
        titles.addView(hello);
        titles.addView(Ui.text(this, T.t("Direksiyon Sınavı Simülatörü", "Driving Test Simulator"), 22, Ui.TEXT, true));
        top.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        String[] langs = {T.t("🌐 Sistem", "🌐 System"), "🌐 Türkçe", "🌐 English"};
        TextView lang = chip(langs[Prefs.uiLang()]);
        lang.setOnClickListener(v -> {
            Prefs.setUiLang((Prefs.uiLang() + 1) % 3);
            recreate();
        });
        top.addView(lang);
        TextView gear = chip("⚙️");
        gear.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gp.setMargins(Ui.dp(this, 8), 0, 0, 0);
        top.addView(gear, gp);
        left.addView(top);
        TextView sub = Ui.text(this, T.t("Türkiye trafik kuralları · MEB direksiyon sınavı kriterleri", "Turkish traffic rules · official Turkish driving-test criteria"), 12, Ui.SUB, false);
        sub.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 10));
        left.addView(sub);

        // ---- hero cards
        LinearLayout heroes = Ui.hbox(this);
        heroes.addView(tile("📝", T.t("Direksiyon Sınavı", "Driving Test"),
                T.t(Lesson.examCount() + " farklı sınav senaryosu", Lesson.examCount() + " exam scenarios"), 0xFFE53935, 0xFF8E1B3A, true, "exam"), weight(1, 92));
        heroes.addView(tile("📚", T.t("Derslerle Öğren", "Learn with Lessons"),
                T.t("Adım adım eğitmenli dersler", "Step-by-step guided lessons"), 0xFF1E88E5, 0xFF283593, true, "lessons"), weight(1, 92));
        left.addView(heroes);

        // ---- tiles
        String[][] items = {
                {"🚗", T.t("Serbest Sürüş", "Free Drive"), T.t("Şehirde dolaş", "Roam the city"), "free"},
                {"❓", T.t("Teori Soruları", "Theory Quiz"), T.t("Rekor ", "Best ") + Prefs.quizBest() + "/20", "quiz"},
                {"🛑", T.t("Levha Rehberi", "Road Signs"), T.t("Türkiye levhaları", "Turkish signs"), "signs"},
                {"🚙", T.t("Araç Seçimi", "Vehicles"), T.t("Araç ve renk", "Car and colour"), "car"},
                {"🎙️", T.t("Ses ve Dil", "Voice & Language"), T.t("Eğitmen ve dil", "Instructor, language"), "settings"},
                {"📖", T.t("Kaynaklar", "Sources"), T.t("Mevzuat", "Regulations"), "sources"}};
        int[][] cols = {{0xFF00897B, 0xFF00574B}, {0xFF8E24AA, 0xFF4A148C}, {0xFFF57C00, 0xFFB23C17}, {0xFF546E7A, 0xFF263238},
                {0xFF3949AB, 0xFF1A237E}, {0xFF6D4C41, 0xFF3E2723}};
        for (int r = 0; r < 2; r++) {
            LinearLayout row = Ui.hbox(this);
            for (int c = 0; c < 3; c++) {
                int i = r * 3 + c;
                row.addView(tile(items[i][0], items[i][1], items[i][2], cols[i][0], cols[i][1], false, items[i][3]), weight(1, 66));
            }
            left.addView(row);
        }
        TextView stats = Ui.text(this, T.t("Tamamlanan sürüş: ", "Drives completed: ") + Prefs.drives() + "   ·   " + T.t("Hakkında ›", "About ›"), 12, Ui.SUB, false);
        stats.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), 0, 0);
        stats.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
        left.addView(stats);

        // ---- illustration in a rounded frame
        FrameLayout artBox = new FrameLayout(this);
        artBox.setBackground(Ui.round(0xFF0F1C2B, Ui.dp(this, 22)));
        artBox.setClipToOutline(true);
        artBox.addView(new MenuArtView(this));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        ap.setMargins(Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 10));
        content.addView(artBox, ap);
        addBanner();

        if (!Prefs.nameAsked()) root.post(() -> askName(true));
        int dbg = BuildConfig.DEBUG ? getIntent().getIntExtra("debugIncident", 0) : 0;
        if (dbg > 0) startActivity(new Intent(this, DriveActivity.class).putExtra("lesson", getIntent().getStringExtra("lesson")).putExtra("debugIncident", dbg));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (builtEn != T.en) { recreate(); return; }
        String n = Prefs.name();
        hello.setText(n.isEmpty() ? T.t("Merhaba! 👋  (adınızı ekleyin ✎)", "Hello! 👋  (add your name ✎)") : T.t("Merhaba, ", "Hello, ") + n + " 👋  ✎");
    }

    private LinearLayout.LayoutParams weight(float w, int hDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, hDp), w);
        p.setMargins(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        return p;
    }

    private TextView chip(String s) {
        TextView t = Ui.text(this, s, 13, Ui.TEXT, true);
        GradientDrawable g = Ui.round(0x33FFFFFF, Ui.dp(this, 18));
        g.setStroke(Ui.dp(this, 1), 0x55FFFFFF);
        t.setBackground(g);
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 7), Ui.dp(this, 12), Ui.dp(this, 7));
        return t;
    }

    private View tile(String icon, String title, String sub, int c1, int c2, boolean hero, String key) {
        LinearLayout t = Ui.hbox(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(Ui.dp(this, hero ? 20 : 16));
        t.setBackground(g);
        t.setElevation(Ui.dp(this, 3));
        t.setPadding(Ui.dp(this, hero ? 12 : 8), Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 4));
        TextView ic = Ui.text(this, icon, hero ? 24 : 17, Color.WHITE, false);
        ic.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0x33FFFFFF);
        ic.setBackground(circle);
        int d = Ui.dp(this, hero ? 46 : 34);
        t.addView(ic, new LinearLayout.LayoutParams(d, d));
        LinearLayout col = Ui.vbox(this);
        col.setPadding(Ui.dp(this, hero ? 10 : 7), 0, 0, 0);
        TextView tt = Ui.text(this, title, hero ? 16 : 13, Color.WHITE, true);
        tt.setMaxLines(2);
        col.addView(tt);
        TextView st = Ui.text(this, sub, hero ? 11.5f : 10f, 0xDDFFFFFF, false);
        st.setMaxLines(hero ? 2 : 1);
        st.setEllipsize(android.text.TextUtils.TruncateAt.END);
        st.setTypeface(Typeface.DEFAULT);
        col.addView(st);
        t.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        t.setClickable(true);
        t.setOnClickListener(v -> {
            v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(60)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(90).start()).start();
            open(key);
        });
        return t;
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
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 4), Ui.dp(this, 20), 0);
        TextView msg = Ui.text(this, T.t("Eğitmeniniz size adınızla hitap edecek.", "Your instructor will call you by your name."), 14, Ui.SUB, false);
        box.addView(msg);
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
            case "car": i = new Intent(this, VehicleActivity.class); break;
            case "settings": i = new Intent(this, SettingsActivity.class); break;
            default: i = new Intent(this, SourcesActivity.class); break;
        }
        startActivity(i);
    }
}
