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
import com.maximasoft.direksiyon.engine.T;

import java.util.List;

/** Language, voice (instructor personality, regional flavour, voice, tone, speed) and game settings. */
public class SettingsActivity extends Screen {
    private LinearLayout list;
    private Instructor tester;
    private boolean builtEn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        builtEn = T.en;
        root.addView(Ui.header(this, T.t("Ayarlar, Dil ve Ses", "Settings, Language & Voice")));
        ScrollView sv = new ScrollView(this);
        list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 16));
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
        tester = new Instructor(this, Prefs.persona(), Prefs.dialect(), Prefs.speechSpeed(), Prefs.voiceName(), Prefs.toneFactor(), i -> runOnUiThread(this::build));
        tester.name = Prefs.name();
        build();
    }

    private void build() {
        if (builtEn != T.en) { recreate(); return; }
        list.removeAllViews();
        section(T.t("Araç", "Vehicle"));
        {
            LinearLayout row = Ui.hbox(this);
            row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
            row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
            LinearLayout col = Ui.vbox(this);
            col.addView(Ui.text(this, T.t("Araç seçimi", "Choose your car"), 15, Ui.TEXT, false));
            col.addView(Ui.text(this, T.t("Model, renk ve şanzıman (manuel / otomatik)", "Model, colour and gearbox (manual / automatic)"), 12, Ui.SUB, false));
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            row.addView(Ui.button(this, "🚗 " + com.maximasoft.direksiyon.engine.CarSpec.ALL[Prefs.car()].name() + "  ›", Ui.BLUE,
                    v -> startActivity(new Intent(this, VehicleActivity.class))), new LinearLayout.LayoutParams(Ui.dp(this, 250), Ui.dp(this, 42)));
            list.addView(row, margins());
        }
        section(T.t("Dil", "Language"));
        cycle(T.t("Menü ve altyazı dili", "Menu & subtitle language"),
                new String[]{T.t("Telefon dili", "Phone language"), "Türkçe", "English"}, Prefs::uiLang, Prefs::setUiLang,
                new String[]{T.t("Telefon Türkçe ise Türkçe, değilse İngilizce", "Turkish if the phone is Turkish, otherwise English"),
                        T.t("Her zaman Türkçe", "Always Turkish"), T.t("Her zaman İngilizce", "Always English")});
        cycle(T.t("Eğitmen dili", "Instructor language"),
                new String[]{T.t("Menü diliyle aynı", "Same as menus"), "Türkçe", "English"}, Prefs::voiceLang, v -> {
                    Prefs.setVoiceLang(v);
                    tester.setEnglish(T.voiceEn);
                    Prefs.setVoiceName("");
                    tester.setVoice("");
                }, null);
        TextView rules = Ui.text(this, T.t("Dil ne olursa olsun kurallar ve puanlama Türkiye trafik kurallarına ve MEB direksiyon sınavına göredir.",
                "Whatever the language, the rules and scoring follow the Turkish traffic rules and the official Turkish driving test."), 12, Ui.SUB, false);
        list.addView(rules);
        nameRow();

        section(T.t("Sesli Eğitmen", "Voice Instructor"));
        toggle(T.t("Sesli eğitmen ve hata anlatımı", "Spoken instructor and fault explanations"), Prefs::voice, Prefs::setVoice);
        cycle(T.t("Eğitmen karakteri", "Instructor personality"), Instructor.personas(), Prefs::persona, Prefs::setPersona, Instructor.personaDesc());
        if (!T.voiceEn) cycle("Yöresel ağız (övgü ve selamlarda)", Instructor.dialects(), Prefs::dialect, Prefs::setDialect, null);
        cycle(T.t("Ses tonu", "Voice pitch"), T.en ? new String[]{"Higher", "Normal", "Deeper"} : new String[]{"İnce", "Normal", "Kalın"}, Prefs::tone, Prefs::setTone, null);
        cycle(T.t("Konuşma hızı", "Speaking rate"), Instructor.speeds(), Prefs::speechSpeed, Prefs::setSpeechSpeed, null);
        toggle(T.t("Hataları açıklamasıyla anlat (detaylı)", "Explain faults in detail"), Prefs::detailed, Prefs::setDetailed);
        toggle(T.t("Doğru davranışları öv", "Praise good driving"), Prefs::praise, Prefs::setPraise);
        voicePicker();
        LinearLayout row = Ui.hbox(this);
        row.addView(Ui.button(this, T.t("🔊 Sesi dene", "🔊 Test voice"), Ui.BLUE, v -> testVoice()), new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1));
        row.addView(new android.view.View(this), new LinearLayout.LayoutParams(Ui.dp(this, 8), 1));
        row.addView(Ui.button(this, T.t("Daha doğal ses paketleri yükle", "Install more natural voices"), Ui.CARD2, v -> {
            try { startActivity(new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)); } catch (Exception ignored) {}
        }), new LinearLayout.LayoutParams(0, Ui.dp(this, 46), 1));
        list.addView(row, margins());
        list.addView(Ui.text(this, T.t("İpucu: En doğal ses için telefonun 'Metin okuma' ayarlarından Google ses motorunu ve yüksek kaliteli (çevrimdışı) sesleri indirin; uygulama en kaliteli sesi otomatik seçer.",
                "Tip: for the most natural voice, install Google's speech engine and its high-quality offline voices; the app picks the best voice automatically."), 12, Ui.SUB, false));
        if (tester.isReady() && tester.voiceMissing()) {
            list.addView(Ui.text(this, T.voiceEn ? T.t("⚠ Telefonunuzda İngilizce ses verisi yok. Ses paketini yükleyin.", "⚠ No English voice data on this phone. Please install the voice pack.")
                    : T.t("⚠ Telefonunuzda Türkçe ses verisi yok. Ses paketini yükleyin.", "⚠ No Turkish voice data on this phone. Please install the voice pack."), 13, 0xFFFFB74D, false));
        }

        section(T.t("Sürüş", "Driving"));
        toggle(T.t("Motor, sinyal, korna ve siren sesleri", "Engine, indicator, horn and siren sounds"), Prefs::sfx, Prefs::setSfx);
        toggle(T.t("Hata anında titreşim", "Vibrate on faults"), Prefs::vibration, Prefs::setVibration);
        toggle(T.t("Dikiz aynası görüntüsü", "Rear-view mirror"), Prefs::mirror, Prefs::setMirror);
        cycle(T.t("Kamera", "Camera"), T.en ? new String[]{"Chase camera", "Cockpit (driver's seat)", "Top-down"} : new String[]{"Arkadan takip", "Kokpit (sürücü koltuğu)", "Kuşbakışı"},
                Prefs::camera, Prefs::setCamera, null);
        toggle(T.t("Sınavda kırmızı hata / 2 sarı hatada sınavı bitir", "End the exam on a red fault / two yellow faults"), Prefs::stopOnRed, Prefs::setStopOnRed);

        section(T.t("Gizlilik", "Privacy"));
        if (AdManager.privacyOptionsRequired()) {
            list.addView(Ui.button(this, T.t("Reklam gizlilik seçenekleri", "Ad privacy options"), Ui.CARD2, v -> AdManager.showPrivacyOptions(this)), margins());
        }
        TextView info = Ui.text(this, T.t("Uygulama reklam destekli ve ücretsizdir. Reklamlar yalnızca menülerde ve sürüş bittikten sonra gösterilir; sürüş sırasında reklam gösterilmez.",
                "The app is free and ad-supported. Ads only appear in menus and after a drive, never while driving."), 13, Ui.SUB, false);
        list.addView(info);
    }

    private void nameRow() {
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        LinearLayout col = Ui.vbox(this);
        col.addView(Ui.text(this, T.t("Adınız", "Your name"), 15, Ui.TEXT, false));
        col.addView(Ui.text(this, T.t("Eğitmen size adınızla hitap eder.", "The instructor calls you by your name."), 12, Ui.SUB, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        String n = Prefs.name();
        Button b = Ui.button(this, (n.isEmpty() ? T.t("Ekle", "Add") : n) + "  ✎", Ui.BLUE, v -> {
            android.widget.EditText in = new android.widget.EditText(this);
            in.setText(Prefs.name());
            in.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI | android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
            in.setSingleLine(true);
            in.setTextColor(Ui.TEXT);
            in.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(20)});
            in.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
            new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(T.t("Adınız", "Your name"))
                    .setView(in)
                    .setPositiveButton(T.t("Kaydet", "Save"), (d, w) -> { Prefs.setName(in.getText().toString()); tester.name = Prefs.name(); build(); })
                    .setNegativeButton(T.t("Vazgeç", "Cancel"), null)
                    .setOnDismissListener(d -> Ui.immersive(this))
                    .show();
        });
        row.addView(b, new LinearLayout.LayoutParams(Ui.dp(this, 250), Ui.dp(this, 42)));
        list.addView(row, margins());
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
        Button b = Ui.button(this, g.get() ? T.t("Açık", "On") : T.t("Kapalı", "Off"), g.get() ? Ui.GREEN : Ui.CARD2, v -> { s.set(!g.get()); build(); });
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
        List<Voice> voices = tester.voices();
        String cur = Prefs.voiceName();
        LinearLayout row = Ui.hbox(this);
        row.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        LinearLayout col = Ui.vbox(this);
        col.addView(Ui.text(this, T.voiceEn ? T.t("Ses (telefondaki İngilizce sesler)", "Voice (English voices on this phone)")
                : T.t("Ses (telefondaki Türkçe sesler)", "Voice (Turkish voices on this phone)"), 15, Ui.TEXT, false));
        col.addView(Ui.text(this, voices.isEmpty() ? T.t("Ses listesi yükleniyor veya yüklü ses yok.", "Loading voices, or none installed.")
                : voices.size() + T.t(" ses bulundu. 'Otomatik' en doğal sesi seçer.", " voices found. 'Automatic' picks the most natural one."), 12, Ui.SUB, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int idx = -1;
        for (int i = 0; i < voices.size(); i++) if (voices.get(i).getName().equals(cur)) idx = i;
        String label = idx < 0 ? T.t("Otomatik (en doğal)", "Automatic (best)") : T.t("Ses ", "Voice ") + (idx + 1) + (voices.get(idx).isNetworkConnectionRequired() ? T.t(" (çevrimiçi)", " (online)") : "");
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
        tester.name = Prefs.name();
        tester.setEnglish(T.voiceEn);
        tester.setVoice(Prefs.voiceName());
        tester.say(tester.greeting(tester.pick("Yaya geçitleri", "Pedestrian crossings"), false) + " "
                + tester.errorText(com.maximasoft.direksiyon.engine.Rule.TURN_NO_SIGNAL, "", "")
                + " " + tester.praiseText(tester.pick("DUR levhasında tam durdunuz.", "You came to a full stop at the STOP sign.")), true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null && list.getChildCount() > 0) build();
    }

    @Override
    protected void onDestroy() {
        if (tester != null) tester.shutdown();
        super.onDestroy();
    }
}
