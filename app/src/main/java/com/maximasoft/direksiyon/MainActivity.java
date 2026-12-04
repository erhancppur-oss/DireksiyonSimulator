package com.maximasoft.direksiyon;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.maximasoft.direksiyon.ui.MenuArtView;

public class MainActivity extends Screen {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        AdManager.gatherConsent(this);

        LinearLayout content = Ui.hbox(this);
        content.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout left = Ui.vbox(this);
        left.setPadding(Ui.dp(this, 20), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 6));
        TextView t = Ui.text(this, "Direksiyon Sınavı Simülatörü", 24, Ui.TEXT, true);
        left.addView(t);
        TextView s = Ui.text(this, "Türkiye trafik kurallarıyla eğitim · MEB sınav kriterlerine göre", 13, Ui.SUB, false);
        s.setPadding(0, 0, 0, Ui.dp(this, 8));
        left.addView(s);

        String[][] items = {
                {"📚  Derslerle Öğren", "lessons"}, {"📝  Direksiyon Sınavı", "exam"},
                {"🚗  Serbest Sürüş", "free"}, {"❓  Teori Soruları", "quiz"},
                {"🛑  Levha Rehberi", "signs"}, {"🚙  Araç Seçimi", "car"},
                {"⚙️  Ayarlar ve Ses", "settings"}, {"📖  Kaynaklar", "sources"}};
        int[] colors = {Ui.BLUE, Ui.RED, 0xFF00897B, 0xFF6A1B9A, 0xFFEF6C00, 0xFF37474F, 0xFF455A64, 0xFF5D4037};
        for (int r = 0; r < 4; r++) {
            LinearLayout row = Ui.hbox(this);
            for (int c = 0; c < 2; c++) {
                int i = r * 2 + c;
                String key = items[i][1];
                Button btn = Ui.button(this, items[i][0], colors[i], v -> open(key));
                btn.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 50), 1);
                p.setMargins(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
                row.addView(btn, p);
            }
            left.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        TextView stats = Ui.text(this, "", 12, Ui.SUB, false);
        stats.setPadding(Ui.dp(this, 4), Ui.dp(this, 6), 0, 0);
        stats.setText("Tamamlanan sürüş: " + Prefs.drives() + "   ·   Teori rekoru: " + Prefs.quizBest() + "/20");
        LinearLayout bottom = Ui.hbox(this);
        bottom.addView(stats, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button about = Ui.button(this, "ℹ️  Hakkında", Ui.CARD2, v -> startActivity(new Intent(this, AboutActivity.class)));
        about.setTextSize(13);
        bottom.addView(about, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 38)));
        left.addView(bottom, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.25f));

        FrameLayout artBox = new FrameLayout(this);
        artBox.addView(new MenuArtView(this));
        content.addView(artBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        addBanner();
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

    @Override
    protected void onResume() {
        super.onResume();
    }
}
