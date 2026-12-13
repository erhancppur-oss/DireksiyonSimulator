package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.engine.Questions;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.ui.SignView;

import java.util.ArrayList;
import java.util.Collections;

/** e-Sınav style theory quiz (20 random questions). */
public class QuizActivity extends Screen {
    private final ArrayList<Questions.Q> qs = new ArrayList<>();
    private int idx, correct;
    private LinearLayout body;
    private boolean answered, moto;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        moto = getIntent().getBooleanExtra("moto", false);
        root.addView(Ui.header(this, moto ? T.t("A2 Motosiklet Teori Soruları", "A2 Motorcycle Theory Quiz") : T.t("Teori Soruları (e-Sınav tarzı)", "Theory Quiz (Turkish e-exam style)")));
        ScrollView sv = new ScrollView(this);
        body = Ui.vbox(this);
        body.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), Ui.dp(this, 12));
        sv.addView(body);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
        if (moto) {
            // A2: the motorcycle questions plus a few general traffic questions
            ArrayList<Questions.Q> gen = new ArrayList<>();
            Collections.addAll(gen, Questions.ALL);
            Collections.shuffle(gen);
            Collections.addAll(qs, Questions.MOTO);
            for (int i = 0; qs.size() < 20 && i < gen.size(); i++) qs.add(gen.get(i));
        } else Collections.addAll(qs, Questions.ALL);
        Collections.shuffle(qs);
        while (qs.size() > 20) qs.remove(qs.size() - 1);
        show();
    }

    private void show() {
        body.removeAllViews();
        answered = false;
        if (idx >= qs.size()) { finishQuiz(); return; }
        Questions.Q q = qs.get(idx);
        body.addView(Ui.text(this, T.t("Soru ", "Question ") + (idx + 1) + " / " + qs.size() + "   ·   " + T.t("Doğru: ", "Correct: ") + correct, 13, Ui.SUB, true));
        LinearLayout top = Ui.hbox(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        if (q.sign >= 0) {
            SignView sv = new SignView(this, q.sign);
            top.addView(sv, new LinearLayout.LayoutParams(Ui.dp(this, 90), Ui.dp(this, 90)));
        }
        TextView t = Ui.text(this, q.text(), 18, Ui.TEXT, true);
        t.setPadding(Ui.dp(this, q.sign >= 0 ? 14 : 0), Ui.dp(this, 6), 0, Ui.dp(this, 6));
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        body.addView(top);
        String[] letters = {"A", "B", "C", "D"};
        ArrayList<Button> buttons = new ArrayList<>();
        String[] opts = q.opts();
        for (int i = 0; i < opts.length; i++) {
            int k = i;
            Button bt = Ui.button(this, letters[i] + ")  " + opts[i], Ui.CARD, v -> answer(k, buttons, q));
            bt.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            bt.setTextSize(15);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.setMargins(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));
            body.addView(bt, p);
            buttons.add(bt);
        }
    }

    private void answer(int k, ArrayList<Button> buttons, Questions.Q q) {
        if (answered) return;
        answered = true;
        boolean ok = k == q.answer;
        if (ok) correct++;
        buttons.get(q.answer).setBackground(Ui.round(Ui.GREEN, Ui.dp(this, 14)));
        if (!ok) buttons.get(k).setBackground(Ui.round(Ui.RED, Ui.dp(this, 14)));
        TextView ex = Ui.text(this, (ok ? T.t("✔ Doğru. ", "✔ Correct. ") : T.t("✘ Yanlış. ", "✘ Wrong. ")) + q.explain(), 15, ok ? 0xFFA5D6A7 : 0xFFFFCC80, false);
        ex.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        body.addView(ex);
        Button next = Ui.button(this, idx + 1 < qs.size() ? T.t("Sonraki soru ▶", "Next question ▶") : T.t("Sonucu gör", "See result"), Ui.BLUE, v -> { idx++; show(); });
        body.addView(next, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 48)));
    }

    private void finishQuiz() {
        if (moto) Prefs.setQuizBestA2(correct); else Prefs.setQuizBest(correct);
        int score = correct * 100 / qs.size();
        body.addView(Ui.text(this, score >= 70 ? T.t("🎉 Tebrikler!", "🎉 Well done!") : T.t("Biraz daha çalışmalısınız", "A little more practice needed"), 24, score >= 70 ? 0xFF69F0AE : 0xFFFFB74D, true));
        body.addView(Ui.text(this, correct + " / " + qs.size() + T.t(" doğru  ·  ", " correct  ·  ") + score + T.t(" puan. e-Sınavda geçme notu 70'tir.", " points. The pass mark in the Turkish e-exam is 70."), 16, Ui.TEXT, false));
        Button again = Ui.button(this, T.t("↻ Yeni test", "↻ New quiz"), Ui.BLUE, v -> AdManager.onLevelEnd(this, Prefs.drives() + 2, () -> {
            idx = 0; correct = 0; Collections.shuffle(qs); show();
        }));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 48));
        p.setMargins(0, Ui.dp(this, 12), 0, 0);
        body.addView(again, p);
    }
}
