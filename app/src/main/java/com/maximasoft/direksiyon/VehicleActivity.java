package com.maximasoft.direksiyon;

import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.maximasoft.direksiyon.engine.CarSpec;
import com.maximasoft.direksiyon.engine.T;
import com.maximasoft.direksiyon.render.ShowroomRenderer;

/** Vehicle, colour and gearbox selection with a 3D turntable. Extra cars/colours unlock with a rewarded ad. */
public class VehicleActivity extends Screen {
    private GLSurfaceView gl;
    private ShowroomRenderer sr;
    private LinearLayout carList, colorRow;
    private TextView desc;
    private Button gearBtn;
    private TextView note, listTitle;
    private LinearLayout tabs;
    /** true = motorcycles (class A2), false = cars (class B). */
    private boolean moto;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        moto = getIntent().getBooleanExtra("moto", Prefs.license() == 1);
        root.addView(Ui.header(this, T.t("Araç Seçimi", "Vehicles")));
        LinearLayout content = Ui.hbox(this);
        content.setGravity(Gravity.TOP);
        root.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout left = Ui.vbox(this);
        gl = new GLSurfaceView(this);
        gl.setEGLContextClientVersion(2);
        gl.setEGLConfigChooser(new com.maximasoft.direksiyon.render.DepthConfig());
        sr = new ShowroomRenderer();
        sr.model = moto ? Prefs.motoModel() : Prefs.car();
        sr.color = CarSpec.PLAYER_COLORS[moto ? Prefs.motoColor() : Prefs.color()];
        gl.setRenderer(sr);
        left.addView(gl, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        desc = Ui.text(this, "", 13, Ui.SUB, false);
        desc.setPadding(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 12), Ui.dp(this, 4));
        left.addView(desc);
        content.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.2f));

        ScrollView sv = new ScrollView(this);
        LinearLayout right = Ui.vbox(this);
        right.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 14), Ui.dp(this, 10));
        tabs = Ui.hbox(this);
        right.addView(tabs, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 44)));
        listTitle = Ui.text(this, "", 15, Ui.TEXT, true);
        listTitle.setPadding(0, Ui.dp(this, 8), 0, 0);
        right.addView(listTitle);
        carList = Ui.vbox(this);
        right.addView(carList);
        right.addView(Ui.text(this, T.t("Renk", "Colour"), 15, Ui.TEXT, true));
        colorRow = Ui.hbox(this);
        right.addView(colorRow);
        right.addView(Ui.text(this, T.t("Şanzıman", "Gearbox"), 15, Ui.TEXT, true));
        gearBtn = Ui.button(this, "", Ui.CARD2, v -> {
            if (moto) {
                if (CarSpec.autoOnly(Prefs.motoModel())) return;
                Prefs.setMotoManual(!Prefs.motoManual());
            } else {
                if (CarSpec.autoOnly(Prefs.car())) return;
                Prefs.setManual(!Prefs.manual());
            }
            refresh();
        });
        right.addView(gearBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 46)));
        note = Ui.text(this, "", 11, Ui.SUB, false);
        note.setPadding(0, Ui.dp(this, 4), 0, 0);
        right.addView(note);
        sv.addView(right);
        content.addView(sv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        addBanner();
        refresh();
    }

    private void tab(String label, boolean on, Runnable r) {
        Button t = Ui.button(this, label, on ? (moto ? 0xFFEF6C00 : Ui.BLUE) : Ui.CARD2, v -> r.run());
        t.setTextSize(13.5f);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        p.setMargins(0, 0, Ui.dp(this, 4), 0);
        tabs.addView(t, p);
    }

    private void refresh() {
        tabs.removeAllViews();
        tab(T.t("🚗  Otomobil (B)", "🚗  Car (B)"), !moto, () -> { moto = false; refresh(); });
        tab(T.t("🏍  Motosiklet (A2)", "🏍  Motorcycle (A2)"), moto, () -> { moto = true; refresh(); });
        listTitle.setText(moto ? T.t("Motosiklet", "Motorcycle") : T.t("Araç", "Car"));
        note.setText(moto ? T.t("A2 sınavı el debriyajlı (manuel) motosikletle yapılır; scooter gibi otomatik vitesli motosikletle de çalışabilirsiniz. AB'de debriyaj kolu olmayan motosikletle alınan belgeye otomatik vites kısıtlaması (kod 78) işlenir; Türkiye'deki güncel uygulamayı kursunuza danışın.",
                        "The A2 test is usually taken on a bike with a hand clutch; you can also practise on an automatic such as a scooter. In the EU a licence earned on a bike without a clutch lever is limited to automatics (code 78); ask your school about the current rule in Türkiye.")
                : T.t("B sınıfı direksiyon sınavı Türkiye'de manuel veya otomatik vitesli araçla yapılabilir; otomatik araçla alınan belge otomatik vitesle sınırlıdır.", "In Türkiye the class B test may be taken in a manual or automatic car; a licence earned in an automatic is limited to automatics."));
        carList.removeAllViews();
        int current = moto ? Prefs.motoModel() : Prefs.car();
        for (int i : moto ? CarSpec.MOTO_IDS : CarSpec.PLAYABLE_IDS) {
            CarSpec s = CarSpec.ALL[i];
            boolean unlocked = Prefs.carUnlocked(i);
            boolean sel = current == i;
            String label = (sel ? "● " : "") + s.name() + (unlocked ? "" : T.t("   🔒 Reklam izle ve aç", "   🔒 Watch an ad to unlock"));
            int id = i;
            Button bt = Ui.button(this, label, sel ? (moto ? 0xFFEF6C00 : Ui.BLUE) : Ui.CARD, v -> pickCar(id));
            bt.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 44));
            p.setMargins(0, Ui.dp(this, 3), 0, Ui.dp(this, 3));
            carList.addView(bt, p);
        }
        colorRow.removeAllViews();
        for (int c = 0; c < CarSpec.PLAYER_COLORS.length; c++) {
            float[] col = CarSpec.PLAYER_COLORS[c];
            int argb = 0xFF000000 | ((int) (col[0] * 255) << 16) | ((int) (col[1] * 255) << 8) | (int) (col[2] * 255);
            FrameLayout sw = new FrameLayout(this);
            sw.setBackground(Ui.round((moto ? Prefs.motoColor() : Prefs.color()) == c ? 0xFFFFFFFF : 0x00000000, Ui.dp(this, 22)));
            View dot = new View(this);
            dot.setBackground(Ui.round(argb, Ui.dp(this, 18)));
            sw.addView(dot, new FrameLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36), Gravity.CENTER));
            if (!Prefs.colorUnlocked(c)) {
                TextView lock = Ui.text(this, "🔒", 14, Ui.TEXT, false);
                sw.addView(lock, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            }
            int id = c;
            sw.setOnClickListener(v -> pickColor(id));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44));
            p.setMargins(Ui.dp(this, 2), Ui.dp(this, 4), Ui.dp(this, 2), Ui.dp(this, 4));
            colorRow.addView(sw, p);
        }
        int car = current;
        boolean manual = moto ? Prefs.motoManual() : Prefs.manual();
        if (car == CarSpec.EV) gearBtn.setText(T.t("Otomatik (elektrikli)", "Automatic (electric)"));
        else if (car == CarSpec.MOTO_SCOOTER) gearBtn.setText(T.t("Otomatik (CVT) · debriyaj yok", "Automatic (CVT) · no clutch"));
        else if (moto) gearBtn.setText(manual ? T.t("Manuel · el debriyajı, ayak vitesi  ⇄", "Manual · hand clutch, foot shifter  ⇄") : T.t("Otomatik vites (DCT)  ⇄", "Automatic (DCT)  ⇄"));
        else gearBtn.setText(manual ? T.t("Manuel vites (debriyajlı)  ⇄", "Manual (with clutch)  ⇄") : T.t("Otomatik vites  ⇄", "Automatic  ⇄"));
        CarSpec s = CarSpec.ALL[car];
        desc.setText(s.name() + " – " + s.desc() + String.format(java.util.Locale.US, T.t("  Boy %.2f m, en %.2f m.", "  Length %.2f m, width %.2f m."), s.len, s.width));
        sr.model = car;
        sr.color = CarSpec.PLAYER_COLORS[moto ? Prefs.motoColor() : Prefs.color()];
    }

    private void pickCar(int i) {
        if (!Prefs.carUnlocked(i)) {
            sr.model = i;
            if (!AdManager.rewardedReady()) {
                Toast.makeText(this, T.t("Reklam şu an hazır değil, biraz sonra tekrar deneyin.", "The ad is not ready yet, please try again shortly."), Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showRewarded(this, () -> { Prefs.unlockCar(i); select(i); refresh(); }, this::refresh);
            return;
        }
        select(i);
        refresh();
    }

    private void select(int i) {
        if (CarSpec.isMoto(i)) Prefs.setMotoModel(i); else Prefs.setCar(i);
    }

    private void pickColor(int c) {
        if (!Prefs.colorUnlocked(c)) {
            if (!AdManager.rewardedReady()) {
                Toast.makeText(this, T.t("Reklam şu an hazır değil, biraz sonra tekrar deneyin.", "The ad is not ready yet, please try again shortly."), Toast.LENGTH_SHORT).show();
                return;
            }
            AdManager.showRewarded(this, () -> { Prefs.unlockColors(); setColor(c); refresh(); }, this::refresh);
            return;
        }
        setColor(c);
        refresh();
    }

    private void setColor(int c) { if (moto) Prefs.setMotoColor(c); else Prefs.setColor(c); }

    @Override
    protected void onResume() { super.onResume(); gl.onResume(); }

    @Override
    protected void onPause() { gl.onPause(); super.onPause(); }
}
