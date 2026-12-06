package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.maximasoft.direksiyon.ui.CreditsView;
import com.maximasoft.direksiyon.engine.T;

/** "Hakkında": credits that scroll upwards. */
public class AboutActivity extends Screen {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, T.t("Hakkında", "About")));
        String version = "";
        try { version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception ignored) {}
        String[] lines = T.en ? new String[]{
                "#Driving Test Simulator TR", "Version " + version, "",
                "*Developed by Maximasoft", "*for training purposes.", "",
                "#Goal", "Teach the Turkish traffic rules safely,", "by making mistakes with spoken feedback.", "",
                "#Rules and Sources", "Turkish Highway Traffic Law No. 2918", "Highway Traffic Regulation",
                "MEB Driving School Regulation", "Driving Test Evaluation Form (Annex 4)",
                "Regulation on Traffic Signs", "KGM Traffic Signs Handbook", "OpenStreetMap contributors (ODbL)", "",
                "#Features", "14 lessons · 7 exam scenarios · free drive", "40+ rule checks · personal voice instructor",
                "Real indicator stalk · cockpit view", "Tow truck and ambulance scenes", "Sign guide · e-exam style quiz", "",
                "#Notice", "This app does not replace the official test.", "Check the Official Gazette for current rules.", "",
                "#Thanks", "To everyone who wears a seat belt,", "signals and gives way to pedestrians.", "",
                "*Have a safe journey!", "", "© 2026 Maximasoft"} : new String[]{
                "#Direksiyon Sınavı Simülatörü", "Sürüm " + version, "",
                "*Maximasoft tarafından", "*eğitim amaçlı geliştirilmiştir.", "",
                "#Amaç", "Türkiye trafik kurallarını güvenli bir ortamda,", "hata yaparak ve sesli geri bildirimle öğretmek.", "",
                "#Kurallar ve Kaynaklar", "2918 sayılı Karayolları Trafik Kanunu", "Karayolları Trafik Yönetmeliği",
                "MEB Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği", "Direksiyon Sınavı Değerlendirme Formu (EK-4)",
                "Trafik İşaretleri Hakkında Yönetmelik", "KGM Trafik İşaretleri El Kitabı", "OpenStreetMap katkıcıları (ODbL)", "",
                "#Özellikler", "14 ders · 7 sınav senaryosu · serbest sürüş", "40+ kural denetimi · kişisel sesli eğitmen", "Gerçek sinyal kolu · kokpit görünümü", "Çekici ve ambulans sahneleri", "Levha rehberi · e-sınav tarzı sorular", "",
                "#Uyarı", "Bu uygulama resmî sınavın yerine geçmez.", "Güncel mevzuat için Resmî Gazete esas alınmalıdır.",
                "Mağaza adları yalnızca tanıdık bir şehir", "görünümü için kullanılmıştır.", "",
                "#Teşekkürler", "Emniyet kemerini takan, sinyal veren", "ve yayaya yol veren herkese.", "",
                "*İyi yolculuklar!", "", "© 2026 Maximasoft"};
        root.addView(new CreditsView(this, lines), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
    }
}
