package com.maximasoft.direksiyon.engine;

/**
 * Every rule the simulator checks, with its exam weight and the Turkish legal basis.
 *
 * Weights follow the colour groups of the MEB "Direksiyon Eğitimi Dersi Sınavı Değerlendirme Formu"
 * (Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği, EK-4): RED = the exam ends immediately,
 * YELLOW = two of them fail the exam, BLUE = minor (point deduction). The exact list of the
 * official form must be checked against the current Resmî Gazete text (see docs/KAYNAKLAR.md).
 */
public enum Rule {
    // --- kalkış öncesi / hazırlık ---
    NO_BELT(Sev.YELLOW, "Emniyet kemeri takılmadı",
            "Araç hareket etmeden önce sürücü emniyet kemerini takmalıdır.",
            "KTK 2918 Md. 78"),
    NO_SEAT(Sev.BLUE, "Koltuk ayarı yapılmadı",
            "Kalkıştan önce koltuk, pedallara ve direksiyona rahat ulaşılacak şekilde ayarlanmalıdır.",
            "MEB sınav formu – araca hazırlık"),
    NO_MIRROR_SETUP(Sev.BLUE, "Aynalar ayarlanmadı",
            "Kalkıştan önce iç ve dış dikiz aynaları ayarlanmalıdır.",
            "MEB sınav formu – araca hazırlık"),
    HANDBRAKE_ON(Sev.YELLOW, "El freni çekili hareket",
            "El freni indirilmeden hareket etmek frenlere zarar verir ve sınavda hatadır.",
            "MEB sınav formu – kalkış"),
    PULL_OUT_NO_SIGNAL(Sev.YELLOW, "Kalkışta sinyal verilmedi",
            "Park yerinden trafiğe çıkarken sola sinyal verilmeli ve aynalardan kontrol yapılmalıdır.",
            "KTK 2918 Md. 53 / 56"),
    PULL_OUT_NO_MIRROR(Sev.BLUE, "Kalkışta ayna kontrolü yapılmadı",
            "Trafiğe çıkmadan önce dikiz aynaları ve kör nokta kontrol edilmelidir.",
            "MEB sınav formu – kalkış"),
    STALL(Sev.YELLOW, "Motor stop etti",
            "Manuel vitesli araçta durmadan önce debriyaja basılmalı, kalkışta birinci vites kullanılmalıdır.",
            "MEB sınav formu – araç kullanımı"),

    // --- hız ---
    SPEEDING(Sev.YELLOW, "Hız sınırı aşıldı",
            "Levhada veya yönetmelikte belirtilen azami hız aşılmamalıdır.",
            "KTK 2918 Md. 51, KTY Md. 100"),
    SPEEDING_HEAVY(Sev.RED, "Hız sınırı büyük oranda aşıldı",
            "Azami hız sınırını çok aşmak kaza riskini katlar; sınav görevlisi sınavı sonlandırır.",
            "KTK 2918 Md. 51"),
    FAST_TURN(Sev.YELLOW, "Dönüşe hızlı girildi",
            "Kavşaklarda ve dönüşlerde hız, aracı tam kontrol edebilecek şekilde azaltılmalıdır.",
            "KTK 2918 Md. 52"),

    // --- ışık / levha ---
    RED_LIGHT(Sev.RED, "Kırmızı ışıkta geçildi",
            "Kırmızı ışık yanarken durma çizgisinin gerisinde durulmalıdır. Kırmızı-sarı birlikte yandığında da henüz geçilmez.",
            "KTK 2918 Md. 47"),
    YELLOW_LIGHT(Sev.BLUE, "Sarı ışıkta durulabilecekken geçildi",
            "Sarı ışık 'dur' anlamına gelir; güvenle durulamayacak kadar yakın değilseniz durmalısınız.",
            "KTK 2918 Md. 47, KTY"),
    STOP_LINE(Sev.YELLOW, "Durma çizgisi geçildi",
            "Kırmızı ışıkta veya DUR levhasında aracın ön tamponu durma çizgisini geçmemelidir.",
            "KTK 2918 Md. 47"),
    STOP_SIGN(Sev.RED, "DUR levhasında tam durulmadı",
            "DUR levhası bulunan yerde araç mutlaka tam durdurulur, sonra yol kontrol edilerek geçilir.",
            "KTK 2918 Md. 47, Trafik İşaretleri Yönetmeliği"),
    NO_ENTRY_WRONG_WAY(Sev.RED, "Ters yöne girildi",
            "Karşı yönden gelen trafiğe ayrılmış şeride veya ters yöne girilmez.",
            "KTK 2918 Md. 46"),
    SOLID_LINE(Sev.YELLOW, "Devamlı çizgi üzerinden şerit değiştirildi",
            "Kavşak yaklaşımındaki devamlı (düz) çizgi şerit değiştirmenin yasak olduğunu gösterir.",
            "KTK 2918 Md. 56, Trafik İşaretleri Yönetmeliği"),

    // --- geçiş hakkı ---
    YIELD_JUNCTION(Sev.RED, "Kavşakta geçiş hakkına uyulmadı",
            "YOL VER / DUR levhalı kavşakta ana yoldaki araçlara yol verilmelidir.",
            "KTK 2918 Md. 57"),
    YIELD_RIGHT(Sev.RED, "Sağdan gelen araca yol verilmedi",
            "Kontrolsüz kavşakta sağdan gelen araca geçiş hakkı verilir.",
            "KTK 2918 Md. 57"),
    YIELD_ROUNDABOUT(Sev.RED, "Dönel kavşaktaki araca yol verilmedi",
            "Dönel kavşağa girerken kavşak içindeki araçlara geçiş hakkı verilmelidir.",
            "KTY Md. 57"),
    YIELD_ONCOMING(Sev.RED, "Sola dönüşte karşıdan gelene yol verilmedi",
            "Sola dönen sürücü, karşı yönden gelip düz geçen veya sağa dönen araçlara yol vermelidir.",
            "KTK 2918 Md. 57"),
    PEDESTRIAN(Sev.RED, "Yaya geçidinde yayaya yol verilmedi",
            "Yaya geçidine yaklaşırken yavaşlanır; geçitteki yayalara geçiş hakkı verilmek için durulur.",
            "KTK 2918 Md. 74"),
    STOP_ON_CROSSWALK(Sev.BLUE, "Yaya geçidi üzerinde duruldu",
            "Yaya geçidinin üzerinde durmak yayaların geçişini engeller; çizginin gerisinde durulmalıdır.",
            "KTK 2918 Md. 60-61"),
    EMERGENCY(Sev.RED, "Geçiş üstünlüğü olan araca yol verilmedi",
            "Işıklı ve sesli uyarı veren ambulans, itfaiye, polis aracına sağa yanaşıp yavaşlayarak yol verilir.",
            "KTK 2918 (geçiş üstünlüğü hükümleri)"),
    RAILWAY(Sev.RED, "Hemzemin geçitte kapalı bariyer/ışıkta geçildi",
            "Bariyer kapanırken, kapalıyken veya ışıklı uyarı yanarken hemzemin geçide girilmez.",
            "KTK 2918 Md. 72"),

    // --- sinyal / şerit ---
    TURN_NO_SIGNAL(Sev.RED, "Dönüşte sinyal verilmedi",
            "Dönüşlerden önce, dönüş yönünü gösteren sinyal zamanında verilmelidir.",
            "KTK 2918 Md. 53"),
    TURN_WRONG_SIGNAL(Sev.RED, "Yanlış yöne sinyal verildi",
            "Verilen sinyal yapılacak manevrayla aynı yönde olmalıdır.",
            "KTK 2918 Md. 53"),
    LATE_SIGNAL(Sev.BLUE, "Sinyal geç verildi",
            "Sinyal, manevradan yeterince önce (yerleşim yerinde yaklaşık 30 m) verilmelidir.",
            "KTY – dönüş kuralları"),
    LANE_NO_SIGNAL(Sev.YELLOW, "Şerit değiştirirken sinyal verilmedi",
            "Şerit değiştirmeden önce sinyal verilip aynalar kontrol edilmelidir.",
            "KTK 2918 Md. 56"),
    LANE_NO_MIRROR(Sev.BLUE, "Manevra öncesi ayna kontrolü yapılmadı",
            "Şerit değiştirme ve dönüşlerden önce dikiz aynaları kontrol edilmelidir.",
            "MEB sınav formu – trafikte seyir"),
    WRONG_LANE_TURN(Sev.YELLOW, "Dönüş için yanlış şerit",
            "Sağa dönüş en sağ şeritten, sola dönüş en sol şeritten yapılmalıdır.",
            "KTK 2918 Md. 53"),
    SIGNAL_LEFT_ON(Sev.BLUE, "Sinyal açık unutuldu",
            "Manevra bitince sinyal kapatılmalıdır; açık sinyal diğer sürücüleri yanıltır.",
            "KTY – işaret verme"),
    ROUNDABOUT_EXIT_SIGNAL(Sev.BLUE, "Dönel kavşaktan çıkarken sağa sinyal verilmedi",
            "Dönel kavşaktan çıkmadan önce sağa sinyal verilmelidir.",
            "KTY – dönel kavşak"),
    FOLLOW_DISTANCE(Sev.BLUE, "Takip mesafesi kısa",
            "Öndeki araçla en az hızınızın yarısı kadar metre (ör. 50 km/s'te 25 m) mesafe bırakın.",
            "KTK 2918 Md. 56"),

    // --- ışıklar / korna ---
    NO_HEADLIGHTS(Sev.YELLOW, "Gece farlar yakılmadı",
            "Gece ve görüşün azaldığı durumlarda kısa huzmeli farlar yakılmalıdır.",
            "KTK 2918 Md. 64"),
    HIGH_BEAM(Sev.BLUE, "Karşıdan araç gelirken uzun far",
            "Karşıdan araç gelirken uzun huzmeli far kısa hüzmeye çevrilmelidir.",
            "KTK 2918 Md. 64"),
    HORN(Sev.BLUE, "Gereksiz korna kullanımı",
            "Korna yalnızca tehlikeyi önlemek için kullanılır; hastane bölgesinde korna çalmak yasaktır.",
            "KTY – sesli uyarı"),

    // --- park ---
    PARK_FORBIDDEN(Sev.YELLOW, "Park yasağı olan yere park edildi",
            "Yaya geçidi ve kavşaklara 5 m, otobüs durağına 15 m mesafe içinde park edilmez.",
            "KTK 2918 Md. 60-61"),
    PARK_INCOMPLETE(Sev.BLUE, "Park işlemi tamamlanmadı",
            "Park ettikten sonra el freni çekilir, vites P'ye (veya 1/R'ye) alınır ve motor durdurulur.",
            "MEB sınav formu – park"),

    // --- talimat / kaza ---
    INSTRUCTION(Sev.BLUE, "Sınav görevlisinin talimatına uyulmadı",
            "Görevlinin istediği yöne gidilmedi. Talimatı dikkatle dinleyin.",
            "MEB sınav formu"),
    CRASH(Sev.RED, "Çarpışma",
            "Bir araca veya engele çarpıldı. Hızınızı ve mesafenizi koruyun.",
            "KTK 2918 Md. 52, 56"),
    HIT_PEDESTRIAN(Sev.RED, "Yayaya çarpıldı",
            "Yayaya çarpmak sınavı doğrudan sonlandırır. Yaya geçitlerine yavaş yaklaşın.",
            "KTK 2918 Md. 74");

    public enum Sev {
        RED("Kırmızı", 30, 0xFFE53935),
        YELLOW("Sarı", 10, 0xFFFFB300),
        BLUE("Mavi", 4, 0xFF1E88E5);
        public final String label;
        public final int points;
        public final int color;
        Sev(String l, int p, int c) { label = l; points = p; color = c; }
    }

    public final Sev sev;
    public final String title, explain, ref;

    Rule(Sev sev, String title, String explain, String ref) {
        this.sev = sev;
        this.title = title;
        this.explain = explain;
        this.ref = ref;
    }
}
