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
    private boolean exam, moto, pist;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        exam = getIntent().getBooleanExtra("exam", false);
        moto = getIntent().getBooleanExtra("moto", false);
        pist = getIntent().getBooleanExtra("pist", false);
        String title = pist ? T.t("A2 Pist Çalışması", "A2 Course Practice")
                : moto ? (exam ? T.t("A2 Trafik Sınavı", "A2 Road Test") : T.t("A2 Trafikte Motosiklet Dersleri", "A2 Riding Lessons in Traffic"))
                : exam ? T.t("Direksiyon Sınavı", "Driving Test") : T.t("Derslerle Öğren", "Learn with Lessons");
        root.addView(Ui.header(this, title));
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
        if (pist) {
            TextView info = Ui.text(this, T.t("Sınav alanındaki manevraları tek tek çalışın. Yerdeki mavi noktalar ideal çizgiyi gösterir.",
                    "Practise the course manoeuvres one by one. Blue dots on the ground show the ideal line."), 14, Ui.SUB, false);
            info.setPadding(Ui.dp(this, 4), 0, 0, Ui.dp(this, 10));
            list.addView(info);
            String[] icons = {"🔀", "♾️", "➖", "↩️", "⏱️", "🚧", "🛑"};
            for (int i = 0; i < com.maximasoft.direksiyon.engine.MotoTrack.STAGES; i++) {
                final int st = i;
                addRow(icons[i], com.maximasoft.direksiyon.engine.MotoTrack.name(i), com.maximasoft.direksiyon.engine.MotoTrack.brief(i, T.en),
                        MotoActivity.resultId(i), Ui.BLUE, () -> startActivity(new Intent(this, MotoActivity.class).putExtra("stage", st)));
            }
            return;
        }
        if (moto && exam) {
            TextView info = Ui.text(this, T.t("Pist bölümünü geçen aday akan trafiğe çıkar. Motosikletle " + Lesson.examCount() + " farklı güzergâh: kask ve donanımla başlayın, görevlinin talimatlarını izleyin, yanaşıp park ederek bitirin.",
                    "After the course, candidates ride in traffic. " + Lesson.examCount() + " routes on the motorcycle: start with helmet and gear, follow the examiner and finish by parking."), 14, Ui.SUB, false);
            info.setPadding(Ui.dp(this, 4), 0, 0, Ui.dp(this, 10));
            list.addView(info);
            for (int i = 0; i < Lesson.examCount(); i++) addRow(Lesson.a2(Lesson.exam(i)), Lesson.exam(i).desc());
            return;
        }
        if (moto) {
            for (Lesson l : Lesson.LESSONS) { Lesson a = Lesson.a2(l); addRow(a, a.brief()); }
            return;
        }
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
        addRow(l.icon, l.title(), desc, l.id, l.exam ? Ui.RED : Ui.BLUE, () -> startActivity(new Intent(this, DriveActivity.class).putExtra("lesson", l.id)));
    }

    private void addRow(String iconS, String titleS, String desc, String resultId, int btnColor, Runnable start) {
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 14)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        TextView icon = Ui.text(this, iconS, 30, Ui.TEXT, false);
        icon.setGravity(Gravity.CENTER);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.dp(this, 52), ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout mid = Ui.vbox(this);
        mid.addView(Ui.text(this, titleS, 17, Ui.TEXT, true));
        TextView d = Ui.text(this, desc, 13, Ui.SUB, false);
        d.setMaxLines(3);
        mid.addView(d);
        int best = Prefs.bestScore(resultId);
        boolean passed = Prefs.passed(resultId);
        TextView st = Ui.text(this, best < 0 ? T.t("Henüz denenmedi", "Not tried yet") : (passed ? T.t("✔ Başarılı · en iyi puan ", "✔ Passed · best score ") + best : T.t("✘ Tekrar deneyin · en iyi puan ", "✘ Try again · best score ") + best),
                12, best < 0 ? Ui.SUB : passed ? 0xFF81C784 : 0xFFFFB74D, true);
        mid.addView(st);
        row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button go = Ui.button(this, T.t("Başla ▶", "Start ▶"), btnColor, v -> start.run());
        row.addView(go, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
        list.addView(row, p);
    }
}
