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

        // ---- left: illustration with the title and language chips on top
        FrameLayout artBox = new FrameLayout(this);
        artBox.setBackground(Ui.round(0xFF0F1C2B, Ui.dp(this, 22)));
        artBox.setClipToOutline(true);
        artBox.addView(new MenuArtView(this));
        LinearLayout head = Ui.vbox(this);
        head.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 22));
        head.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xE6081320, 0x99081320, 0x00081320}));
        hello = Ui.text(this, "", 13, 0xFF80CBC4, true);
        hello.setOnClickListener(v -> askName(false));
        head.addView(hello);
        head.addView(Ui.text(this, T.t("Direksiyon Sınavı Simülatörü", "Driving Test Simulator"), 21, Ui.TEXT, true));
        head.addView(Ui.text(this, T.t("Türkiye trafik kuralları · MEB sınav kriterleri", "Turkish traffic rules · official Turkish test criteria"), 11.5f, 0xFFCFD8DC, false));
        artBox.addView(head, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        LinearLayout foot = Ui.hbox(this);
        foot.setPadding(Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 10));
        foot.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xD9081320, 0x00081320}));
        String[] langs = {T.t("🌐 Sistem dili", "🌐 System language"), "🌐 Türkçe", "🌐 English"};
        TextView lang = chip(langs[Prefs.uiLang()]);
        lang.setOnClickListener(v -> {
            Prefs.setUiLang((Prefs.uiLang() + 1) % 3);
            recreate();
        });
        foot.addView(lang);
        TextView stats = Ui.text(this, T.t("Sürüş: ", "Drives: ") + Prefs.drives() + "  ·  " + T.t("Teori rekoru: ", "Quiz best: ") + Prefs.quizBest() + "/20", 11.5f, 0xFFCFD8DC, false);
        stats.setPadding(Ui.dp(this, 10), 0, 0, 0);
        foot.addView(stats, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        artBox.addView(foot, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        ap.setMargins(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10));
        content.addView(artBox, ap);

        // ---- right: one column of menu rows
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 16), Ui.dp(this, 10));
        scroll.addView(list);
        content.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.05f));
        String[][] items = {
                {"📝", T.t("Direksiyon Sınavı", "Driving Test"), T.t(Lesson.examCount() + " sınav senaryosu · MEB değerlendirmesi", Lesson.examCount() + " exam scenarios · official scoring"), "exam"},
                {"📚", T.t("Derslerle Öğren", "Learn with Lessons"), T.t("Eğitmenle adım adım dersler", "Step-by-step lessons with an instructor"), "lessons"},
                {"🚗", T.t("Serbest Sürüş", "Free Drive"), T.t("Şehirde dilediğiniz gibi sürün", "Drive around town as you like"), "free"},
                {"❓", T.t("Teori Soruları", "Theory Quiz"), T.t("e-Sınav tarzı 20 soru", "20 questions, e-exam style"), "quiz"},
                {"🛑", T.t("Levha Rehberi", "Road Sign Guide"), T.t("Türkiye trafik işaretleri", "Turkish traffic signs"), "signs"},
                {"⚙️", T.t("Ayarlar", "Settings"), T.t("Araç seçimi, dil, eğitmen sesi, kamera", "Vehicle, language, instructor voice, camera"), "settings"},
                {"📖", T.t("Kaynaklar ve Hakkında", "Sources & About"), T.t("Mevzuat ve sürüm bilgisi", "Regulations and version info"), "sources"}};
        int[][] cols = {{0xFFE53935, 0xFF8E1B3A}, {0xFF1E88E5, 0xFF283593}, {0xFF00897B, 0xFF00574B}, {0xFF8E24AA, 0xFF4A148C},
                {0xFFF57C00, 0xFFB23C17}, {0xFF546E7A, 0xFF263238}, {0xFF6D4C41, 0xFF3E2723}};
        for (int i = 0; i < items.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, i == 0 ? 66 : 56));
            lp.setMargins(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));
            list.addView(row(items[i][0], items[i][1], items[i][2], cols[i][0], cols[i][1], i == 0, items[i][3]), lp);
        }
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

    private TextView chip(String s) {
        TextView t = Ui.text(this, s, 13, Ui.TEXT, true);
        GradientDrawable g = Ui.round(0x33FFFFFF, Ui.dp(this, 18));
        g.setStroke(Ui.dp(this, 1), 0x55FFFFFF);
        t.setBackground(g);
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 7), Ui.dp(this, 12), Ui.dp(this, 7));
        return t;
    }

    /** One menu row: coloured icon badge, title, subtitle and a chevron. The first row is highlighted. */
    private View row(String icon, String title, String sub, int c1, int c2, boolean primary, String key) {
        LinearLayout t = Ui.hbox(this);
        GradientDrawable g;
        if (primary) {
            g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{c1, c2});
        } else {
            g = new GradientDrawable();
            g.setColor(0x1AFFFFFF);
            g.setStroke(Ui.dp(this, 1), 0x22FFFFFF);
        }
        g.setCornerRadius(Ui.dp(this, 16));
        t.setBackground(g);
        t.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 12), 0);
        TextView ic = Ui.text(this, icon, primary ? 22 : 18, Color.WHITE, false);
        ic.setGravity(Gravity.CENTER);
        GradientDrawable badge = new GradientDrawable(GradientDrawable.Orientation.TL_BR, primary ? new int[]{0x40FFFFFF, 0x20FFFFFF} : new int[]{c1, c2});
        badge.setCornerRadius(Ui.dp(this, 12));
        ic.setBackground(badge);
        int d = Ui.dp(this, primary ? 46 : 40);
        t.addView(ic, new LinearLayout.LayoutParams(d, d));
        LinearLayout col = Ui.vbox(this);
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 6), 0);
        TextView tt = Ui.text(this, title, primary ? 17 : 15, Color.WHITE, true);
        tt.setSingleLine(true);
        col.addView(tt);
        TextView st = Ui.text(this, sub, 11.5f, primary ? 0xE6FFFFFF : 0xFFB0BEC5, false);
        st.setSingleLine(true);
        st.setEllipsize(android.text.TextUtils.TruncateAt.END);
        st.setTypeface(Typeface.DEFAULT);
        col.addView(st);
        t.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        t.addView(Ui.text(this, "›", 26, primary ? Color.WHITE : 0xFF78909C, true));
        t.setClickable(true);
        t.setOnClickListener(v -> {
            v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(60)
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
