package com.maximasoft.direksiyon.engine;

/**
 * Every rule the simulator checks, with its exam weight and the Turkish legal basis.
 *
 * Weights follow the colour groups of the MEB "Direksiyon Eğitimi Dersi Sınavı Değerlendirme Formu"
 * (Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği, EK-4): RED = the exam ends immediately,
 * YELLOW = two of them fail the exam, BLUE = minor (point deduction). The exact list of the
 * official form must be checked against the current Resmî Gazete text (see docs/KAYNAKLAR.md).
 *
 * The rules are always the Turkish ones; only their wording is available in Turkish and English.
 */
public enum Rule {
    // --- kalkış öncesi / hazırlık ---
    NO_BELT(Sev.YELLOW, "Emniyet kemeri takılmadı",
            "Araç hareket etmeden önce sürücü emniyet kemerini takmalıdır.",
            "Seat belt not fastened",
            "The driver must fasten the seat belt before the car moves.",
            "KTK 2918 Md. 78"),
    NO_HELMET(Sev.RED, "Kask takılmadan sürüş",
            "Motosiklet sürücüsü ve yolcusu çene kayışı bağlı, standarda uygun koruma başlığı (kask) takmak zorundadır. Kasksız aday sınava alınmaz.",
            "Riding without a helmet",
            "Riders and passengers must wear an approved helmet with the chin strap fastened. Without a helmet the candidate is not examined.",
            "KTK 2918 Md. 78, KTY Md. 150"),
    NO_GEAR(Sev.YELLOW, "Koruyucu donanım eksik",
            "Sınava ve sürüşe eldiven, mont, dizlik/dirseklik ve bilekleri kapatan botla çıkılmalıdır.",
            "Protective gear missing",
            "Ride (and take the test) with gloves, a jacket, knee/elbow pads and boots that cover the ankles.",
            "MEB motosiklet sınavı – koruyucu donanım"),
    SIDESTAND(Sev.YELLOW, "Yan sehpa açıkken hareket",
            "Kalkıştan önce yan sehpa tamamen kaldırılmalıdır; açık sehpa virajda yere değip düşmeye neden olur.",
            "Moving with the side stand down",
            "Fold the side stand fully before moving off; a lowered stand can touch the road in a bend and cause a fall.",
            "MEB sınav formu – kalkış"),
    NO_SEAT(Sev.BLUE, "Koltuk ayarı yapılmadı",
            "Kalkıştan önce koltuk, pedallara ve direksiyona rahat ulaşılacak şekilde ayarlanmalıdır.",
            "Seat not adjusted",
            "Before moving off, adjust the seat so you can reach the pedals and the wheel comfortably.",
            "MEB sınav formu – araca hazırlık"),
    NO_MIRROR_SETUP(Sev.BLUE, "Aynalar ayarlanmadı",
            "Kalkıştan önce iç ve dış dikiz aynaları ayarlanmalıdır.",
            "Mirrors not adjusted",
            "Adjust the inside and outside mirrors before moving off.",
            "MEB sınav formu – araca hazırlık"),
    HANDBRAKE_ON(Sev.YELLOW, "El freni çekili hareket",
            "El freni indirilmeden hareket etmek frenlere zarar verir ve sınavda hatadır.",
            "Driving with the handbrake on",
            "Moving with the handbrake applied damages the brakes and is a fault in the test.",
            "MEB sınav formu – kalkış"),
    PULL_OUT_NO_SIGNAL(Sev.YELLOW, "Kalkışta sinyal verilmedi",
            "Park yerinden trafiğe çıkarken sola sinyal verilmeli ve aynalardan kontrol yapılmalıdır.",
            "No signal when pulling out",
            "When pulling out into traffic, signal left and check your mirrors.",
            "KTK 2918 Md. 53 / 56"),
    PULL_OUT_NO_MIRROR(Sev.BLUE, "Kalkışta ayna kontrolü yapılmadı",
            "Trafiğe çıkmadan önce dikiz aynaları ve kör nokta kontrol edilmelidir.",
            "No mirror check when pulling out",
            "Check the mirrors and the blind spot before joining traffic.",
            "MEB sınav formu – kalkış"),
    STALL(Sev.YELLOW, "Motor stop etti",
            "Manuel vitesli araçta durmadan önce debriyaja basılmalı, kalkışta birinci vites kullanılmalıdır.",
            "Engine stalled",
            "In a manual car press the clutch before stopping and use first gear to move off.",
            "MEB sınav formu – araç kullanımı"),

    // --- hız ---
    SPEEDING(Sev.YELLOW, "Hız sınırı aşıldı",
            "Levhada veya yönetmelikte belirtilen azami hız aşılmamalıdır.",
            "Speed limit exceeded",
            "Do not exceed the maximum speed shown on the sign or set by the regulation.",
            "KTK 2918 Md. 51, KTY Md. 100"),
    SPEEDING_HEAVY(Sev.RED, "Hız sınırı büyük oranda aşıldı",
            "Azami hız sınırını çok aşmak kaza riskini katlar; sınav görevlisi sınavı sonlandırır.",
            "Speed limit greatly exceeded",
            "Going far above the limit multiplies the risk of a crash; the examiner ends the test.",
            "KTK 2918 Md. 51"),
    FAST_TURN(Sev.YELLOW, "Dönüşe hızlı girildi",
            "Kavşaklarda ve dönüşlerde hız, aracı tam kontrol edebilecek şekilde azaltılmalıdır.",
            "Turn taken too fast",
            "At junctions and turns, slow down enough to keep full control of the car.",
            "KTK 2918 Md. 52"),

    // --- ışık / levha ---
    RED_LIGHT(Sev.RED, "Kırmızı ışıkta geçildi",
            "Kırmızı ışık yanarken durma çizgisinin gerisinde durulmalıdır. Kırmızı-sarı birlikte yandığında da henüz geçilmez.",
            "Ran a red light",
            "On red you must stop behind the stop line. Red and amber together also still means do not go.",
            "KTK 2918 Md. 47"),
    YELLOW_LIGHT(Sev.BLUE, "Sarı ışıkta durulabilecekken geçildi",
            "Sarı ışık 'dur' anlamına gelir; güvenle durulamayacak kadar yakın değilseniz durmalısınız.",
            "Went through amber when you could stop",
            "Amber means stop; unless you are too close to stop safely, you must stop.",
            "KTK 2918 Md. 47, KTY"),
    STOP_LINE(Sev.YELLOW, "Durma çizgisi geçildi",
            "Kırmızı ışıkta veya DUR levhasında aracın ön tamponu durma çizgisini geçmemelidir.",
            "Stopped past the stop line",
            "At a red light or a STOP sign the front bumper must not cross the stop line.",
            "KTK 2918 Md. 47"),
    STOP_SIGN(Sev.RED, "DUR levhasında tam durulmadı",
            "DUR levhası bulunan yerde araç mutlaka tam durdurulur, sonra yol kontrol edilerek geçilir.",
            "No full stop at the STOP sign",
            "At a STOP sign the car must come to a complete stop; then check the road and go.",
            "KTK 2918 Md. 47, Trafik İşaretleri Yönetmeliği"),
    NO_ENTRY_WRONG_WAY(Sev.RED, "Ters yöne girildi",
            "Karşı yönden gelen trafiğe ayrılmış şeride veya ters yöne girilmez.",
            "Drove the wrong way",
            "Never enter the lane reserved for oncoming traffic or drive against the flow.",
            "KTK 2918 Md. 46"),
    SOLID_LINE(Sev.YELLOW, "Devamlı çizgi üzerinden şerit değiştirildi",
            "Kavşak yaklaşımındaki devamlı (düz) çizgi şerit değiştirmenin yasak olduğunu gösterir.",
            "Changed lanes over a solid line",
            "A solid line on the approach to a junction means changing lanes is forbidden.",
            "KTK 2918 Md. 56, Trafik İşaretleri Yönetmeliği"),

    // --- geçiş hakkı ---
    YIELD_JUNCTION(Sev.RED, "Kavşakta geçiş hakkına uyulmadı",
            "YOL VER / DUR levhalı kavşakta ana yoldaki araçlara yol verilmelidir.",
            "Failed to give way at the junction",
            "At a GIVE WAY / STOP junction you must give way to traffic on the main road.",
            "KTK 2918 Md. 57"),
    YIELD_RIGHT(Sev.RED, "Sağdan gelen araca yol verilmedi",
            "Kontrolsüz kavşakta sağdan gelen araca geçiş hakkı verilir.",
            "Did not give way to traffic from the right",
            "At an uncontrolled junction, traffic coming from the right has priority.",
            "KTK 2918 Md. 57"),
    YIELD_ROUNDABOUT(Sev.RED, "Dönel kavşaktaki araca yol verilmedi",
            "Dönel kavşağa girerken kavşak içindeki araçlara geçiş hakkı verilmelidir.",
            "Did not give way on the roundabout",
            "When entering a roundabout, give way to vehicles already on it.",
            "KTY Md. 57"),
    YIELD_ONCOMING(Sev.RED, "Sola dönüşte karşıdan gelene yol verilmedi",
            "Sola dönen sürücü, karşı yönden gelip düz geçen veya sağa dönen araçlara yol vermelidir.",
            "Turned left across oncoming traffic",
            "When turning left, give way to oncoming traffic going straight or turning right.",
            "KTK 2918 Md. 57"),
    PEDESTRIAN(Sev.RED, "Yaya geçidinde yayaya yol verilmedi",
            "Yaya geçidine yaklaşırken yavaşlanır; geçitteki yayalara geçiş hakkı verilmek için durulur.",
            "Did not give way to a pedestrian",
            "Slow down approaching a zebra crossing and stop for pedestrians on it.",
            "KTK 2918 Md. 74"),
    STOP_ON_CROSSWALK(Sev.BLUE, "Yaya geçidi üzerinde duruldu",
            "Yaya geçidinin üzerinde durmak yayaların geçişini engeller; çizginin gerisinde durulmalıdır.",
            "Stopped on the crossing",
            "Stopping on a pedestrian crossing blocks pedestrians; stop behind the line.",
            "KTK 2918 Md. 60-61"),
    EMERGENCY(Sev.RED, "Geçiş üstünlüğü olan araca yol verilmedi",
            "Işıklı ve sesli uyarı veren ambulans, itfaiye, polis aracına sağa yanaşıp yavaşlayarak yol verilir.",
            "Did not make way for an emergency vehicle",
            "Pull over to the right and slow down for ambulances, fire engines and police with lights and sirens.",
            "KTK 2918 (geçiş üstünlüğü hükümleri)"),
    RAILWAY(Sev.RED, "Hemzemin geçitte kapalı bariyer/ışıkta geçildi",
            "Bariyer kapanırken, kapalıyken veya ışıklı uyarı yanarken hemzemin geçide girilmez.",
            "Crossed the railway with barriers down",
            "Never enter a level crossing while the barriers are closing or closed, or the lights are flashing.",
            "KTK 2918 Md. 72"),

    // --- sinyal / şerit ---
    TURN_NO_SIGNAL(Sev.RED, "Dönüşte sinyal verilmedi",
            "Dönüşlerden önce, dönüş yönünü gösteren sinyal zamanında verilmelidir.",
            "No signal for the turn",
            "Signal the direction of the turn in good time before turning.",
            "KTK 2918 Md. 53"),
    TURN_WRONG_SIGNAL(Sev.RED, "Yanlış yöne sinyal verildi",
            "Verilen sinyal yapılacak manevrayla aynı yönde olmalıdır.",
            "Signalled the wrong way",
            "Your signal must match the direction of the manoeuvre.",
            "KTK 2918 Md. 53"),
    LATE_SIGNAL(Sev.BLUE, "Sinyal geç verildi",
            "Sinyal, manevradan yeterince önce (yerleşim yerinde yaklaşık 30 m) verilmelidir.",
            "Signal given too late",
            "Signal well before the manoeuvre (about 30 m in built-up areas).",
            "KTY – dönüş kuralları"),
    LANE_NO_SIGNAL(Sev.YELLOW, "Şerit değiştirirken sinyal verilmedi",
            "Şerit değiştirmeden önce sinyal verilip aynalar kontrol edilmelidir.",
            "No signal when changing lanes",
            "Signal and check the mirrors before changing lanes.",
            "KTK 2918 Md. 56"),
    LANE_NO_MIRROR(Sev.BLUE, "Manevra öncesi ayna kontrolü yapılmadı",
            "Şerit değiştirme ve dönüşlerden önce dikiz aynaları kontrol edilmelidir.",
            "No mirror check before the manoeuvre",
            "Check the mirrors before changing lanes or turning.",
            "MEB sınav formu – trafikte seyir"),
    WRONG_LANE_TURN(Sev.YELLOW, "Dönüş için yanlış şerit",
            "Sağa dönüş en sağ şeritten, sola dönüş en sol şeritten yapılmalıdır.",
            "Wrong lane for the turn",
            "Turn right from the rightmost lane and left from the leftmost lane.",
            "KTK 2918 Md. 53"),
    SIGNAL_LEFT_ON(Sev.BLUE, "Sinyal açık unutuldu",
            "Manevra bitince sinyal kapatılmalıdır; açık sinyal diğer sürücüleri yanıltır.",
            "Indicator left on",
            "Cancel the indicator after the manoeuvre; a forgotten signal misleads other drivers.",
            "KTY – işaret verme"),
    ROUNDABOUT_EXIT_SIGNAL(Sev.BLUE, "Dönel kavşaktan çıkarken sağa sinyal verilmedi",
            "Dönel kavşaktan çıkmadan önce sağa sinyal verilmelidir.",
            "No right signal when leaving the roundabout",
            "Signal right before leaving a roundabout.",
            "KTY – dönel kavşak"),
    FOLLOW_DISTANCE(Sev.BLUE, "Takip mesafesi kısa",
            "Öndeki araçla en az hızınızın yarısı kadar metre (ör. 50 km/s'te 25 m) mesafe bırakın.",
            "Following too closely",
            "Keep at least half your speed in metres to the car ahead (e.g. 25 m at 50 km/h).",
            "KTK 2918 Md. 56"),

    // --- ışıklar / korna ---
    NO_HEADLIGHTS(Sev.YELLOW, "Gece farlar yakılmadı",
            "Gece ve görüşün azaldığı durumlarda kısa huzmeli farlar yakılmalıdır.",
            "No headlights at night",
            "Use dipped headlights at night and whenever visibility is reduced.",
            "KTK 2918 Md. 64"),
    HIGH_BEAM(Sev.BLUE, "Karşıdan araç gelirken uzun far",
            "Karşıdan araç gelirken uzun huzmeli far kısa hüzmeye çevrilmelidir.",
            "High beam with oncoming traffic",
            "Dip your high beams when a vehicle is coming towards you.",
            "KTK 2918 Md. 64"),
    HORN(Sev.BLUE, "Gereksiz korna kullanımı",
            "Korna yalnızca tehlikeyi önlemek için kullanılır; hastane bölgesinde korna çalmak yasaktır.",
            "Unnecessary use of the horn",
            "Use the horn only to prevent danger; it is forbidden near hospitals.",
            "KTY – sesli uyarı"),

    // --- park ---
    PARK_FORBIDDEN(Sev.YELLOW, "Park yasağı olan yere park edildi",
            "Yaya geçidi ve kavşaklara 5 m, otobüs durağına 15 m mesafe içinde park edilmez.",
            "Parked where parking is forbidden",
            "No parking within 5 m of a crossing or junction, or within 15 m of a bus stop.",
            "KTK 2918 Md. 60-61"),
    PARK_INCOMPLETE(Sev.BLUE, "Park işlemi tamamlanmadı",
            "Park ettikten sonra el freni çekilir, vites P'ye (veya 1/R'ye) alınır ve motor durdurulur.",
            "Parking not completed",
            "After parking, apply the handbrake, select P (or 1st/R) and switch off the engine.",
            "MEB sınav formu – park"),

    // --- talimat / kaza ---
    INSTRUCTION(Sev.BLUE, "Sınav görevlisinin talimatına uyulmadı",
            "Görevlinin istediği yöne gidilmedi. Talimatı dikkatle dinleyin.",
            "Examiner's instruction not followed",
            "You did not go the way the examiner asked. Listen carefully to the instructions.",
            "MEB sınav formu"),
    CRASH(Sev.RED, "Çarpışma",
            "Bir araca veya engele çarpıldı. Hızınızı ve mesafenizi koruyun.",
            "Collision",
            "You hit a vehicle or an obstacle. Keep a safe speed and distance.",
            "KTK 2918 Md. 52, 56"),
    HIT_PEDESTRIAN(Sev.RED, "Yayaya çarpıldı",
            "Yayaya çarpmak sınavı doğrudan sonlandırır. Yaya geçitlerine yavaş yaklaşın.",
            "Pedestrian hit",
            "Hitting a pedestrian ends the test at once. Approach crossings slowly.",
            "KTK 2918 Md. 74");

    public enum Sev {
        RED("Kırmızı", "Red", 30, 0xFFE53935),
        YELLOW("Sarı", "Yellow", 10, 0xFFFFB300),
        BLUE("Mavi", "Blue", 4, 0xFF1E88E5);
        private final String tr, en;
        public final int points;
        public final int color;
        Sev(String tr, String en, int p, int c) { this.tr = tr; this.en = en; points = p; color = c; }
        public String label() { return T.t(tr, en); }
        public String label(boolean english) { return english ? en : tr; }
    }

    public final Sev sev;
    /** Turkish texts (kept as public fields for the tests and the legal reference). */
    public final String title, explain, ref;
    public final String titleEn, explainEn;

    Rule(Sev sev, String title, String explain, String titleEn, String explainEn, String ref) {
        this.sev = sev;
        this.title = title;
        this.explain = explain;
        this.titleEn = titleEn;
        this.explainEn = explainEn;
        this.ref = ref;
    }

    public String title(boolean english) { return english ? titleEn : title; }
    public String explain(boolean english) { return english ? explainEn : explain; }
    /** In the menu / subtitle language. */
    public String uiTitle() { return title(T.en); }
    public String uiExplain() { return explain(T.en); }
}
