package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.maximasoft.direksiyon.ui.CreditsView;

/** "Hakkında": credits that scroll upwards. */
public class AboutActivity extends Screen {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, "Hakkında"));
        String version = "";
        try { version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception ignored) {}
        String[] lines = {
                "#Direksiyon Sınavı Simülatörü", "Sürüm " + version, "",
                "*Maximasoft tarafından", "*eğitim amaçlı geliştirilmiştir.", "",
                "#Amaç", "Türkiye trafik kurallarını güvenli bir ortamda,", "hata yaparak ve sesli geri bildirimle öğretmek.", "",
                "#Kurallar ve Kaynaklar", "2918 sayılı Karayolları Trafik Kanunu", "Karayolları Trafik Yönetmeliği",
                "MEB Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği", "Direksiyon Sınavı Değerlendirme Formu (EK-4)",
                "Trafik İşaretleri Hakkında Yönetmelik", "KGM Trafik İşaretleri El Kitabı", "OpenStreetMap katkıcıları (ODbL)", "",
                "#Özellikler", "14 ders · 3 sınav parkuru · serbest sürüş", "40+ kural denetimi · sesli eğitmen", "Levha rehberi · e-sınav tarzı sorular", "",
                "#Uyarı", "Bu uygulama resmî sınavın yerine geçmez.", "Güncel mevzuat için Resmî Gazete esas alınmalıdır.",
                "Mağaza adları yalnızca tanıdık bir şehir", "görünümü için kullanılmıştır.", "",
                "#Teşekkürler", "Emniyet kemerini takan, sinyal veren", "ve yayaya yol veren herkese.", "",
                "*İyi yolculuklar!", "", "© 2026 Maximasoft"};
        root.addView(new CreditsView(this, lines), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
    }
}
