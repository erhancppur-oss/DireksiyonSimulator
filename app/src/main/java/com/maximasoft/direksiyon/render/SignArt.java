package com.maximasoft.direksiyon.render;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Draws Turkish traffic signs (Trafik İşaretleri Hakkında Yönetmelik / KGM El Kitabı styles) with Canvas.
 * Used for the 3D sign textures, the HUD and the sign guide.
 */
public final class SignArt {
    public static final int SPEED30 = 0, SPEED50 = 1, SPEED70 = 2, DUR = 3, YOL_VER = 4, YAYA_GECIDI = 5,
            OKUL_GECIDI = 6, ANA_YOL = 7, DONEL_KAVSAK = 8, ADA_ETRAFI = 9, HEMZEMIN = 10, KORNA_YASAK = 11,
            PARK_YERI = 12, DURAK = 13, PARK_YASAK = 14, ISIKLI = 15, KONTROLSUZ = 16, HASTANE = 17,
            GIRILMEZ = 18, SOLA_DONULMEZ = 19, SAGA_DONULMEZ = 20, U_DONULMEZ = 21, YAYA_UYARI = 22,
            TASITA_KAPALI = 23, DURMA_PARK_YASAK = 24, MECBURI_SAG = 25, KAYGAN = 26, ANA_YOL_KAVSAK = 27,
            ARROW_LEFT_STRAIGHT = 28, ARROW_STRAIGHT_RIGHT = 29, ROAD_OKUL = 30, ROAD_DURAK = 31,
            SPEED20 = 32, ASGARI_HIZ = 33, SOLLAMA_YASAK = 34, HIZ_SONU = 35, CIFT_YON = 36, DAR_YOL = 37,
            CROSSBUCK = 38, YAVAS = 39, ROAD_SHOP = 40, COUNT = 41;

    public static final int CAT_T = 0, CAT_TT = 1, CAT_B = 2, CAT_ROAD = 3;

    /** id, category, name, meaning (sign guide). */
    public static final Object[][] GUIDE = {
            {DUR, CAT_TT, "DUR", "Kavşakta mutlaka tam durulur; ana yoldaki araçlara yol verildikten sonra geçilir."},
            {YOL_VER, CAT_TT, "Yol Ver", "Ana yoldaki araçlara geçiş hakkı verilir. Yol boşsa durmadan geçilebilir."},
            {ANA_YOL, CAT_B, "Ana Yol", "Ana yolda olduğunuzu ve kavşaklarda geçiş hakkının sizde olduğunu gösterir."},
            {SPEED30, CAT_TT, "Azami Hız 30", "Bu levhadan sonra 30 km/s'ten fazla hız yapılamaz (okul, yaşam alanları)."},
            {SPEED50, CAT_TT, "Azami Hız 50", "Yerleşim yeri içindeki otomobiller için genel hız sınırı."},
            {SPEED70, CAT_TT, "Azami Hız 70", "Levha ile yükseltilmiş sınır (geniş, bölünmüş şehir içi yollar)."},
            {HIZ_SONU, CAT_TT, "Azami Hız Sınırlaması Sonu", "Levhayla getirilen hız sınırı burada biter; genel sınır geçerlidir."},
            {ASGARI_HIZ, CAT_TT, "Asgari Hız Sınırlaması", "Levhadaki hızdan daha yavaş gidilemez (mavi zemin)."},
            {YAYA_GECIDI, CAT_B, "Yaya Geçidi", "Yaya geçidinin yerini gösterir. Geçitteki yayalara yol verilir."},
            {YAYA_UYARI, CAT_T, "Yaya Geçidi (Uyarı)", "İleride yaya geçidi var; yavaşlayın ve dikkatli olun."},
            {OKUL_GECIDI, CAT_T, "Okul Geçidi", "Okul bölgesi; çocuklar yola çıkabilir. Yavaşlayın."},
            {ISIKLI, CAT_T, "Işıklı İşaret Cihazı", "İleride trafik ışıkları var."},
            {KONTROLSUZ, CAT_T, "Kontrolsüz Kavşak", "Işık ve levha olmayan kavşak; sağdan gelene yol verilir."},
            {ANA_YOL_KAVSAK, CAT_T, "Ana Yol – Tali Yol Kavşağı", "Kalın çizgi ana yolu gösterir; tali yoldan gelenler yol verir."},
            {DONEL_KAVSAK, CAT_T, "Dönel Kavşak", "İleride dönel kavşak var. Kavşak içindeki araçlara yol verilir."},
            {ADA_ETRAFI, CAT_TT, "Ada Etrafında Dönünüz", "Dönel kavşakta adanın etrafında saat yönünün tersine dönülür."},
            {HEMZEMIN, CAT_T, "Kontrollü Demiryolu Geçidi", "Bariyerli hemzemin geçit. Bariyer kapanırken geçilmez."},
            {CROSSBUCK, CAT_T, "Demiryolu Geçidi İşareti", "Geçidin hemen önündeki işaret; trene her zaman yol verilir."},
            {KORNA_YASAK, CAT_TT, "Sesli İkaz Yasağı", "Korna kullanmak yasaktır (hastane, okul çevresi)."},
            {HASTANE, CAT_B, "Hastane", "Yakında hastane var. Sessiz olun, ambulanslara dikkat edin."},
            {PARK_YERI, CAT_B, "Park Yeri", "Araçların park edebileceği yeri gösterir."},
            {PARK_YASAK, CAT_TT, "Park Etmek Yasaktır", "Bu kesimde park edilemez; kısa süreli duraklama serbesttir."},
            {DURMA_PARK_YASAK, CAT_TT, "Duraklamak ve Park Etmek Yasaktır", "Bu kesimde araç durdurulamaz da."},
            {DURAK, CAT_B, "Otobüs Durağı", "Toplu taşıma durağı. 15 m içinde park edilmez."},
            {GIRILMEZ, CAT_TT, "Girilmez", "Bu yöne taşıt girişi yasaktır (tek yönlü yolun çıkışı)."},
            {TASITA_KAPALI, CAT_TT, "Taşıt Trafiğine Kapalı Yol", "Her iki yönde de motorlu taşıt giremez."},
            {SOLA_DONULMEZ, CAT_TT, "Sola Dönülmez", "Kavşakta sola dönüş yasaktır."},
            {SAGA_DONULMEZ, CAT_TT, "Sağa Dönülmez", "Kavşakta sağa dönüş yasaktır."},
            {U_DONULMEZ, CAT_TT, "U Dönüşü Yapılmaz", "Geri dönüş yasaktır."},
            {SOLLAMA_YASAK, CAT_TT, "Öndeki Taşıtı Geçmek Yasaktır", "Bu kesimde sollama yapılmaz."},
            {MECBURI_SAG, CAT_TT, "İleriden Sağa Mecburi Yön", "Yalnızca sağa gidilebilir (mavi daire)."},
            {CIFT_YON, CAT_T, "İki Yönlü Trafik", "Tek yönlü yoldan çift yönlü yola geçiliyor."},
            {DAR_YOL, CAT_T, "Daralan Yol", "Yol ileride daralıyor; hızınızı azaltın."},
            {KAYGAN, CAT_T, "Kaygan Yol", "Yol yüzeyi kaygan olabilir; ani fren ve dönüşten kaçının."},
    };

    /** English name and meaning for each GUIDE entry (same order). */
    public static final String[][] GUIDE_EN = {
            {"STOP", "You must stop completely at the junction; go after giving way to the main road."},
            {"Give Way", "Give priority to traffic on the main road. If it is clear you may go without stopping."},
            {"Main Road", "You are on the main road and have priority at junctions."},
            {"Speed Limit 30", "No faster than 30 km/h after this sign (schools, residential areas)."},
            {"Speed Limit 50", "General limit for cars in built-up areas."},
            {"Speed Limit 70", "Limit raised by sign (wide, divided town roads)."},
            {"End of Speed Limit", "The signed limit ends here; the general limit applies."},
            {"Minimum Speed", "You may not drive slower than the speed shown (blue sign)."},
            {"Pedestrian Crossing", "Marks the crossing. Give way to pedestrians on it."},
            {"Pedestrian Crossing Ahead", "A pedestrian crossing is ahead; slow down and take care."},
            {"School Crossing", "School area; children may step into the road. Slow down."},
            {"Traffic Signals", "Traffic lights ahead."},
            {"Uncontrolled Junction", "Junction without lights or signs; give way to traffic from the right."},
            {"Main Road – Side Road Junction", "The thick line is the main road; traffic from the side road gives way."},
            {"Roundabout Ahead", "Roundabout ahead. Give way to vehicles on it."},
            {"Go Round the Island", "Drive anticlockwise around the roundabout island."},
            {"Level Crossing with Barriers", "Railway crossing with barriers. Do not cross while they are closing."},
            {"Railway Crossing (Crossbuck)", "Placed right before the tracks; always give way to the train."},
            {"No Horn", "Use of the horn is forbidden (near hospitals and schools)."},
            {"Hospital", "Hospital nearby. Keep quiet and watch for ambulances."},
            {"Parking", "Shows where vehicles may park."},
            {"No Parking", "No parking on this stretch; a short stop is allowed."},
            {"No Stopping or Parking", "You may not even stop on this stretch."},
            {"Bus Stop", "Public transport stop. No parking within 15 m."},
            {"No Entry", "Vehicles may not enter in this direction (exit of a one-way street)."},
            {"Road Closed to Vehicles", "No motor vehicles in either direction."},
            {"No Left Turn", "Turning left at the junction is forbidden."},
            {"No Right Turn", "Turning right at the junction is forbidden."},
            {"No U-Turn", "U-turns are forbidden."},
            {"No Overtaking", "No overtaking on this stretch."},
            {"Turn Right Ahead", "You may only go right (blue circle)."},
            {"Two-Way Traffic", "A one-way road becomes two-way."},
            {"Road Narrows", "The road narrows ahead; reduce speed."},
            {"Slippery Road", "The surface may be slippery; avoid sudden braking and steering."},
    };

    public static String guideName(int i) { return com.maximasoft.direksiyon.engine.T.en ? GUIDE_EN[i][0] : (String) GUIDE[i][2]; }
    public static String guideDesc(int i) { return com.maximasoft.direksiyon.engine.T.en ? GUIDE_EN[i][1] : (String) GUIDE[i][3]; }

    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG);
    static final int RED = 0xFFD32F2F, BLUE = 0xFF1565C0, YELLOW = 0xFFFFC400, WHITE = 0xFFFFFFFF, BLACK = 0xFF111111;

    public static void draw(Canvas c, int id, float x, float y, float s) {
        c.save();
        c.translate(x, y);
        c.scale(s / 100f, s / 100f);
        P.setShader(null);
        P.setStrokeCap(Paint.Cap.BUTT);
        switch (id) {
            case SPEED20: speed(c, "20"); break;
            case SPEED30: speed(c, "30"); break;
            case SPEED50: speed(c, "50"); break;
            case SPEED70: speed(c, "70"); break;
            case DUR: dur(c); break;
            case YOL_VER: yolVer(c); break;
            case YAYA_GECIDI: blueSquare(c); walker(c, 50, 54, 0.85f, WHITE, false); zebra(c); break;
            case YAYA_UYARI: warning(c); walker(c, 50, 62, 0.62f, BLACK, false); break;
            case OKUL_GECIDI: warning(c); walker(c, 42, 64, 0.55f, BLACK, true); walker(c, 60, 66, 0.45f, BLACK, true); break;
            case ANA_YOL: anaYol(c); break;
            case DONEL_KAVSAK: warning(c); roundArrows(c, 50, 64, 15, BLACK); break;
            case ADA_ETRAFI: blueCircle(c); roundArrows(c, 50, 50, 22, WHITE); break;
            case HEMZEMIN: warning(c); gate(c); break;
            case KORNA_YASAK: prohibition(c); horn(c); slash(c); break;
            case PARK_YERI: blueSquare(c); text(c, "P", 50, 74, 70, WHITE); break;
            case DURAK: blueSquare(c); bus(c); break;
            case PARK_YASAK: noParking(c, false); break;
            case DURMA_PARK_YASAK: noParking(c, true); break;
            case ISIKLI: warning(c); lightIcon(c); break;
            case KONTROLSUZ: warning(c); xIcon(c); break;
            case HASTANE: blueSquare(c); P.setColor(WHITE); c.drawRect(22, 22, 78, 78, P); text(c, "H", 50, 72, 58, BLUE); break;
            case GIRILMEZ: P.setColor(RED); P.setStyle(Paint.Style.FILL); c.drawCircle(50, 50, 46, P); P.setColor(WHITE); c.drawRect(18, 42, 82, 58, P); break;
            case TASITA_KAPALI: prohibition(c); break;
            case SOLA_DONULMEZ: prohibition(c); turnArrow(c, true); slash(c); break;
            case SAGA_DONULMEZ: prohibition(c); turnArrow(c, false); slash(c); break;
            case U_DONULMEZ: prohibition(c); uArrow(c); slash(c); break;
            case SOLLAMA_YASAK: prohibition(c); carIcon(c, 36, 54, RED); carIcon(c, 64, 54, BLACK); break;
            case MECBURI_SAG: blueCircle(c); turnArrowWhite(c); break;
            case ASGARI_HIZ: blueCircle(c); text(c, "30", 50, 64, 42, WHITE); break;
            case HIZ_SONU: P.setStyle(Paint.Style.FILL); P.setColor(WHITE); c.drawCircle(50, 50, 46, P);
                P.setStyle(Paint.Style.STROKE); P.setColor(0xFF333333); P.setStrokeWidth(2); c.drawCircle(50, 50, 45, P);
                text(c, "50", 50, 64, 40, 0xFF888888);
                P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(4); P.setColor(BLACK);
                for (int i = -2; i <= 2; i++) c.drawLine(22 + i * 5, 78 + i * 5, 78 + i * 5, 22 + i * 5, P);
                break;
            case CIFT_YON: warning(c); arrowV(c, 42, 66, true); arrowV(c, 58, 66, false); break;
            case DAR_YOL: warning(c); narrow(c); break;
            case KAYGAN: warning(c); carIcon(c, 50, 58, BLACK); break;
            case ANA_YOL_KAVSAK: warning(c); P.setColor(BLACK); P.setStyle(Paint.Style.FILL); c.drawRect(46, 38, 54, 82, P); c.drawRect(30, 58, 70, 62, P); break;
            case CROSSBUCK: crossbuck(c); break;
            case ARROW_LEFT_STRAIGHT: roadArrow(c, true); break;
            case ARROW_STRAIGHT_RIGHT: roadArrow(c, false); break;
            case ROAD_OKUL: roadText(c, "OKUL"); break;
            case ROAD_DURAK: roadText(c, "DURAK"); break;
            case YAVAS: roadText(c, "YAVAŞ"); break;
            default: break;
        }
        c.restore();
    }

    // ---------------------------------------------------------------- shapes
    private static void speed(Canvas c, String t) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(RED);
        c.drawCircle(50, 50, 47, P);
        P.setColor(WHITE);
        c.drawCircle(50, 50, 36, P);
        text(c, t, 50, 66, t.length() > 2 ? 34 : 44, BLACK);
    }

    private static void dur(Canvas c) {
        Path p = new Path();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 8 + i * Math.PI / 4;
            float x = 50 + (float) Math.cos(a) * 48, y = 50 + (float) Math.sin(a) * 48;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        c.drawPath(p, P);
        c.save();
        c.scale(0.9f, 0.9f, 50, 50);
        P.setColor(RED);
        c.drawPath(p, P);
        c.restore();
        text(c, "DUR", 50, 62, 34, WHITE);
    }

    private static void yolVer(Canvas c) {
        Path p = new Path();
        p.moveTo(4, 10); p.lineTo(96, 10); p.lineTo(50, 92); p.close();
        P.setStyle(Paint.Style.FILL);
        P.setColor(RED);
        c.drawPath(p, P);
        Path q = new Path();
        q.moveTo(20, 19); q.lineTo(80, 19); q.lineTo(50, 72); q.close();
        P.setColor(WHITE);
        c.drawPath(q, P);
    }

    private static void warning(Canvas c) {
        Path p = new Path();
        p.moveTo(50, 6); p.lineTo(96, 90); p.lineTo(4, 90); p.close();
        P.setStyle(Paint.Style.FILL);
        P.setColor(RED);
        c.drawPath(p, P);
        Path q = new Path();
        q.moveTo(50, 22); q.lineTo(83, 82); q.lineTo(17, 82); q.close();
        P.setColor(WHITE);
        c.drawPath(q, P);
    }

    private static void prohibition(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(RED);
        c.drawCircle(50, 50, 47, P);
        P.setColor(WHITE);
        c.drawCircle(50, 50, 37, P);
    }

    private static void slash(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(RED);
        P.setStrokeWidth(9);
        c.drawLine(24, 24, 76, 76, P);
    }

    private static void blueSquare(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        c.drawRoundRect(new RectF(2, 2, 98, 98), 8, 8, P);
        P.setColor(BLUE);
        c.drawRoundRect(new RectF(6, 6, 94, 94), 6, 6, P);
    }

    private static void blueCircle(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        c.drawCircle(50, 50, 48, P);
        P.setColor(BLUE);
        c.drawCircle(50, 50, 45, P);
    }

    private static void anaYol(Canvas c) {
        Path p = new Path();
        p.moveTo(50, 2); p.lineTo(98, 50); p.lineTo(50, 98); p.lineTo(2, 50); p.close();
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        c.drawPath(p, P);
        Path q = new Path();
        q.moveTo(50, 18); q.lineTo(82, 50); q.lineTo(50, 82); q.lineTo(18, 50); q.close();
        P.setColor(YELLOW);
        c.drawPath(q, P);
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeWidth(2);
        P.setColor(0xFF444444);
        c.drawPath(p, P);
    }

    private static void text(Canvas c, String t, float x, float y, float size, int color) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(color);
        P.setTextAlign(Paint.Align.CENTER);
        P.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        P.setTextSize(size);
        c.drawText(t, x, y, P);
    }

    /** Simple walking person pictogram. */
    private static void walker(Canvas c, float x, float y, float k, int color, boolean child) {
        P.setColor(color);
        P.setStyle(Paint.Style.FILL);
        c.drawCircle(x + 2 * k, y - 34 * k, 6 * k, P);
        P.setStyle(Paint.Style.STROKE);
        P.setStrokeCap(Paint.Cap.ROUND);
        P.setStrokeWidth(7 * k);
        c.drawLine(x, y - 25 * k, x - 2 * k, y - 4 * k, P);                 // body
        c.drawLine(x - 2 * k, y - 4 * k, x - 12 * k, y + 16 * k, P);         // legs
        c.drawLine(x - 2 * k, y - 4 * k, x + 10 * k, y + 16 * k, P);
        c.drawLine(x, y - 20 * k, x - 12 * k, y - 8 * k, P);                 // arms
        c.drawLine(x, y - 20 * k, x + 12 * k, y - 10 * k, P);
        if (child) {
            P.setStyle(Paint.Style.FILL);
            c.drawRect(x - 14 * k, y - 22 * k, x - 6 * k, y - 10 * k, P);   // school bag
        }
        P.setStrokeCap(Paint.Cap.BUTT);
    }

    private static void zebra(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        for (int i = 0; i < 4; i++) c.drawRect(16 + i * 18, 80, 26 + i * 18, 88, P);
    }

    private static void roundArrows(Canvas c, float cx, float cy, float r, int color) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(color);
        P.setStrokeWidth(r * 0.35f);
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        for (int i = 0; i < 3; i++) {
            float start = i * 120 + 15;
            c.drawArc(o, start, 75, false, P);
            double a = Math.toRadians(start);
            float ax = cx + (float) Math.cos(a) * r, ay = cy + (float) Math.sin(a) * r;
            P.setStyle(Paint.Style.FILL);
            Path h = new Path();
            // arrowhead pointing counter-clockwise (backwards along the arc)
            float tx = (float) Math.sin(a), ty = (float) -Math.cos(a);
            float nx = (float) Math.cos(a), ny = (float) Math.sin(a);
            float s = r * 0.45f;
            h.moveTo(ax + tx * s, ay + ty * s);
            h.lineTo(ax + nx * s * 0.8f, ay + ny * s * 0.8f);
            h.lineTo(ax - nx * s * 0.8f, ay - ny * s * 0.8f);
            h.close();
            c.drawPath(h, P);
            P.setStyle(Paint.Style.STROKE);
        }
    }

    private static void gate(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(BLACK);
        c.drawRect(28, 50, 32, 80, P);
        c.drawRect(68, 50, 72, 80, P);
        for (int i = 0; i < 4; i++) {
            P.setColor(i % 2 == 0 ? BLACK : 0xFF666666);
            c.drawRect(26 + i * 12, 54, 38 + i * 12, 60, P);
        }
        c.drawRect(26, 66, 74, 70, P);
    }

    private static void horn(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(BLACK);
        Path p = new Path();
        p.moveTo(28, 44); p.lineTo(40, 44); p.lineTo(66, 30); p.lineTo(66, 70); p.lineTo(40, 56); p.lineTo(28, 56); p.close();
        c.drawPath(p, P);
    }

    private static void bus(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        c.drawRoundRect(new RectF(20, 26, 80, 68), 6, 6, P);
        P.setColor(BLUE);
        c.drawRect(25, 32, 75, 46, P);
        P.setColor(WHITE);
        c.drawCircle(32, 72, 6, P);
        c.drawCircle(68, 72, 6, P);
        text(c, "D", 50, 92, 16, WHITE);
    }

    private static void noParking(Canvas c, boolean both) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(RED);
        c.drawCircle(50, 50, 47, P);
        P.setColor(BLUE);
        c.drawCircle(50, 50, 37, P);
        P.setStyle(Paint.Style.STROKE);
        P.setColor(RED);
        P.setStrokeWidth(9);
        c.drawLine(24, 24, 76, 76, P);
        if (both) c.drawLine(76, 24, 24, 76, P);
    }

    private static void lightIcon(Canvas c) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(BLACK);
        c.drawRoundRect(new RectF(40, 36, 60, 84), 5, 5, P);
        P.setColor(RED); c.drawCircle(50, 45, 5, P);
        P.setColor(YELLOW); c.drawCircle(50, 60, 5, P);
        P.setColor(0xFF2E7D32); c.drawCircle(50, 75, 5, P);
    }

    private static void xIcon(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(BLACK);
        P.setStrokeWidth(8);
        c.drawLine(36, 44, 64, 76, P);
        c.drawLine(64, 44, 36, 76, P);
    }

    private static void turnArrow(Canvas c, boolean left) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(BLACK);
        P.setStrokeWidth(8);
        float s = left ? 1 : -1;
        c.drawLine(56 - 6 * (1 - s), 76, 56 - 6 * (1 - s), 46, P);
        Path p = new Path();
        p.moveTo(50 + 6 * s, 46);
        p.quadTo(50 + 6 * s, 38, 50 - 4 * s, 38);
        c.drawPath(p, P);
        P.setStyle(Paint.Style.FILL);
        Path h = new Path();
        h.moveTo(50 - 18 * s, 38); h.lineTo(50 - 4 * s, 28); h.lineTo(50 - 4 * s, 48); h.close();
        c.drawPath(h, P);
    }

    private static void turnArrowWhite(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(WHITE);
        P.setStrokeWidth(10);
        c.drawLine(40, 78, 40, 52, P);
        c.drawLine(40, 52, 62, 52, P);
        P.setStyle(Paint.Style.FILL);
        Path h = new Path();
        h.moveTo(78, 52); h.lineTo(60, 38); h.lineTo(60, 66); h.close();
        c.drawPath(h, P);
    }

    private static void uArrow(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(BLACK);
        P.setStrokeWidth(7);
        c.drawLine(60, 76, 60, 46, P);
        c.drawArc(new RectF(38, 34, 60, 58), 180, 180, false, P);
        c.drawLine(38, 46, 38, 60, P);
        P.setStyle(Paint.Style.FILL);
        Path h = new Path();
        h.moveTo(38, 72); h.lineTo(28, 58); h.lineTo(48, 58); h.close();
        c.drawPath(h, P);
    }

    private static void carIcon(Canvas c, float x, float y, int color) {
        P.setStyle(Paint.Style.FILL);
        P.setColor(color);
        c.drawRoundRect(new RectF(x - 10, y - 14, x + 10, y + 14), 4, 4, P);
        P.setColor(WHITE);
        c.drawRect(x - 7, y - 9, x + 7, y - 4, P);
    }

    private static void arrowV(Canvas c, float x, float y, boolean up) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(BLACK);
        P.setStrokeWidth(5);
        c.drawLine(x, y - 18, x, y + 14, P);
        P.setStyle(Paint.Style.FILL);
        Path h = new Path();
        float t = up ? y - 26 : y + 22, b = up ? y - 14 : y + 10;
        h.moveTo(x, t); h.lineTo(x - 7, b); h.lineTo(x + 7, b); h.close();
        c.drawPath(h, P);
    }

    private static void narrow(Canvas c) {
        P.setStyle(Paint.Style.STROKE);
        P.setColor(BLACK);
        P.setStrokeWidth(5);
        c.drawLine(36, 82, 36, 66, P);
        c.drawLine(36, 66, 44, 56, P);
        c.drawLine(44, 56, 44, 40, P);
        c.drawLine(64, 82, 64, 66, P);
        c.drawLine(64, 66, 56, 56, P);
        c.drawLine(56, 56, 56, 40, P);
    }

    private static void crossbuck(Canvas c) {
        c.save();
        c.rotate(35, 50, 50);
        P.setStyle(Paint.Style.FILL);
        for (int k = 0; k < 2; k++) {
            if (k == 1) c.rotate(-70, 50, 50);
            P.setColor(RED);
            c.drawRect(4, 42, 96, 58, P);
            P.setColor(WHITE);
            c.drawRect(6, 44, 94, 56, P);
            P.setColor(RED);
            for (int i = 0; i < 4; i++) c.drawRect(12 + i * 22, 44, 22 + i * 22, 56, P);
        }
        c.restore();
    }

    private static void roadArrow(Canvas c, boolean left) {
        // painted lane arrow on transparent background (drawn white)
        P.setStyle(Paint.Style.FILL);
        P.setColor(WHITE);
        float m = left ? 1 : -1;
        c.drawRect(46, 40, 54, 98, P);
        Path h = new Path();
        h.moveTo(50, 4); h.lineTo(36, 40); h.lineTo(64, 40); h.close();
        c.drawPath(h, P);
        Path b = new Path();
        b.moveTo(50, 70); b.lineTo(50 - 18 * m, 52); b.lineTo(50 - 18 * m, 60); b.lineTo(50, 78); b.close();
        c.drawPath(b, P);
        Path t = new Path();
        t.moveTo(50 - 30 * m, 44); t.lineTo(50 - 12 * m, 42); t.lineTo(50 - 22 * m, 62); t.close();
        c.drawPath(t, P);
    }

    private static void roadText(Canvas c, String t) {
        c.save();
        c.scale(1f, 1f);
        text(c, t, 50, 64, t.length() > 4 ? 24 : 30, WHITE);
        c.restore();
    }

    public static String category(int cat) {
        switch (cat) {
            case CAT_T: return com.maximasoft.direksiyon.engine.T.t("Tehlike Uyarı İşaretleri", "Warning Signs");
            case CAT_TT: return com.maximasoft.direksiyon.engine.T.t("Trafik Tanzim İşaretleri", "Regulatory Signs");
            case CAT_B: return com.maximasoft.direksiyon.engine.T.t("Bilgi İşaretleri", "Information Signs");
            default: return com.maximasoft.direksiyon.engine.T.t("Yer İşaretleri", "Road Markings");
        }
    }

    public static int bgColor() { return Color.TRANSPARENT; }
}
