package com.maximasoft.direksiyon.engine;

/** Vehicle types. {@link #PLAYABLE_IDS} lists the cars the learner can choose. */
public final class CarSpec {
    public static final int HATCH = 0, SEDAN = 1, SUV = 2, VAN = 3, EV = 4,
            TAXI = 5, MINIBUS = 6, BUS = 7, TRUCK = 8, AMBULANCE = 9, TOW = 10,
            CITY = 11, WAGON = 12, CROSSOVER = 13, COUPE = 14, MOTO = 15,
            MOTO_SPORT = 16, MOTO_ADV = 17, MOTO_CLASSIC = 18, MOTO_SCOOTER = 19;

    public final int id;
    public final String name, desc;
    public final float len, width, height, accel, top;
    public final boolean manualDefault;
    public final float[] fixedColor;

    CarSpec(int id, String name, String desc, float len, float width, float height, float accel, float topKmh,
            boolean manual, float[] fixed) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.len = len;
        this.width = width;
        this.height = height;
        this.accel = accel;
        this.top = topKmh / 3.6f;
        this.manualDefault = manual;
        this.fixedColor = fixed;
    }

    public static final CarSpec[] ALL = {
            new CarSpec(HATCH, "Kompakt Hatchback", "Sürücü kurslarının en yaygın aracı. Küçük, çevik, park etmesi kolay.", 4.05f, 1.75f, 1.48f, 2.6f, 180, true, null),
            new CarSpec(SEDAN, "Sedan", "Türkiye'de en çok satılan gövde tipi. Uzun bagaj, dengeli sürüş.", 4.55f, 1.79f, 1.47f, 2.7f, 190, true, null),
            new CarSpec(SUV, "SUV", "Yüksek oturuş, geniş görüş. Ağır olduğu için fren mesafesi biraz uzundur.", 4.45f, 1.85f, 1.66f, 2.5f, 185, false, null),
            new CarSpec(VAN, "Hafif Ticari (B sınıfı)", "Aileler ve esnafın sevdiği kutu gövde. Uzun ve yüksek, dönüşlere dikkat.", 4.40f, 1.83f, 1.84f, 2.1f, 165, true, null),
            new CarSpec(EV, "Elektrikli Otomobil", "Sessiz ve güçlü hızlanma. Otomatik şanzıman, motor stop etmez.", 4.60f, 1.89f, 1.60f, 3.3f, 185, false, null),
            new CarSpec(TAXI, "Taksi", "", 4.55f, 1.79f, 1.47f, 2.5f, 180, false, new float[]{0.98f, 0.8f, 0.05f}),
            new CarSpec(MINIBUS, "Dolmuş", "", 6.0f, 2.0f, 2.4f, 1.8f, 120, false, new float[]{0.92f, 0.92f, 0.9f}),
            new CarSpec(BUS, "Otobüs", "", 12.0f, 2.55f, 3.1f, 1.2f, 90, false, new float[]{0.2f, 0.55f, 0.35f}),
            new CarSpec(TRUCK, "Kamyonet", "", 6.5f, 2.1f, 2.6f, 1.5f, 110, false, null),
            new CarSpec(AMBULANCE, "Ambulans", "", 5.6f, 2.0f, 2.5f, 2.6f, 150, false, new float[]{0.97f, 0.97f, 0.97f}),
            new CarSpec(TOW, "Çekici", "", 7.2f, 2.3f, 2.7f, 1.6f, 110, false, new float[]{0.98f, 0.72f, 0.06f}),
            new CarSpec(CITY, "Şehir Otomobili", "Küçük ve hafif. Dar sokaklarda ve parkta çok rahat, ilk sürüş için ideal.", 3.70f, 1.68f, 1.50f, 2.4f, 165, true, null),
            new CarSpec(WAGON, "Station Wagon", "Uzun tavanlı, geniş bagajlı aile otomobili. Geri manevrada boyuna dikkat.", 4.65f, 1.80f, 1.50f, 2.6f, 190, true, null),
            new CarSpec(CROSSOVER, "Crossover", "Hatchback ile SUV arası; biraz yüksek oturuş, şehirde pratik.", 4.25f, 1.80f, 1.58f, 2.6f, 185, false, null),
            new CarSpec(COUPE, "Spor Coupe", "Alçak ve güçlü iki kapılı otomobil. Gaza hassas, hız sınırlarına dikkat!", 4.50f, 1.84f, 1.36f, 3.6f, 240, true, null),
            new CarSpec(MOTO, "Naked 250", "Sürücü kurslarının 250 cc'lik çıplak motosikleti. Hafif, dik oturuşlu, 6 ileri vites. A2 sınavının klasik aracı.", 2.05f, 0.8f, 1.12f, 3.4f, 160, true, null),
            new CarSpec(MOTO_SPORT, "Sport 300", "Yarım kaportalı spor motosiklet. Öne eğik oturuş, yüksek devirli motor; gaza hassastır.", 2.0f, 0.72f, 1.12f, 3.8f, 175, true, null),
            new CarSpec(MOTO_ADV, "Adventure 400", "Yüksek ve uzun süspansiyonlu yol-arazi motosikleti. Geniş gidon, rüzgârlık ve çanta.", 2.15f, 0.9f, 1.35f, 3.3f, 165, true, null),
            new CarSpec(MOTO_CLASSIC, "Klasik 350", "Yuvarlak far, damla depo ve telli jantlarla retro motosiklet. Alçak sele, sakin karakter.", 2.1f, 0.8f, 1.08f, 2.9f, 140, true, null),
            new CarSpec(MOTO_SCOOTER, "Maxi Scooter 250 (otomatik)", "Otomatik (CVT) vitesli scooter. Debriyaj yok; arka fren sol elde. Ayaklar platformda.", 2.1f, 0.78f, 1.4f, 3.0f, 140, false, null),
    };

    static final String[][] EN = {
            {"Compact Hatchback", "The most common driving-school car. Small, nimble and easy to park."},
            {"Saloon", "Türkiye's best-selling body style. Long boot, balanced handling."},
            {"SUV", "High seating and a wide view. It is heavy, so braking distances are a little longer."},
            {"Light Van (class B)", "The box-shaped favourite of families and tradespeople. Long and tall, take care in turns."},
            {"Electric Car", "Silent with strong acceleration. Automatic, the engine never stalls."},
            {"Taxi", ""}, {"Minibus", ""}, {"Bus", ""}, {"Pickup", ""}, {"Ambulance", ""}, {"Tow truck", ""},
            {"City Car", "Small and light. Very easy in narrow streets and parking, ideal for a first drive."},
            {"Estate (Wagon)", "Long-roof family car with a big boot. Mind its length when reversing."},
            {"Crossover", "Between a hatchback and an SUV; slightly raised seating, practical in town."},
            {"Sports Coupé", "Low, powerful two-door car. Sensitive throttle, watch the speed limits!"},
            {"Naked 250", "The 250 cc naked bike of Turkish riding schools. Light, upright, 6 gears. The classic A2 test bike."},
            {"Sport 300", "Half-faired sports bike. Leaned-forward riding position and a revvy engine; a sensitive throttle."},
            {"Adventure 400", "Tall dual-sport bike with long-travel suspension, wide bars, a screen and luggage."},
            {"Classic 350", "Retro bike with a round headlight, teardrop tank and spoked wheels. Low seat, calm character."},
            {"Maxi Scooter 250 (automatic)", "Automatic (CVT) scooter. No clutch; the rear brake is on the left hand. Feet on the floorboard."}};
    static final String[] COLOR_EN = {"Red", "White", "Navy", "Black", "Silver", "Green", "Orange", "Purple"};

    public String name() { return T.en && id < EN.length ? EN[id][0] : name; }
    public String desc() { return T.en && id < EN.length ? EN[id][1] : desc; }

    /** Cars the learner can choose, in menu order (no commercial vehicles). */
    public static final int[] PLAYABLE_IDS = {HATCH, CITY, SEDAN, WAGON, CROSSOVER, SUV, EV, COUPE};

    /** Motorcycles the learner can choose for class A2, in menu order. */
    public static final int[] MOTO_IDS = {MOTO, MOTO_SCOOTER, MOTO_SPORT, MOTO_CLASSIC, MOTO_ADV};

    public static boolean isMoto(int id) { return id >= MOTO; }

    /** Scooters have a CVT gearbox only. */
    public static boolean autoOnly(int id) { return id == EV || id == MOTO_SCOOTER; }

    public static boolean playable(int id) {
        for (int p : PLAYABLE_IDS) if (p == id) return true;
        return false;
    }

    public static final float[][] PLAYER_COLORS = {
            {0.85f, 0.1f, 0.12f}, {0.95f, 0.95f, 0.96f}, {0.1f, 0.25f, 0.6f}, {0.12f, 0.12f, 0.13f},
            {0.6f, 0.62f, 0.66f}, {0.1f, 0.5f, 0.35f}, {0.95f, 0.55f, 0.1f}, {0.45f, 0.2f, 0.6f}};
    public static final String[] COLOR_NAMES = {"Kırmızı", "Beyaz", "Lacivert", "Siyah", "Gümüş", "Yeşil", "Turuncu", "Mor"};
}
