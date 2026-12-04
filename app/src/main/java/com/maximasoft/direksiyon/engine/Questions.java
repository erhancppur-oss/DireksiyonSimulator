package com.maximasoft.direksiyon.engine;

import com.maximasoft.direksiyon.render.SignArt;

/**
 * Theory questions written in the style of the MEB e-sınav "Trafik ve Çevre Bilgisi" part.
 * They are original wordings based on the Karayolları Trafik Kanunu / Yönetmeliği, not copies of exam items.
 */
public final class Questions {
    public static final class Q {
        public final String text, explain;
        public final String[] opts;
        public final int answer, sign;
        Q(int sign, String text, String[] opts, int answer, String explain) {
            this.sign = sign;
            this.text = text;
            this.opts = opts;
            this.answer = answer;
            this.explain = explain;
        }
    }

    private static String[] o(String... s) { return s; }

    public static final Q[] ALL = {
            new Q(SignArt.DUR, "Şekildeki levhanın bulunduğu kavşakta sürücü ne yapmalıdır?",
                    o("Yavaşlayıp kavşağı kontrol ederek geçmeli", "Durmadan, korna çalarak geçmeli", "Tam durup ana yoldaki araçlara yol verdikten sonra geçmeli", "Hızlanarak kavşağı bir an önce terk etmeli"), 2,
                    "DUR levhası 'mutlaka dur' demektir. Yol boş olsa bile tam durulur, sonra geçiş hakkı verilerek geçilir."),
            new Q(SignArt.YOL_VER, "Şekildeki levha neyi bildirir?",
                    o("Ana yola yaklaşıldığını, ana yoldaki araçlara yol verilmesi gerektiğini", "Taşıt trafiğine kapalı yolu", "İleride yolun daraldığını", "Öncelikli yolda olunduğunu"), 0,
                    "YOL VER levhasında ana yolda araç yoksa durmadan geçilebilir; araç varsa durulup yol verilir."),
            new Q(SignArt.ANA_YOL, "Sarı baklava dilimi şeklindeki bu levha neyi gösterir?",
                    o("Park yeri", "Ana yol (öncelikli yol)", "Tehlikeli viraj", "Yol çalışması"), 1,
                    "Ana yol levhası, kavşaklarda geçiş hakkının bu yoldaki araçlarda olduğunu gösterir."),
            new Q(SignArt.KONTROLSUZ, "Işık, levha veya görevli bulunmayan kavşağa aynı anda gelen iki araçtan hangisi önce geçer?",
                    o("Soldan gelen", "Sağdan gelen", "Daha büyük olan", "Daha hızlı olan"), 1,
                    "Kontrolsüz kavşakta geçiş hakkı sağdan gelen araca aittir."),
            new Q(SignArt.DONEL_KAVSAK, "Dönel kavşaklarda geçiş hakkı hangi araca aittir?",
                    o("Kavşağa girmek üzere olan araca", "Kavşak içinde dönmekte olan araca", "Ağır vasıtaya", "Sağdan gelen araca"), 1,
                    "Dönel kavşağa giren sürücüler, kavşak içindeki araçlara geçiş hakkı vermek zorundadır."),
            new Q(SignArt.SPEED50, "Levha bulunmayan yerleşim yeri içindeki yolda otomobiller için azami hız kaç km/s'tir?",
                    o("30", "50", "70", "82"), 1,
                    "Karayolları Trafik Yönetmeliği'ne göre otomobiller için yerleşim yeri içi genel hız sınırı 50 km/s'tir."),
            new Q(-1, "Yönetmelikteki hız tablosuna göre otomobiller için yerleşim yeri dışındaki bölünmüş yollarda azami hız kaç km/s'tir?",
                    o("82", "90", "110", "140"), 2,
                    "Bölünmüş yollarda otomobil için azami hız 110 km/s'tir; iki şeritli yollarda 90 km/s'tir."),
            new Q(-1, "Yönetmelikteki hız tablosuna göre otomobiller için otoyolda azami hız kaç km/s'tir?",
                    o("100", "110", "120", "150"), 2,
                    "Yönetmelik tablosunda otoyolda otomobil için 120 km/s yazar; KGM bazı otoyollarda levhayla daha yüksek sınır uygulayabilir. Levha her zaman esastır."),
            new Q(-1, "90 km/s hızla giden bir otomobil, öndeki araçla en az kaç metre takip mesafesi bırakmalıdır?",
                    o("20 m", "30 m", "45 m", "90 m"), 2,
                    "Pratik kural: takip mesafesi, hızın km/s cinsinden yarısı kadar metre olmalıdır (90 / 2 = 45 m)."),
            new Q(SignArt.ISIKLI, "Trafik ışıklarında kırmızı ve sarı ışığın birlikte yanması ne anlama gelir?",
                    o("Geçiş serbesttir", "Yeşil ışık yanacak, harekete hazırlan (henüz geçme)", "Dur, ışık arızalı", "Yalnızca sağa dönülebilir"), 1,
                    "Kırmızı-sarı birlikte 'hazırlan' demektir. Hareket için yeşil ışık beklenir."),
            new Q(SignArt.ISIKLI, "Tek başına yanan sarı ışık sürücüye neyi bildirir?",
                    o("Hızlanarak geçmesini", "Durması gerektiğini; güvenle duramayacak kadar yakınsa dikkatle geçmesini", "Korna çalmasını", "Geri dönmesini"), 1,
                    "Sarı ışık 'dur' anlamına gelir. Durma çizgisine çok yakın ve ani frenle tehlike yaratacaksanız dikkatle geçersiniz."),
            new Q(SignArt.YAYA_GECIDI, "Işık bulunmayan yaya geçidinde karşıya geçmekte olan yaya varsa sürücü ne yapmalıdır?",
                    o("Korna çalıp yayayı uyarmalı", "Yayanın önünden hızla geçmeli", "Yavaşlayıp durmalı, yayaya geçiş hakkı vermeli", "Selektör yapıp geçmeli"), 2,
                    "Yaya geçitlerinde yayalara geçiş hakkı verilir; sürücü yavaşlar, gerekirse durur."),
            new Q(-1, "Işıklı ve sesli uyarı işaretlerini kullanan ambulans arkadan geldiğinde ne yapılmalıdır?",
                    o("Hızlanıp önünden kaçmalı", "Sağa yanaşıp yavaşlamalı, gerekirse durarak yol vermeli", "Olduğu şeritte aynı hızla devam etmeli", "Sola yanaşıp durmalı"), 1,
                    "Geçiş üstünlüğü olan araçlara yol vermek zorunludur: sağa yanaşılır, yavaşlanır, gerekirse durulur."),
            new Q(SignArt.PARK_YASAK, "Yaya geçitlerine ve kavşaklara kaç metre mesafe içinde park etmek yasaktır?",
                    o("2 m", "5 m", "15 m", "50 m"), 1,
                    "Kavşak ve yaya geçitlerine 5 m mesafe içinde park edilmez."),
            new Q(SignArt.DURAK, "Otobüs durağına kaç metre mesafe içinde park etmek yasaktır?",
                    o("5 m", "10 m", "15 m", "25 m"), 2,
                    "Otobüs, troleybüs ve tramvay duraklarına 15 m mesafe içinde park edilmez."),
            new Q(-1, "Çok şeritli yolda sola dönecek sürücü hangi şeritte olmalıdır?",
                    o("En sağ şeritte", "Orta şeritte", "En sol şeritte", "Fark etmez"), 2,
                    "Sola dönüş en sol şeritten, sağa dönüş en sağ şeritten yapılır."),
            new Q(-1, "Şerit değiştirirken doğru sıralama hangisidir?",
                    o("Manevra – sinyal – ayna", "Ayna – sinyal – kontrol – manevra", "Sinyal – manevra – ayna", "Korna – manevra"), 1,
                    "Önce aynalar ve kör nokta kontrol edilir, sinyal verilir, tekrar kontrol edilip manevra yapılır."),
            new Q(-1, "Gece karşıdan araç gelirken hangi farlar kullanılmalıdır?",
                    o("Uzun huzmeli farlar", "Kısa huzmeli farlar", "Sis farları", "Farlar kapatılmalı"), 1,
                    "Karşıdan gelen sürücünün gözünü kamaştırmamak için uzun far kısa hüzmeye çevrilir."),
            new Q(-1, "Emniyet kemeri ile ilgili hangisi doğrudur?",
                    o("Sadece şehirler arası yolda takılır", "Sadece ön koltukta takılır", "Şehir içinde ve dışında, araç hareket etmeden önce takılmalıdır", "Kısa mesafede gerekmez"), 2,
                    "Emniyet kemeri, yerleşim yeri içinde ve dışında takılmak zorundadır."),
            new Q(-1, "Kesik çizgilerle ayrılmış şeritlerle ilgili hangisi doğrudur?",
                    o("Şerit değiştirmek yasaktır", "Güvenli olmak şartıyla şerit değiştirilebilir", "Sadece kamyonlar geçebilir", "Park yeri belirtir"), 1,
                    "Kesik çizgi, kurallara uyularak geçilebileceğini; devamlı çizgi ise geçilemeyeceğini gösterir."),
            new Q(SignArt.OKUL_GECIDI, "Şekildeki levhayı gören sürücü ne yapmalıdır?",
                    o("Hızını artırmalı", "Yavaşlamalı ve çocuklara karşı dikkatli olmalı", "Korna çalmalı", "Sola geçmeli"), 1,
                    "Okul geçidi levhası, çocukların yola çıkabileceği bölgeyi bildirir; yavaşlanır, dikkatli olunur."),
            new Q(SignArt.HEMZEMIN, "Bariyerli hemzemin geçitte bariyer kapanmaya başladıysa sürücü ne yapmalıdır?",
                    o("Hızlanarak geçmeli", "Durma çizgisinde durup tren geçip bariyer açılana kadar beklemeli", "Bariyerin altından geçmeli", "Korna çalarak geçmeli"), 1,
                    "Bariyer kapanırken veya ışıklı uyarı yanarken geçide girilmez; tren her zaman önceliklidir."),
            new Q(SignArt.KORNA_YASAK, "Şekildeki levha neyi bildirir?",
                    o("Sesli ikaz (korna) yasağı", "Hastane", "Gürültülü yol", "Müzik çalınabilir"), 0,
                    "Sesli ikaz yasağı, özellikle hastane ve okul çevrelerinde kullanılır."),
            new Q(-1, "Işıklı kavşakta yeşil ışıkta sola dönecek sürücü kime yol vermelidir?",
                    o("Hiç kimseye", "Arkasındaki araçlara", "Karşı yönden düz gelen ve sağa dönen araçlara", "Sadece otobüslere"), 2,
                    "Sola dönen sürücü, karşı yönden gelen araçlara geçiş hakkı vermelidir."),
            new Q(-1, "Kavşakta trafik görevlisi ile trafik ışığı farklı şey gösteriyorsa sürücü hangisine uyar?",
                    o("Trafik ışığına", "Trafik görevlisine", "Levhaya", "İstediğine"), 1,
                    "Sıralama: trafik görevlisinin işaretleri, ışıklı işaretler, levhalar ve yer işaretleri."),
            new Q(-1, "Hususi otomobil sürücüleri için yasal alkol sınırı kaç promildir?",
                    o("0,00", "0,20", "0,50", "1,00"), 2,
                    "Hususi otomobil sürücüleri için sınır 0,50 promildir; ticari ve kamu hizmeti taşıtlarında alkollü araç kullanmak yasaktır."),
            new Q(-1, "Duraklama ile park etme arasındaki fark nedir?",
                    o("Fark yoktur", "Duraklama; yolcu indirme-bindirme veya yükleme için kısa süreli beklemedir, park ise bunu aşan beklemedir", "Park sadece gece yapılır", "Duraklama sadece otoyolda yapılır"), 1,
                    "Duraklama kısa süreli bekleme; park etme, duraklama için gereken süreyi aşan beklemedir."),
            new Q(-1, "Kırmızı ışık yanarken sağa dönüş ne zaman serbesttir?",
                    o("Her zaman", "Hiçbir koşulda", "Sadece ek levha veya yeşil ok sağa dönüşe izin veriyorsa", "Gece saatlerinde"), 2,
                    "Türkiye'de kırmızı ışıkta sağa dönüş genel olarak serbest değildir; izin veren işaret varsa yapılabilir."),
            new Q(-1, "Öndeki aracı geçme (sollama) hangi taraftan yapılır?",
                    o("Sağdan", "Soldan", "Banketten", "Her iki taraftan"), 1,
                    "Sollama soldan yapılır; geçilen sürücü sağa yanaşarak kolaylık gösterir."),
            new Q(-1, "Otomobil lastiklerinde diş derinliği en az kaç mm olmalıdır?",
                    o("0,5 mm", "1,0 mm", "1,6 mm", "5 mm"), 2,
                    "Lastik diş derinliği 1,6 mm'nin altına düşmemelidir; kışın daha derin diş güvenlik sağlar."),
            new Q(-1, "Trafik kazası yerinde ilk yapılması gereken nedir?",
                    o("Yaralıları hemen taşımak", "Olay yerinin güvenliğini sağlamak ve 112'yi aramak", "Fotoğraf çekmek", "Araçları hemen çekmek"), 1,
                    "Önce olay yeri güvenliği (uyarı üçgeni, dörtlü), sonra 112 aranır ve ilk yardım uygulanır."),
            new Q(-1, "Dönel kavşaktan çıkacak sürücü hangi yöne sinyal vermelidir?",
                    o("Sola", "Sağa", "Dörtlü yakmalı", "Sinyal gerekmez"), 1,
                    "Çıkış yapılacak yoldan önce sağa sinyal verilerek diğer sürücüler bilgilendirilir."),
            new Q(-1, "Aydınlatılmış şehir içi yollarda uzun huzmeli far kullanımı için hangisi doğrudur?",
                    o("Zorunludur", "Kullanılmaz; kısa huzmeli far yeterlidir", "Sadece kavşaklarda kullanılır", "Yağmurda zorunludur"), 1,
                    "Aydınlatılmış yerleşim yeri yollarında uzun far kullanılmaz."),
            new Q(SignArt.GIRILMEZ, "Şekildeki levha neyi ifade eder?",
                    o("Park yasağı", "Girilmez (taşıt giremez)", "Durak", "Ana yol"), 1,
                    "Girilmez levhası tek yönlü yolun çıkışında bulunur; bu yöne taşıt girişi yasaktır."),
    };
}
