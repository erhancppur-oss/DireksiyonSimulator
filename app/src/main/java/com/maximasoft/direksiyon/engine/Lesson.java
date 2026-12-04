package com.maximasoft.direksiyon.engine;

/** A training scenario (or exam route) on the course. Directed segments are {i0, j0, i1, j1}. */
public final class Lesson {
    public static final int GOAL_ROUTE = 0, GOAL_PARK = 1, GOAL_CURB = 2, GOAL_FREE = 3;

    public final String id, title, icon, brief, tip;
    public int[] start;            // directed segment
    public float startFrac = 0.2f;
    public boolean atCurb, ready = true, startInnerLane;
    public int[][] waypoints = new int[0][];
    public int goal = GOAL_ROUTE;
    public boolean forcePeds, forceCross, ambulance, train, night, signalStop, exam;
    public int traffic = 24;

    public Lesson(String id, String icon, String title, String brief, String tip) {
        this.id = id;
        this.icon = icon;
        this.title = title;
        this.brief = brief;
        this.tip = tip;
    }

    Lesson start(int i0, int j0, int i1, int j1, float frac) { start = new int[]{i0, j0, i1, j1}; startFrac = frac; return this; }
    Lesson route(int[]... wps) { waypoints = wps; return this; }
    static int[] d(int i0, int j0, int i1, int j1) { return new int[]{i0, j0, i1, j1}; }

    public static final Lesson[] LESSONS = {
            new Lesson("kalkis", "🔑", "Kalkış Hazırlığı ve Yola Çıkış",
                    "Sınavın ilk dakikası: koltuk ve ayna ayarı, emniyet kemeri, motoru çalıştırma (frene basarak), el frenini indirme, vitese alma, SOLA sinyal ve ayna/omuz kontrolüyle trafiğe çıkış. Ardından 30 km/s'lik sokakta ilerleyip SAĞA sinyal vererek sağa yanaşın ve park edin (el freni, P, motor kapalı).",
                    "Sıralama: Koltuk → Ayna → Kemer → Fren+Motor → El freni → D → Sol sinyal → Ayna → Kalkış.")
                    .start(0, 4, 1, 4, 0.12f).curb().notReady().goal(GOAL_CURB).route(d(0, 4, 1, 4)).traffic(14),
            new Lesson("hiz", "🏫", "Hız Sınırları ve Okul Bölgesi",
                    "Yerleşim yeri içinde otomobil için genel sınır 50 km/s'tir; levha varsa levhadaki değer geçerlidir. Okul bölgesinde levhadaki 30 km/s sınırına uyun, çocuklara karşı hazırlıklı olun ve yaya geçidinde yol verin.",
                    "Hız göstergesinin yanındaki levha o yolun sınırını gösterir. Okul geçidine yaklaşırken gazı bırakın.")
                    .start(0, 2, 0, 3, 0.15f).route(d(0, 3, 1, 3), d(1, 3, 2, 3)).peds(),
            new Lesson("isik", "🚦", "Trafik Işıkları",
                    "Kırmızı: dur. Kırmızı+sarı birlikte: hazırlan (henüz geçme!). Yeşil: geç. Sarı: dur; ancak güvenle duramayacak kadar yakınsan geç. Kırmızıda aracın ön tamponu durma çizgisini geçmemelidir.",
                    "Işığa yaklaşırken hızınızı düşürün; sarıya yakalanırsanız durabilecek mesafede misiniz, karar verin.")
                    .start(2, 0, 2, 1, 0.62f).route(d(2, 1, 3, 1)).sigStop(),
            new Lesson("yaya", "🚶", "Yaya Geçitleri",
                    "Yaya geçidine yaklaşırken yavaşlayın. Geçitte karşıya geçmekte olan yaya varsa durun ve geçmesini bekleyin. Işıklı kavşakta dönerken, döndüğünüz yoldaki yaya geçidinde yeşil yanan yayalara yol verin.",
                    "Yaya geçidinin üzerinde durmayın; durma çizgisinin gerisinde bekleyin.")
                    .start(2, 4, 2, 3, 0.08f).route(d(2, 3, 1, 3)).peds(),
            new Lesson("dur", "🛑", "DUR Levhası",
                    "DUR levhası olan yerde, yol boş olsa bile araç durma çizgisinde TAM durdurulur. Sonra ana yoldaki araçlar kontrol edilir ve yol verilir.",
                    "Tekerlekler tamamen durmalı (0 km/s). Yavaşlayıp geçmek 'kayarak durma' sayılır ve sınavı bitirir.")
                    .start(1, 4, 1, 3, 0.15f).route(d(1, 3, 1, 2)).cross(),
            new Lesson("yolver", "🔻", "YOL VER Levhası ve Ana Yol",
                    "Ters üçgen YOL VER levhası, ana yoldaki araçlara geçiş hakkı vermeniz gerektiğini gösterir. Yol boşsa durmadan geçebilirsiniz; araç geliyorsa durup beklersiniz. Sarı baklava levha ise ana yolda olduğunuzu gösterir.",
                    "Ana yoldan gelen aracın hızını ve mesafesini tahmin edin; emin değilseniz bekleyin.")
                    .start(3, 0, 3, 1, 0.62f).route(d(3, 1, 2, 1)).cross(),
            new Lesson("sag", "➡️", "Kontrolsüz Kavşak: Sağdan Gelen",
                    "Işık, levha veya görevli bulunmayan kavşakta geçiş hakkı SAĞDAN gelen araca aittir. Sağınızdan araç geliyorsa durun ve yol verin.",
                    "Kavşağa yaklaşırken önce sağa bakın, sonra sola.")
                    .start(3, 4, 3, 3, 0.15f).route(d(3, 3, 3, 2)).cross(),
            new Lesson("donel", "🔄", "Dönel Kavşak",
                    "Dönel kavşağa girerken kavşağın içindeki araçlara yol verilir. Kavşak içinde saat yönünün tersine dönülür. Çıkacağınız yoldan önce SAĞA sinyal verin.",
                    "Girişte solunuzdan (kavşak içinden) gelen aracı kontrol edin.")
                    .start(1, 2, 2, 2, 0.3f).route(d(2, 2, 2, 3)).cross(),
            new Lesson("serit", "↔️", "Şerit Değiştirme ve Sinyal",
                    "Şerit değiştirmeden önce aynaları kontrol edin, sinyal verin, sonra geçin. Sola dönüş en sol şeritten, sağa dönüş en sağ şeritten yapılır. Kavşağa yakın devamlı çizgide şerit değiştirilmez.",
                    "Önce AYNA, sonra SİNYAL, sonra MANEVRA. Şeridi, devamlı çizgi başlamadan değiştirin.")
                    .start(4, 2, 3, 2, 0.15f).outer().route(d(3, 2, 3, 1)),
            new Lesson("solisik", "↩️", "Işıklı Kavşakta Sola Dönüş",
                    "Yeşil ışıkta sola dönerken karşı yönden düz gelen ve sağa dönen araçlara yol verilir. Kavşağın ortasına yaklaşıp bekleyin, boşluk olunca dönün.",
                    "Sol şeritte, sola sinyal vererek bekleyin.")
                    .start(2, 0, 2, 1, 0.65f).inner().route(d(2, 1, 1, 1)).cross(),
            new Lesson("ambulans", "🚑", "Ambulansa Yol Verme",
                    "Işıklı ve sesli uyarı işaretlerini kullanan ambulans, itfaiye ve polis araçlarının geçiş üstünlüğü vardır. Sağ şeride geçin, yavaşlayın, gerekirse durun.",
                    "Siren sesini duyunca aynaya bakın; sinyal verip sağa geçin.")
                    .start(0, 2, 1, 2, 0.1f).inner().route(d(1, 2, 2, 2)).amb().goalRoute(),
            new Lesson("tren", "🚂", "Hemzemin Geçit",
                    "Hemzemin geçide yaklaşırken yavaşlayın. Bariyer kapanıyorsa, kapalıysa veya kırmızı ışıklar yanıp sönüyorsa durma çizgisinde durun ve tren tamamen geçip bariyer açılana kadar bekleyin.",
                    "Geçidin üzerinde asla durmayın; karşıda yer yoksa geçide girmeyin.")
                    .start(1, 1, 1, 0, 0.12f).route(d(1, 0, 2, 0)).trn(),
            new Lesson("gece", "🌙", "Gece Sürüşü ve Farlar",
                    "Gece kısa huzmeli farlar yakılır. Uzun huzmeli far, karşıdan araç gelirken ve bir aracı yakından takip ederken kısa hüzmeye çevrilmelidir.",
                    "Far tuşuyla kısayı açın; boş yolda uzun far kullanabilirsiniz ama karşıdan araç gelince kapatın.")
                    .start(3, 2, 4, 2, 0.15f).route(d(4, 2, 4, 3)).nightMode(),
            new Lesson("park", "🅿️", "Park Etme",
                    "Park alanına sağa sinyal vererek yanaşın. Yaya geçidi ve kavşaklara 5 m, otobüs durağına 15 m mesafede park edilmez. Durduktan sonra el freni çekilir, vites P'ye alınır, motor kapatılır.",
                    "Mavi P levhası ve yerdeki çizgiler park alanını gösterir. Durak tabelasının önüne park etmeyin.")
                    .start(3, 3, 3, 4, 0.2f).route(d(3, 4, 4, 4)).goal(GOAL_PARK),
    };

    public static final int[][][] EXAM_ROUTES = {
            {d(0, 4, 1, 4), d(1, 4, 1, 3), d(1, 3, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 3), d(2, 3, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
            {d(4, 0, 4, 1), d(4, 1, 3, 1), d(3, 1, 2, 1), d(2, 1, 1, 1), d(1, 1, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 3), d(2, 3, 2, 4), d(2, 4, 3, 4), d(3, 4, 4, 4)},
            {d(0, 3, 0, 2), d(0, 2, 1, 2), d(1, 2, 2, 2), d(2, 2, 2, 1), d(2, 1, 2, 0), d(2, 0, 3, 0), d(3, 0, 4, 0), d(4, 0, 4, 1), d(4, 1, 4, 2), d(4, 2, 3, 2), d(3, 2, 3, 3), d(3, 3, 3, 4), d(3, 4, 4, 4)},
    };
    static final float[] EXAM_START = {0.25f, 0.7f, 0.25f};

    public static Lesson exam(int which) {
        int[][] r = EXAM_ROUTES[which % EXAM_ROUTES.length];
        Lesson l = new Lesson("sinav" + which, "📝", "Direksiyon Sınavı – Parkur " + (char) ('A' + which % EXAM_ROUTES.length),
                "Gerçek sınavdaki gibi: araca hazırlıkla başlayın, sınav görevlisinin talimatlarını takip edin ve parkuru park ederek bitirin. Kırmızı hata sınavı bitirir, iki sarı hata başarısızlıktır. 70 puan ve üzeri geçer.",
                "Talimatları dinleyin; dönüş için ◄ ► tuşlarıyla yön seçmeyi unutmayın.");
        l.start = r[0];
        l.startFrac = EXAM_START[which % EXAM_START.length];
        l.atCurb = true;
        l.ready = false;
        l.waypoints = new int[r.length - 1][];
        System.arraycopy(r, 1, l.waypoints, 0, r.length - 1);
        l.goal = GOAL_PARK;
        l.exam = true;
        l.forcePeds = true;
        l.forceCross = true;
        l.ambulance = which != 1;
        l.train = true;
        l.traffic = 26;
        return l;
    }

    public static Lesson free() {
        Lesson l = new Lesson("serbest", "🚗", "Serbest Sürüş",
                "Şehirde dilediğiniz gibi dolaşın. Tüm kurallar denetlenir ve hatalar anında söylenir.",
                "Kavşağa yaklaşınca ◄ ► ile dönüş yönünü seçin.");
        l.start = d(1, 4, 1, 3);
        l.startFrac = 0.2f;
        l.goal = GOAL_FREE;
        l.forcePeds = false;
        l.traffic = 30;
        return l;
    }

    public static Lesson byId(String id) {
        if (id == null) return free();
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
