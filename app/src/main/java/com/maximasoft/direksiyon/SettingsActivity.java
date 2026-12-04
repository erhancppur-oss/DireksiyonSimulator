package com.maximasoft.direksiyon;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.audio.Instructor;

import java.util.List;

/** Voice (instructor personality, regional flavour, voice, tone, speed) and game settings. */
public class SettingsActivity extends Screen {
    private LinearLayout list;
    private Instructor tester;

    interface Getter { String get(); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, "Ayarlar ve Ses"));
        ScrollView sv = new ScrollView(this);
        list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 16));
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
        tester = new Instructor(this, Prefs.persona(), Prefs.dialect(), Prefs.speechSpeed(), Prefs.voiceName(), Prefs.toneFactor(), i -> runOnUiThread(this::build));
        build();
    }

    private void build() {
        list.removeAllViews();
        section("Sesli Eğitmen");
        toggle("Sesli eğitmen ve hata anlatımı", Prefs::voice, Prefs::setVoice);
        cycle("Eğitmen karakteri", Instructor.PERSONAS, Prefs::persona, Prefs::setPersona, Instructor.PERSONA_DESC);
        cycle("Yöresel ağız (övgü ve selamlarda)", Instructor.DIALECTS, Prefs::dialect, Prefs::setDialect, null);
        cycle("Ses tonu", new String[]{"İnce", "Normal", "Kalın"}, Prefs::tone, Prefs::setTone, null);
        cycle("Konuşma hızı", Instructor.SPEEDS, Prefs::speechSpeed, Prefs::setSpeechSpeed, null);
        toggle("Hataları açıklamasıyla anlat (detaylı)", Prefs::detailed, Prefs::setDetailed);
        toggle("Doğru davranışları öv", Prefs::praise, Prefs::setPraise);
        voicePicker();
        LinearLayout row = Ui.hbox(this);
        row.addView(Ui.button(this, "🔊 Sesi dene", Ui.BLUE, v -> testVoice()), new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1));
        row.addView(new android.view.View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, "Türkçe ses paketini yükle", Ui.CARD2, v -> {
            try { startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)); } catch (Exception ignored) {}
        }), new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1));
        list.addView(row, margins());
        if (tester.isReady() && tester.turkishMissing()) {
            list.addView(Ui.text(this, "⚠ Telefonunuzda Türkçe ses verisi yok. 'Türkçe ses paketini yükle' ile indirebilirsiniz.", 13, 0xFFFFB74D, false));
        }

        section("Sürüş");
        toggle("Motor, sinyal, korna ve siren sesleri", Prefs::sfx, Prefs::setSfx);
        toggle("Hata anında titreşim", Prefs::vibration, Prefs::setVibration);
        toggle("Dikiz aynası görüntüsü", Prefs::mirror, Prefs::setMirror);
        cycle("Kamera", new String[]{"Arkadan takip", "Sürücü koltuğu", "Kuşbakışı"}, Prefs::camera, Prefs::setCamera, null);
        toggle("Sınavda kırmızı hata / 2 sarı hatada sınavı bitir", Prefs::stopOnRed, Prefs::setStopOnRed);

        section("Gizlilik");
        if (AdManager.privacyOptionsRequired()) {
            list.addView(Ui.button(this, "Reklam gizlilik seçenekleri", Ui.CARD2, v -> AdManager.showPrivacyOptions(this)), margins());
        }
        TextView info = Ui.text(this, "Uygulama reklam destekli ve ücretsizdir. Reklamlar yalnızca menülerde ve sürüş bittikten sonra gösterilir; sürüş sırasında reklam gösterilmez.", 13, Ui.SUB, false);
        list.addView(info);
    }

    private LinearLayout.LayoutParams margins() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
        return p;
    }

    private void section(String s) {
        TextView t = Ui.text(this, s, 18, Ui.YELLOW, true);
        t.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 4));
        list.addView(t);
    }

    interface BoolGet { boolean get(); }
    interface BoolSet { void set(boolean v); }
    interface IntGet { int get(); }
    interface IntSet { void set(int v); }

    private void toggle(String label, BoolGet g, BoolSet s) {
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        row.addView(Ui.text(this, label, 15, Ui.TEXT, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button b = Ui.button(this, g.get() ? "Açık" : "Kapalı", g.get() ? Ui.GREEN : Ui.CARD2, v -> { s.set(!g.get()); build(); });
        row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 110), Ui.dp(this, 42)));
        list.addView(row, margins());
    }

    private void cycle(String label, String[] opts, IntGet g, IntSet s, String[] descs) {
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        LinearLayout col = Ui.vbox(this);
        col.addView(Ui.text(this, label, 15, Ui.TEXT, false));
        int cur = Math.max(0, Math.min(opts.length - 1, g.get()));
        if (descs != null) col.addView(Ui.text(this, descs[cur], 12, Ui.SUB, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button b = Ui.button(this, opts[cur] + "  ⟳", Ui.BLUE, v -> { s.set((g.get() + 1) % opts.length); build(); });
        row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 250), Ui.dp(this, 42)));
        list.addView(row, margins());
    }

    private void voicePicker() {
        List<Voice> voices = tester.turkishVoices();
        String cur = Prefs.voiceName();
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        LinearLayout col = Ui.vbox(this);
        col.addView(Ui.text(this, "Ses (telefondaki Türkçe sesler)", 15, Ui.TEXT, false));
        col.addView(Ui.text(this, voices.isEmpty() ? "Ses listesi yükleniyor veya yüklü Türkçe ses yok." : voices.size() + " ses bulundu. Kadın/erkek sesi seçmek için değiştirin.", 12, Ui.SUB, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int idx = -1;
        for (int i = 0; i < voices.size(); i++) if (voices.get(i).getName().equals(cur)) idx = i;
        String label = idx < 0 ? "Otomatik" : "Ses " + (idx + 1) + (voices.get(idx).isNetworkConnectionRequired() ? " (çevrimiçi)" : "");
        int fi = idx;
        Button b = Ui.button(this, label + "  ⟳", Ui.BLUE, v -> {
            int next = fi + 1;
            if (next >= voices.size()) Prefs.setVoiceName("");
            else Prefs.setVoiceName(voices.get(next).getName());
            tester.setVoice(Prefs.voiceName());
            build();
            testVoice();
        });
        row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 250), Ui.dp(this, 42)));
        list.addView(row, margins());
    }

    private void testVoice() {
        tester.persona = Prefs.persona();
        tester.dialect = Prefs.dialect();
        tester.speed = Prefs.speechSpeed();
        tester.pitchShift = Prefs.toneFactor();
        tester.detailed = Prefs.detailed();
        tester.setVoice(Prefs.voiceName());
        tester.say(tester.greeting("Yaya geçitleri", false) + " " + tester.errorText(com.maximasoft.direksiyon.engine.Rule.TURN_NO_SIGNAL, "")
                + " " + tester.praiseText("DUR levhasında tam durdunuz."), true);
    }

    @Override
    protected void onDestroy() {
        if (tester != null) tester.shutdown();
        super.onDestroy();
    }
}
