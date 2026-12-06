package com.maximasoft.direksiyon;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.engine.Lesson;
import com.maximasoft.direksiyon.engine.T;

/** List of lessons (or exam routes). */
public class LessonsActivity extends Screen {
    private LinearLayout list;
    private boolean exam;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        exam = getIntent().getBooleanExtra("exam", false);
        root.addView(Ui.header(this, exam ? T.t("Direksiyon Sınavı", "Driving Test") : T.t("Derslerle Öğren", "Learn with Lessons")));
        ScrollView sv = new ScrollView(this);
        list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 14));
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fill();
    }

    private void fill() {
        list.removeAllViews();
        if (exam) {
            TextView info = Ui.text(this, T.t(Lesson.examCount() + " farklı sınav senaryosu. Gerçek sınavdaki gibi: araca hazırlık, görevlinin talimatları ve park. "
                    + "Kırmızı hata sınavı bitirir, 2 sarı hata başarısızlıktır, 70 puan ve üzeri geçer.",
                    Lesson.examCount() + " exam scenarios on the Turkish test rules: cockpit checks, the examiner's instructions and parking. "
                    + "A red fault ends the exam, two yellow faults fail it, 70 points or more passes."), 14, Ui.SUB, false);
            info.setPadding(Ui.dp(this, 4), 0, 0, Ui.dp(this, 10));
            list.addView(info);
            for (int i = 0; i < Lesson.examCount(); i++) {
                Lesson l = Lesson.exam(i);
                addRow(l, l.desc());
            }
        } else {
            for (Lesson l : Lesson.LESSONS) addRow(l, l.brief());
        }
    }

    private void addRow(Lesson l, String desc) {
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 14)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        TextView icon = Ui.text(this, l.icon, 30, Ui.TEXT, false);
        icon.setGravity(Gravity.CENTER);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout mid = Ui.vbox(this);
        mid.addView(Ui.text(this, l.title(), 17, Ui.TEXT, true));
        TextView d = Ui.text(this, desc, 13, Ui.SUB, false);
        d.setMaxLines(3);
        mid.addView(d);
        int best = Prefs.bestScore(l.id);
        boolean passed = Prefs.passed(l.id);
        TextView st = Ui.text(this, best < 0 ? T.t("Henüz denenmedi", "Not tried yet") : (passed ? T.t("✔ Başarılı · en iyi puan ", "✔ Passed · best score ") + best : T.t("✘ Tekrar deneyin · en iyi puan ", "✘ Try again · best score ") + best),
                12, best < 0 ? Ui.SUB : passed ? 0xFF81C784 : 0xFFFFB74D, true);
        mid.addView(st);
        row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button go = Ui.button(this, T.t("Başla ▶", "Start ▶"), exam ? Ui.RED : Ui.BLUE, v ->
                startActivity(new Intent(this, DriveActivity.class).putExtra("lesson", l.id)));
        row.addView(go, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
        list.addView(row, p);
    }
}
