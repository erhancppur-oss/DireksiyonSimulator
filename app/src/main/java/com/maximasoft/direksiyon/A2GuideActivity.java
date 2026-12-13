package com.maximasoft.direksiyon;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.maximasoft.direksiyon.engine.T;

/** A2 licence guide: requirements, the course and road test, protective gear and common faults. */
public class A2GuideActivity extends Screen {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        root.addView(Ui.header(this, T.t("A2 Motosiklet Ehliyeti Rehberi", "A2 Motorcycle Licence Guide")));
        ScrollView sv = new ScrollView(this);
        LinearLayout list = Ui.vbox(this);
        list.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 16));
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        String[][] tr = {
                {"🏍️ A2 sınıfı nedir?", "Gücü 35 kW'ı ve güç/ağırlık oranı 0,2 kW/kg'ı geçmeyen motosikletleri kullanma belgesidir (çoğunlukla 250–500 cm³; daha büyük motorlar yetkili serviste 35 kW'a kısıtlanırsa kullanılabilir). 125 cm³'e kadar A1, sınırsız güç A sınıfıdır."},
                {"📋 Şartlar ve başvuru", "• 18 yaşını doldurmuş olmak\n• Sürücü olur sağlık raporu\n• En az ilkokul diploması\n• Kimlik ve biyometrik fotoğraf\nBaşvuru, MEB'e bağlı bir özel motorlu taşıt sürücüleri kursundan yapılır. B sınıfı belgesi olanlar için kurs programı ve ücreti farklıdır; güncel durumu kursunuzdan öğrenin."},
                {"📚 Eğitim", "Teorik dersler (trafik, ilk yardım, araç tekniği, trafik adabı) ve kurs motosikletiyle direksiyon eğitimi alınır. Kurslar direksiyon eğitimini genellikle 12 ders saati olarak planlar; dersler sınav alanında ve trafikte yapılır."},
                {"📝 Yazılı sınav (e-Sınav)", "Elektronik ortamda çoktan seçmeli sınavdır; 70 puan ve üzeri başarılı sayılır. Uygulamadaki \"A2 Teori Soruları\" ile çalışabilirsiniz."},
                {"🎯 Direksiyon sınavı – pist (sınav alanı)", "Kurs motosikletiyle yapılır, kendi motosikletinizle girilmez. Sıra:\n1. Araç bilgisi soruları (frenler, debriyaj, vites, göstergeler, lastik ve zincir)\n2. Kalkış ve hareket\n3. Slalom: 9 koni arasında, sağdan başlayarak\n4. Sekiz çizme: 7 m çaplı iki çember içinde\n5. Denge çizgisi: 20 m uzunluk, 20 cm genişlik\n6. U dönüşü: 6 m × 8 m alanda\n7. Hızlanma-durma: 30 m'de 40 km/s, sonraki 30 m'de durma\n8. Engelden kaçınma: 20 km/s, engele 3 m kala 1 m'lik boşluktan geçiş\n9. Ani fren: 20 km/s'den\nUygulamadaki \"A2 Pist Sınavı\" bu aşamaları sırayla yaptırır."},
                {"🚦 Direksiyon sınavı – akan trafik", "Pisti geçen aday trafiğe çıkar. Sınav görevlisi arkadan araçla takip eder ve talimatları telsizle (kask içindeki kulaklıkla) verir. Durup kalkma, kavşaklar, şerit değiştirme, sinyal ve omuz kontrolü değerlendirilir. Sınavın tamamı yaklaşık 35 dakika sürer. Uygulamadaki \"A2 Trafik Sınavı\" bu bölümü kask kamerası görünümüyle canlandırır."},
                {"⛑️ Koruyucu donanım", "Kask (çene kayışı bağlı), eldiven, korumalı mont, dizlik, dirseklik ve bilekleri kapatan bot. Donanımı eksik aday sınava alınmayabilir; kaskı olmayan aday sınava alınmaz. Kurslar sınav için kask, eldiven, dizlik ve dirseklik verir."},
                {"⚠️ Sık yapılan hatalar", "• Düşük hızda ayağı yere koymak\n• Koniye çarpmak, çizgi ya da alan dışına çıkmak\n• Kalkışta motoru stop ettirmek\n• Yan sehpayı kaldırmadan hareket etmek\n• Sinyali vermemek ya da kapatmayı unutmak\n• Kalkışta ve şerit değiştirirken omuz kontrolü yapmamak\n• Hızlanma-durmada yalnız arka freni kullanmak"},
                {"ℹ️ Not", "Ölçüler ve sıra, sürücü kurslarının yayımladığı bilgilere ve MEB yönetmeliğine dayanır; sınav merkezine göre farklılık gösterebilir. Güncel ve bağlayıcı bilgi için kursunuza ve Resmî Gazete'ye başvurun."}};
        String[][] en = {
                {"🏍️ What is class A2?", "The licence for motorcycles of at most 35 kW with a power-to-weight ratio of at most 0.2 kW/kg (mostly 250–500 cc; bigger bikes restricted to 35 kW by a dealer also qualify). Up to 125 cc is A1, unlimited power is class A."},
                {"📋 Requirements", "• At least 18 years old\n• Medical certificate for drivers\n• At least primary-school diploma\n• ID and biometric photo\nYou apply through a private driving school supervised by the Turkish Ministry of Education (MEB). Holders of a class B licence follow a different programme; ask your school."},
                {"📚 Training", "Theory lessons (traffic, first aid, vehicle technology, road manners) and riding lessons on the school's motorcycle. Schools usually plan 12 riding lessons, in the test area and in traffic."},
                {"📝 Theory exam (e-Sınav)", "A computer-based multiple-choice exam (in Turkish); 70 points or more passes. Practise with \"A2 Theory Quiz\"."},
                {"🎯 Riding test – the course", "Taken on the school's bike. Order:\n1. Vehicle questions (brakes, clutch, gears, instruments, tyres and chain)\n2. Moving off\n3. Slalom through 9 cones, starting on the right\n4. Figure of eight inside two 7 m circles\n5. Balance line: 20 m long, 20 cm wide\n6. U-turn in a 6 m × 8 m box\n7. 40 km/h within 30 m, stop within the next 30 m\n8. Obstacle avoidance at 20 km/h through a 1 m gap\n9. Emergency stop from 20 km/h\nThe \"A2 Course Test\" in the app follows this order."},
                {"🚦 Riding test – the road", "After the course you ride in traffic. The examiner follows in a car and gives instructions by radio (an earpiece in the helmet). Stops and starts, junctions, lane changes, signals and shoulder checks are assessed. The whole test takes about 35 minutes. \"A2 Road Test\" recreates it from a helmet-camera view."},
                {"⛑️ Protective gear", "Helmet (chin strap fastened), gloves, armoured jacket, knee and elbow pads and boots covering the ankles. Without a helmet you are not examined. Schools lend a helmet, gloves and pads for the test."},
                {"⚠️ Common faults", "• Putting a foot down at low speed\n• Hitting a cone, leaving a line or area\n• Stalling when moving off\n• Riding with the side stand down\n• Forgetting to signal or to cancel the signal\n• No shoulder check when moving off or changing lanes\n• Using only the rear brake in the stopping test"},
                {"ℹ️ Note", "Dimensions and order are based on the MEB regulation and information published by Turkish riding schools; they may differ between test centres. Check with your school and the Official Gazette for binding information."}};
        String[][] s = T.en ? en : tr;
        for (String[] sec : s) {
            LinearLayout c = Ui.vbox(this);
            c.setBackground(Ui.round(Ui.CARD, Ui.dp(this, 16)));
            c.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));
            c.addView(Ui.text(this, sec[0], 17, 0xFFFFD54F, true));
            TextView t = Ui.text(this, sec[1], 14.5f, Ui.TEXT, false);
            t.setPadding(0, Ui.dp(this, 6), 0, 0);
            t.setLineSpacing(0, 1.15f);
            c.addView(t);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            list.addView(c, lp);
        }
        addBanner();
    }
}
