package com.maximasoft.direksiyon.engine;

/** A training scenario (or exam route) on the course. Directed segments are {i0, j0, i1, j1}. */
public final class Lesson {
    public static final int GOAL_ROUTE = 0, GOAL_PARK = 1, GOAL_CURB = 2, GOAL_FREE = 3;

    public final String id, icon;
    private final String titleTr, briefTr, tipTr;
    private String titleEn, briefEn, tipEn;
    public int[] start;            // directed segment
    public float startFrac = 0.2f;
    public boolean atCurb, ready = true, startInnerLane;
    public int[][] waypoints = new int[0][];
    public int goal = GOAL_ROUTE;
    public boolean forcePeds, forceCross, ambulance, train, night, signalStop, exam;
    /** A2 class: ridden on the 35 kW motorcycle (ids start with "a2_"). */
    public boolean moto;
    public int traffic = 24;
    /** Exam scenario description for the list (both languages). */
    String descTr = "", descEn = "";

    public Lesson(String id, String icon, String title, String brief, String tip) {
        this.id = id;
        this.icon = icon;
        this.titleTr = title;
        this.briefTr = brief;
        this.tipTr = tip;
        this.titleEn = title;
        this.briefEn = brief;
        this.tipEn = tip;
    }

    Lesson en(String title, String brief, String tip) { titleEn = title; briefEn = brief; tipEn = tip; return this; }

    public String title(boolean english) { return english ? titleEn : titleTr; }
    public String brief(boolean english) { return english ? briefEn : briefTr; }
    public String tip(boolean english) { return english ? tipEn : tipTr; }
    public String title() { return title(T.en); }
    public String brief() { return brief(T.en); }
    public String tip() { return tip(T.en); }
    public String desc() { return T.en ? descEn : descTr; }

    Lesson start(int i0, int j0, int i1, int j1, float frac) { start = new int[]{i0, j0, i1, j1}; startFrac = frac; return this; }
    Lesson route(int[]... wps) { waypoints = wps; return this; }
    static int[] d(int i0, int j0, int i1, int j1) { return new int[]{i0, j0, i1, j1}; }

    public static final Lesson[] LESSONS = {
            new Lesson("kalkis", "🔑", "Kalkış Hazırlığı ve Yola Çıkış",
                    "Sınavın ilk dakikası: koltuk ve ayna ayarı, emniyet kemeri, motoru çalıştırma (frene basarak), el frenini indirme, vitese alma, SOLA sinyal ve ayna/omuz kontrolüyle trafiğe çıkış. Ardından 30 km/s'lik sokakta ilerleyip SAĞA sinyal vererek sağa yanaşın ve park edin (el freni, P, motor kapalı).",
                    "Sıralama: Koltuk → Ayna → Kemer → Fren+Motor → El freni → D → Sol sinyal → Ayna → Kalkış.")
                    .en("Getting Ready and Moving Off",
                            "The first minute of the test: adjust the seat and mirrors, fasten the seat belt, start the engine (foot on the brake), release the handbrake, select a gear, signal LEFT and check mirrors/shoulder before joining traffic. Then drive along the 30 km/h street, signal RIGHT, pull over and park (handbrake, P, engine off).",
                            "Order: Seat → Mirrors → Belt → Brake+Engine → Handbrake → D → Left signal → Mirror → Move off.")
                    .start(0, 4, 1, 4, 0.12f).curb().notReady().goal(GOAL_CURB).route(d(0, 4, 1, 4)).traffic(14),
            new Lesson("hiz", "🏫", "Hız Sınırları ve Okul Bölgesi",
                    "Yerleşim yeri içinde otomobil için genel sınır 50 km/s'tir; levha varsa levhadaki değer geçerlidir. Okul bölgesinde levhadaki 30 km/s sınırına uyun, çocuklara karşı hazırlıklı olun ve yaya geçidinde yol verin.",
                    "Hız göstergesinin yanındaki levha o yolun sınırını gösterir. Okul geçidine yaklaşırken gazı bırakın.")
                    .en("Speed Limits and School Zone",
                            "In Turkish towns the general limit for cars is 50 km/h; if there is a sign, the sign applies. In the school zone keep to the 30 km/h sign, expect children and give way at the crossing.",
                            "The sign next to the speedometer shows the limit of the road. Lift off the gas near the school crossing.")
                    .start(0, 2, 0, 3, 0.15f).route(d(0, 3, 1, 3), d(1, 3, 2, 3)).peds(),
            new Lesson("isik", "🚦", "Trafik Işıkları",
                    "Kırmızı: dur. Kırmızı+sarı birlikte: hazırlan (henüz geçme!). Yeşil: geç. Sarı: dur; ancak güvenle duramayacak kadar yakınsan geç. Kırmızıda aracın ön tamponu durma çizgisini geçmemelidir.",
                    "Işığa yaklaşırken hızınızı düşürün; sarıya yakalanırsanız durabilecek mesafede misiniz, karar verin.")
                    .en("Traffic Lights",
                            "Red: stop. Red and amber together: get ready (do not go yet!). Green: go. Amber: stop, unless you are too close to stop safely. On red the front bumper must not cross the stop line.",
                            "Slow down as you approach the lights; if it turns amber, decide whether you can still stop.")
                    .start(2, 0, 2, 1, 0.62f).route(d(2, 1, 3, 1)).sigStop(),
            new Lesson("yaya", "🚶", "Yaya Geçitleri",
                    "Yaya geçidine yaklaşırken yavaşlayın. Geçitte karşıya geçmekte olan yaya varsa durun ve geçmesini bekleyin. Işıklı kavşakta dönerken, döndüğünüz yoldaki yaya geçidinde yeşil yanan yayalara yol verin.",
                    "Yaya geçidinin üzerinde durmayın; durma çizgisinin gerisinde bekleyin.")
                    .en("Pedestrian Crossings",
                            "Slow down approaching a pedestrian crossing. If someone is crossing, stop and let them finish. When turning at traffic lights, give way to pedestrians who have green on the road you turn into.",
                            "Do not stop on the crossing; wait behind the stop line.")
                    .start(2, 4, 2, 3, 0.08f).route(d(2, 3, 1, 3)).peds(),
            new Lesson("dur", "🛑", "DUR Levhası",
                    "DUR levhası olan yerde, yol boş olsa bile araç durma çizgisinde TAM durdurulur. Sonra ana yoldaki araçlar kontrol edilir ve yol verilir.",
                    "Tekerlekler tamamen durmalı (0 km/s). Yavaşlayıp geçmek 'kayarak durma' sayılır ve sınavı bitirir.")
                    .en("The STOP Sign",
                            "At a STOP (DUR) sign the car must come to a COMPLETE stop at the line, even if the road is empty. Then check the main road and give way.",
                            "The wheels must stop completely (0 km/h). A rolling stop ends the test.")
                    .start(1, 4, 1, 3, 0.15f).route(d(1, 3, 1, 2)).cross(),
            new Lesson("yolver", "🔻", "YOL VER Levhası ve Ana Yol",
                    "Ters üçgen YOL VER levhası, ana yoldaki araçlara geçiş hakkı vermeniz gerektiğini gösterir. Yol boşsa durmadan geçebilirsiniz; araç geliyorsa durup beklersiniz. Sarı baklava levha ise ana yolda olduğunuzu gösterir.",
                    "Ana yoldan gelen aracın hızını ve mesafesini tahmin edin; emin değilseniz bekleyin.")
                    .en("GIVE WAY Sign and Main Road",
                            "The inverted triangle GIVE WAY (YOL VER) sign means traffic on the main road has priority. If the road is clear you may go without stopping; if a car is coming, stop and wait. The yellow diamond sign shows you are on the main road.",
                            "Judge the speed and distance of cars on the main road; if in doubt, wait.")
                    .start(3, 0, 3, 1, 0.62f).route(d(3, 1, 2, 1)).cross(),
            new Lesson("sag", "➡️", "Kontrolsüz Kavşak: Sağdan Gelen",
                    "Işık, levha veya görevli bulunmayan kavşakta geçiş hakkı SAĞDAN gelen araca aittir. Sağınızdan araç geliyorsa durun ve yol verin.",
                    "Kavşağa yaklaşırken önce sağa bakın, sonra sola.")
                    .en("Uncontrolled Junction: Priority to the Right",
                            "At a junction with no lights, signs or police officer, the vehicle coming from the RIGHT has priority. If a car comes from your right, stop and give way.",
                            "As you approach, look right first, then left.")
                    .start(3, 4, 3, 3, 0.15f).route(d(3, 3, 3, 2)).cross(),
            new Lesson("donel", "🔄", "Dönel Kavşak",
                    "Dönel kavşağa girerken kavşağın içindeki araçlara yol verilir. Kavşak içinde saat yönünün tersine dönülür. Çıkacağınız yoldan önce SAĞA sinyal verin.",
                    "Girişte solunuzdan (kavşak içinden) gelen aracı kontrol edin.")
                    .en("Roundabout",
                            "When entering a roundabout, give way to vehicles already on it. Traffic circulates anticlockwise. Signal RIGHT before the exit you take.",
                            "At the entry, check for cars coming from your left (on the roundabout).")
                    .start(1, 2, 2, 2, 0.3f).route(d(2, 2, 2, 3)).cross(),
            new Lesson("serit", "↔️", "Şerit Değiştirme ve Sinyal",
                    "Şerit değiştirmeden önce aynaları kontrol edin, sinyal verin, sonra geçin. Sola dönüş en sol şeritten, sağa dönüş en sağ şeritten yapılır. Kavşağa yakın devamlı çizgide şerit değiştirilmez.",
                    "Önce AYNA, sonra SİNYAL, sonra MANEVRA. Şeridi, devamlı çizgi başlamadan değiştirin.")
                    .en("Changing Lanes and Signalling",
                            "Before changing lanes check the mirrors, signal, then move over. Turn left from the leftmost lane and right from the rightmost lane. Do not change lanes over the solid line near a junction.",
                            "MIRROR, then SIGNAL, then MANOEUVRE. Change lanes before the solid line begins.")
                    .start(4, 2, 3, 2, 0.15f).outer().route(d(3, 2, 3, 1)),
            new Lesson("solisik", "↩️", "Işıklı Kavşakta Sola Dönüş",
                    "Yeşil ışıkta sola dönerken karşı yönden düz gelen ve sağa dönen araçlara yol verilir. Kavşağın ortasına yaklaşıp bekleyin, boşluk olunca dönün.",
                    "Sol şeritte, sola sinyal vererek bekleyin.")
                    .en("Turning Left at Traffic Lights",
                            "When turning left on green, give way to oncoming traffic going straight or turning right. Move towards the middle of the junction, wait, and turn when there is a gap.",
                            "Wait in the left lane with the left signal on.")
                    .start(2, 0, 2, 1, 0.65f).inner().route(d(2, 1, 1, 1)).cross(),
            new Lesson("ambulans", "🚑", "Ambulansa Yol Verme",
                    "Işıklı ve sesli uyarı işaretlerini kullanan ambulans, itfaiye ve polis araçlarının geçiş üstünlüğü vardır. Sağ şeride geçin, yavaşlayın, gerekirse durun.",
                    "Siren sesini duyunca aynaya bakın; sinyal verip sağa geçin.")
                    .en("Making Way for an Ambulance",
                            "Ambulances, fire engines and police cars using lights and sirens have priority. Move to the right lane, slow down and stop if necessary.",
                            "When you hear the siren, check the mirror, signal and move right.")
                    .start(0, 2, 1, 2, 0.1f).inner().route(d(1, 2, 2, 2)).amb().goalRoute(),
            new Lesson("tren", "🚂", "Hemzemin Geçit",
                    "Hemzemin geçide yaklaşırken yavaşlayın. Bariyer kapanıyorsa, kapalıysa veya kırmızı ışıklar yanıp sönüyorsa durma çizgisinde durun ve tren tamamen geçip bariyer açılana kadar bekleyin.",
                    "Geçidin üzerinde asla durmayın; karşıda yer yoksa geçide girmeyin.")
                    .en("Level Crossing",
                            "Slow down approaching a level crossing. If the barriers are closing or closed, or the red lights are flashing, stop at the line and wait until the train has passed and the barriers are up.",
                            "Never stop on the tracks; do not enter if there is no room on the other side.")
                    .start(1, 1, 1, 0, 0.12f).route(d(1, 0, 2, 0)).trn(),
            new Lesson("gece", "🌙", "Gece Sürüşü ve Farlar",
                    "Gece kısa huzmeli farlar yakılır. Uzun huzmeli far, karşıdan araç gelirken ve bir aracı yakından takip ederken kısa hüzmeye çevrilmelidir.",
                    "Far tuşuyla kısayı açın; boş yolda uzun far kullanabilirsiniz ama karşıdan araç gelince kapatın.")
                    .en("Night Driving and Headlights",
                            "At night use dipped headlights. Switch high beams back to dipped when a car comes towards you or when you follow another car closely.",
                            "Turn on dipped lights with the light button; use high beam on an empty road but dip it for oncoming traffic.")
                    .start(3, 2, 4, 2, 0.15f).route(d(4, 2, 4, 3)).nightMode(),
            new Lesson("park", "🅿️", "Park Etme",
                    "Park alanına sağa sinyal vererek yanaşın. Yaya geçidi ve kavşaklara 5 m, otobüs durağına 15 m mesafede park edilmez. Durduktan sonra el freni çekilir, vites P'ye alınır, motor kapatılır.",
                    "Mavi P levhası ve yerdeki çizgiler park alanını gösterir. Durak tabelasının önüne park etmeyin.")
                    .en("Parking",
                            "Signal right and pull into the parking area. No parking within 5 m of crossings and junctions or 15 m of a bus stop. After stopping, apply the handbrake, select P and switch off the engine.",
                            "The blue P sign and the road markings show the parking area. Do not park in front of the bus stop sign.")
                    .start(3, 3, 3, 4, 0.2f).route(d(3, 4, 4, 4)).goal(GOAL_PARK),
    };

    /** The seven exam scenarios. */
    public static final int[][][] EXAM_ROUTES = {
            {d(0, 4, 1, 4), d(1, 4, 1, 3), d(1, 3, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 3), d(2, 3, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
            {d(4, 0, 4, 1), d(4, 1, 3, 1), d(3, 1, 2, 1), d(2, 1, 1, 1), d(1, 1, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 3), d(2, 3, 2, 4), d(2, 4, 3, 4), d(3, 4, 4, 4)},
            {d(0, 3, 0, 2), d(0, 2, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 1), d(2, 1, 2, 0), d(2, 0, 3, 0), d(3, 0, 4, 0), d(4, 0, 4, 1), d(4, 1, 4, 2), d(4, 2, 3, 2), d(3, 2, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
            // D – night exam
            {d(0, 0, 1, 0), d(1, 0, 1, 1), d(1, 1, 2, 1), d(2, 1, 3, 1), d(3, 1, 3, 2), d(3, 2, 3, 3), d(3, 3, 2, 3), d(2, 3, 2, 4), d(2, 4, 3, 4), d(3, 4, 4, 4)},
            // E – school and hospital zones
            {d(0, 4, 0, 3), d(0, 3, 1, 3), d(1, 3, 2, 3), d(2, 3, 3, 3), d(3, 3, 4, 3), d(4, 3, 4, 2), d(4, 2, 3, 2), d(3, 2, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
            // F – rush hour
            {d(4, 4, 4, 3), d(4, 3, 4, 2), d(4, 2, 3, 2), d(3, 2, 2, 2), d(2, 2, 1, 2), d(1, 2, 1, 3), d(1, 3, 1, 4), d(1, 4, 2, 4), d(2, 4, 3, 4), d(3, 4, 4, 4)},
            // G – railway, ambulance and main roads
            {d(4, 2, 4, 1), d(4, 1, 4, 0), d(4, 0, 3, 0), d(3, 0, 3, 1), d(3, 1, 2, 1), d(2, 1, 2, 2), d(2, 2, 2, 3), d(2, 3, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
    };
    static final float[] EXAM_START = {0.25f, 0.7f, 0.25f, 0.3f, 0.3f, 0.3f, 0.3f};
    static final String[][] EXAM_NAMES = {
            {"Klasik Parkur", "Classic Route"},
            {"Ana Yol – Tali Yol", "Main and Side Roads"},
            {"Bulvar ve Hemzemin Geçit", "Boulevard and Railway"},
            {"Gece Sınavı", "Night Exam"},
            {"Okul ve Hastane Bölgesi", "School and Hospital Zones"},
            {"Yoğun Trafik (Mesai Saati)", "Rush Hour Traffic"},
            {"Tren, Ambulans ve Yayalar", "Train, Ambulance and Pedestrians"}};
    static final String[][] EXAM_DESC = {
            {"Dar sokaktan kalkış, kontrolsüz kavşak, DUR levhası, ışıklı kavşak, dönel kavşak, hastane bölgesi ve park.",
                    "Pull out of a narrow street, uncontrolled junction, STOP sign, traffic lights, roundabout, hospital zone and parking."},
            {"Ana yol – tali yol, YOL VER, ışıklı kavşaklar, dönel kavşak, yaya geçidi, DUR ve park.",
                    "Main and side roads, GIVE WAY, traffic lights, roundabout, pedestrian crossing, STOP and parking."},
            {"Bulvar, dönel kavşak, iki hemzemin geçit, YOL VER kavşakları, ambulans ve park.",
                    "Boulevard, roundabout, two level crossings, GIVE WAY junctions, an ambulance and parking."},
            {"Karanlıkta sınav: farlar, uzun/kısa far kullanımı, hemzemin geçit, ışıklı ve kontrolsüz kavşaklar, park.",
                    "Exam in the dark: headlights, high/dipped beam, level crossing, traffic lights and uncontrolled junctions, parking."},
            {"30 km/s okul bölgesi, çocuk yayalar, hastane önünde korna yasağı, YOL VER ve park.",
                    "30 km/h school zone, child pedestrians, no-horn hospital zone, GIVE WAY and parking."},
            {"Kalabalık trafik: takip mesafesi, sıkışık dönel kavşak, sağdan gelen araçlar, DUR levhası ve park.",
                    "Heavy traffic: following distance, a busy roundabout, traffic from the right, STOP sign and parking."},
            {"İki hemzemin geçit, arkadan gelen ambulans, ışıklı kavşaklar, yaya geçitleri ve park.",
                    "Two level crossings, an ambulance from behind, traffic lights, pedestrian crossings and parking."}};

    public static int examCount() { return EXAM_ROUTES.length; }

    public static Lesson exam(int which) {
        int n = which % EXAM_ROUTES.length;
        int[][] r = EXAM_ROUTES[n];
        char letter = (char) ('A' + n);
        Lesson l = new Lesson("sinav" + which, n == 3 ? "🌙" : "📝",
                "Sınav " + letter + " – " + EXAM_NAMES[n][0],
                "Gerçek sınavdaki gibi: araca hazırlıkla başlayın, sınav görevlisinin talimatlarını takip edin ve parkuru park ederek bitirin. Kırmızı hata sınavı bitirir, iki sarı hata başarısızlıktır. 70 puan ve üzeri geçer.",
                "Talimatları dinleyin; dönüş için ◄ ► tuşlarıyla yön seçmeyi, sinyal kolunu kullanmayı unutmayın.")
                .en("Exam " + letter + " – " + EXAM_NAMES[n][1],
                        "Just like the real test: start with the cockpit checks, follow the examiner's instructions and finish the route by parking. A red fault ends the exam, two yellow faults fail it. 70 points or more passes.",
                        "Listen to the instructions; choose the turn with ◄ ► and use the indicator stalk.");
        l.descTr = EXAM_DESC[n][0];
        l.descEn = EXAM_DESC[n][1];
        l.start = r[0];
        l.startFrac = EXAM_START[n];
        l.atCurb = true;
        l.ready = false;
        l.waypoints = new int[r.length - 1][];
        System.arraycopy(r, 1, l.waypoints, 0, r.length - 1);
        l.goal = GOAL_PARK;
        l.exam = true;
        l.forcePeds = true;
        l.forceCross = true;
        l.ambulance = n == 0 || n == 2 || n == 6;
        l.train = true;
        l.traffic = 26;
        if (n == 3) { l.night = true; l.traffic = 18; }
        if (n == 5) l.traffic = 42;
        if (n == 4) l.ambulance = false;
        return l;
    }

    public static Lesson free() {
        Lesson l = new Lesson("serbest", "🚗", "Serbest Sürüş",
                "Şehirde dilediğiniz gibi dolaşın. Tüm kurallar denetlenir ve hatalar anında söylenir.",
                "Kavşağa yaklaşınca ◄ ► ile dönüş yönünü seçin.")
                .en("Free Drive",
                        "Drive around the town as you like. Every rule is checked and faults are announced immediately.",
                        "Near a junction, choose the turn with ◄ ►.");
        l.start = d(1, 4, 1, 3);
        l.startFrac = 0.2f;
        l.goal = GOAL_FREE;
        l.forcePeds = false;
        l.traffic = 30;
        return l;
    }

    /** The same scenario ridden on the A2 motorcycle (motorcycle wording for the start and parking steps). */
    public static Lesson a2(Lesson b) {
        String tTr = b.titleTr, tEn = b.titleEn, bTr = b.briefTr, bEn = b.briefEn, pTr = b.tipTr, pEn = b.tipEn;
        String base = b.id;
        if (base.equals("kalkis")) {
            tTr = "Kalkış Hazırlığı ve Yola Çıkış (Motosiklet)";
            tEn = "Getting Ready and Moving Off (Motorcycle)";
            bTr = "Sınavın ilk dakikası: koruyucu donanımı giyin (eldiven, mont, dizlik, dirseklik, bilekleri kapatan bot), kaskı takıp çene kayışını bağlayın ve aynaları ayarlayın. "
                    + "Boş viteste motoru çalıştırın, yan sehpayı kaldırın, debriyajı çekip 1. vitese alın; SOLA sinyal verip ayna ve omuz kontrolüyle trafiğe çıkın. "
                    + "30 km/s'lik sokakta ilerleyip SAĞA sinyalle yanaşın: boşa alın, motoru durdurun, yan sehpayı açın.";
            bEn = "The first minute of the test: put on the protective gear (gloves, jacket, knee and elbow pads, boots covering the ankles), put on the helmet, fasten the chin strap and adjust the mirrors. "
                    + "Start the engine in neutral, fold the side stand, pull the clutch and select 1st; signal LEFT, check the mirror and over your shoulder, then join traffic. "
                    + "Ride along the 30 km/h street, signal RIGHT and pull over: neutral, engine off, side stand down.";
            pTr = "Sıra: Donanım → Kask → Ayna → Boş + Motor → Sehpa yukarı → Debriyaj + 1. vites → Sol sinyal → Omuz kontrolü → Kalkış.";
            pEn = "Order: Gear → Helmet → Mirrors → Neutral + Engine → Stand up → Clutch + 1st → Left signal → Shoulder check → Move off.";
        } else if (base.equals("serbest")) {
            tTr = "A2 Serbest Sürüş";
            tEn = "A2 Free Ride";
            bTr = "Şehirde motosikletle dilediğiniz gibi dolaşın. Kask kamerası kayıtta; tüm kurallar denetlenir, hatalar anında söylenir. Kaskı takın, boşta motoru çalıştırın, yan sehpayı kaldırıp debriyajla 1. vitese alın.";
            bEn = "Ride around town as you like. The helmet camera is recording; every rule is checked and faults are announced at once. Put on the helmet, start in neutral, fold the side stand and select 1st with the clutch.";
        } else if (base.equals("park")) {
            bTr = "Park alanına sağa sinyal vererek yanaşın. Yaya geçidi ve kavşaklara 5 m, otobüs durağına 15 m mesafede park edilmez. Durunca boş vitese alın, motoru kapatın ve yan sehpayı açın.";
            bEn = "Signal right and pull into the parking area. No parking within 5 m of crossings and junctions or 15 m of a bus stop. After stopping, select neutral, switch off the engine and lower the side stand.";
        } else if (b.exam) {
            tTr = "A2 " + b.titleTr;
            tEn = "A2 " + b.titleEn;
            bTr = "A2 akan trafik bölümü: pisti geçen aday, sınav görevlisinin talimatlarıyla trafiğe çıkar. Donanım ve kaskla başlayın, şerit içinde güvenli konumda sürün, kavşaklarda geçiş hakkına uyun ve parkuru yanaşıp park ederek bitirin. Kırmızı hata sınavı bitirir, iki sarı hata başarısızlıktır.";
            bEn = "A2 road section: after passing the course the candidate rides in traffic following the examiner's instructions. Start with your gear and helmet, keep a safe position in the lane, respect right of way and finish by pulling over and parking. A red fault ends the exam, two yellow faults fail it.";
        }
        Lesson l = new Lesson("a2_" + base, b.exam || base.equals("serbest") ? "🏍️" : b.icon, tTr, bTr, pTr).en(tEn, bEn, pEn);
        l.descTr = b.descTr;
        l.descEn = b.descEn;
        l.start = b.start;
        l.startFrac = b.startFrac;
        l.atCurb = b.atCurb;
        l.ready = b.ready;
        l.startInnerLane = b.startInnerLane;
        l.waypoints = b.waypoints;
        l.goal = b.goal;
        l.forcePeds = b.forcePeds;
        l.forceCross = b.forceCross;
        l.ambulance = b.ambulance;
        l.train = b.train;
        l.night = b.night;
        l.signalStop = b.signalStop;
        l.exam = b.exam;
        l.traffic = b.traffic;
        l.moto = true;
        return l;
    }

    public static Lesson byId(String id) {
        if (id == null) return free();
        if (id.startsWith("a2_")) return a2(byId(id.substring(3)));
        if (id.startsWith("sinav")) return exam(Integer.parseInt(id.substring(5)));
        for (Lesson l : LESSONS) if (l.id.equals(id)) return l;
        return free();
    }

    // builder helpers
    Lesson curb() { atCurb = true; return this; }
    Lesson notReady() { ready = false; return this; }
    Lesson goal(int g) { goal = g; return this; }
    Lesson goalRoute() { goal = GOAL_ROUTE; return this; }
    Lesson peds() { forcePeds = true; return this; }
    Lesson cross() { forceCross = true; return this; }
    Lesson amb() { ambulance = true; return this; }
    Lesson trn() { train = true; return this; }
    Lesson nightMode() { night = true; return this; }
    Lesson sigStop() { signalStop = true; return this; }
    Lesson inner() { startInnerLane = true; return this; }
    Lesson outer() { startInnerLane = false; return this; }
    Lesson traffic(int n) { traffic = n; return this; }
}
