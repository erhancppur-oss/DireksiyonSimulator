package com.maximasoft.direksiyon;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.maximasoft.direksiyon.engine.T;

/** Legal basis and data sources used by the simulator. */
public class SourcesActivity extends Screen {
    static final String[][] SOURCES = {
            {"2918 sayılı Karayolları Trafik Kanunu", "Işık ve levhalara uyma (Md. 47), hız (Md. 51-52), dönüş (Md. 53), şerit ve takip mesafesi (Md. 56), kavşaklar (Md. 57), park (Md. 60-61), ışıklar (Md. 64), demiryolu geçitleri (Md. 72), yayalar (Md. 74), emniyet kemeri (Md. 78).", "https://www.mevzuat.gov.tr/mevzuat?MevzuatNo=2918&MevzuatTur=1&MevzuatTertip=5"},
            {"Karayolları Trafik Yönetmeliği", "Hız sınırları tablosu (Md. 100), geçiş hakkı ve dönel kavşak, sinyal ve şerit kuralları. Değişiklikler için Resmî Gazete takip edilmelidir.", "https://www.mevzuat.gov.tr/mevzuat?MevzuatNo=4685&MevzuatTur=7&MevzuatTertip=5"},
            {"MEB Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği – EK-4 Direksiyon Eğitimi Dersi Sınav Değerlendirme Formu", "Kırmızı (sınavı bitiren), sarı (iki tanesi başarısızlık) ve mavi hata grupları, 70 puan geçme notu. Simülatördeki hata renkleri bu forma göre modellenmiştir.", "https://www.mevzuat.gov.tr/"},
            {"MEB MTSK Sınav Kılavuzu ve e-Sınav", "Elektronik sınav (Trafik ve Çevre Bilgisi, İlk Yardım, Araç Tekniği, Trafik Adabı) ve direksiyon sınavı uygulama esasları.", "https://odsgm.meb.gov.tr/"},
            {"Trafik İşaretleri Hakkında Yönetmelik ve KGM Trafik İşaretleri El Kitabı", "T (tehlike uyarı), TT (trafik tanzim), B (bilgi) levhalarının şekil, renk ve anlamları; yer işaretleri.", "https://www.kgm.gov.tr/"},
            {"OpenStreetMap / Overpass API", "Gerçek yolların şerit sayısı (lanes), hız (maxspeed), trafik ışığı (highway=traffic_signals), yaya geçidi (highway=crossing), dönel kavşak (junction=roundabout), hemzemin geçit (railway=level_crossing) verileri. Gerçek sınav güzergâhlarını parkura çevirmek için kullanılabilir. © OpenStreetMap katkıcıları, ODbL.", "https://www.openstreetmap.org/"},
            {"Mapillary / KartaView", "Sokak seviyesi açık fotoğraflar: levhaların gerçekte nerede ve hangi yükseklikte durduğunu referans almak için.", "https://www.mapillary.com/"},
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, T.t("Kaynaklar ve Mevzuat", "Sources & Turkish Regulations")));
        ScrollView sv = new ScrollView(this);
        LinearLayout list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 14));
        TextView warn = Ui.text(this, T.t("Bu uygulama eğitim amaçlıdır; resmî sınavın yerine geçmez. Kurallar, hız sınırları ve sınav formu zaman içinde değişebilir. "
                + "Güncel ve bağlayıcı metinler için Resmî Gazete ve mevzuat.gov.tr esas alınmalıdır.",
                "This app is for training only and does not replace the official test. It teaches the Turkish traffic rules; rules, speed limits and the exam form may change. "
                + "The Official Gazette and mevzuat.gov.tr are the binding sources (in Turkish)."), 14, 0xFFFFE082, false);
        warn.setPadding(0, 0, 0, Ui.dp(this, 8));
        list.addView(warn);
        list.addView(Ui.button(this, T.t("ℹ️  Hakkında ve sürüm bilgisi", "ℹ️  About and version"), Ui.CARD2,
                v -> startActivity(new Intent(this, AboutActivity.class))), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 46)));
        for (String[] s : SOURCES) {
            LinearLayout card = Ui.vbox(this);
            card.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 12)));
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
            card.addView(Ui.text(this, s[0], 16, Ui.TEXT, true));
            card.addView(Ui.text(this, s[1], 13, Ui.SUB, false));
            TextView link = Ui.text(this, s[2], 12, 0xFF64B5F6, false);
            link.setOnClickListener(v -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(s[2]))); } catch (Exception ignored) {}
            });
            card.addView(link);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.setMargins(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            list.addView(card, p);
        }
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        addBanner();
    }
}
