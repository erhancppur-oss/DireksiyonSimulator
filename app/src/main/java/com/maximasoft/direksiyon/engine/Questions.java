package com.maximasoft.direksiyon.engine;

import com.maximasoft.direksiyon.render.SignArt;

/**
 * Theory questions written in the style of the MEB e-sınav "Trafik ve Çevre Bilgisi" part.
 * They are original wordings based on the Karayolları Trafik Kanunu / Yönetmeliği, not copies of exam items.
 * English translations describe the same Turkish rules.
 */
public final class Questions {
    public static final class Q {
        private final String textTr, explainTr;
        private final String[] optsTr;
        private String textEn, explainEn;
        private String[] optsEn;
        public final int answer, sign;
        Q(int sign, String text, String[] opts, int answer, String explain) {
            this.sign = sign;
            this.textTr = text;
            this.optsTr = opts;
            this.answer = answer;
            this.explainTr = explain;
            this.textEn = text;
            this.optsEn = opts;
            this.explainEn = explain;
        }
        Q en(String text, String[] opts, String explain) { textEn = text; optsEn = opts; explainEn = explain; return this; }
        public String text() { return T.en ? textEn : textTr; }
        public String[] opts() { return T.en ? optsEn : optsTr; }
        public String explain() { return T.en ? explainEn : explainTr; }
    }

    private static String[] o(String... s) { return s; }

    public static final Q[] ALL = {
            new Q(SignArt.DUR, "Şekildeki levhanın bulunduğu kavşakta sürücü ne yapmalıdır?",
                    o("Yavaşlayıp kavşağı kontrol ederek geçmeli", "Durmadan, korna çalarak geçmeli", "Tam durup ana yoldaki araçlara yol verdikten sonra geçmeli", "Hızlanarak kavşağı bir an önce terk etmeli"), 2,
                    "DUR levhası 'mutlaka dur' demektir. Yol boş olsa bile tam durulur, sonra geçiş hakkı verilerek geçilir.")
                    .en("What must the driver do at a junction with this sign?",
                            o("Slow down, check the junction and go", "Go without stopping, sounding the horn", "Stop completely and go after giving way to traffic on the main road", "Speed up to clear the junction quickly"),
                            "The STOP (DUR) sign means you must stop. Even if the road is empty you stop completely, then give way and go."),
            new Q(SignArt.YOL_VER, "Şekildeki levha neyi bildirir?",
                    o("Ana yola yaklaşıldığını, ana yoldaki araçlara yol verilmesi gerektiğini", "Taşıt trafiğine kapalı yolu", "İleride yolun daraldığını", "Öncelikli yolda olunduğunu"), 0,
                    "YOL VER levhasında ana yolda araç yoksa durmadan geçilebilir; araç varsa durulup yol verilir.")
                    .en("What does this sign mean?",
                            o("You are approaching a main road and must give way to its traffic", "Road closed to vehicles", "Road narrows ahead", "You are on a priority road"),
                            "At a GIVE WAY sign you may go without stopping if the main road is clear; if a car is coming, stop and give way."),
            new Q(SignArt.ANA_YOL, "Sarı baklava dilimi şeklindeki bu levha neyi gösterir?",
                    o("Park yeri", "Ana yol (öncelikli yol)", "Tehlikeli viraj", "Yol çalışması"), 1,
                    "Ana yol levhası, kavşaklarda geçiş hakkının bu yoldaki araçlarda olduğunu gösterir.")
                    .en("What does this yellow diamond sign show?",
                            o("Parking", "Main road (priority road)", "Dangerous bend", "Road works"),
                            "The main road sign shows that vehicles on this road have priority at junctions."),
            new Q(SignArt.KONTROLSUZ, "Işık, levha veya görevli bulunmayan kavşağa aynı anda gelen iki araçtan hangisi önce geçer?",
                    o("Soldan gelen", "Sağdan gelen", "Daha büyük olan", "Daha hızlı olan"), 1,
                    "Kontrolsüz kavşakta geçiş hakkı sağdan gelen araca aittir.")
                    .en("Two vehicles reach a junction with no lights, signs or officer at the same time. Which goes first?",
                            o("The one from the left", "The one from the right", "The bigger one", "The faster one"),
                            "At an uncontrolled junction the vehicle coming from the right has priority."),
            new Q(SignArt.DONEL_KAVSAK, "Dönel kavşaklarda geçiş hakkı hangi araca aittir?",
                    o("Kavşağa girmek üzere olan araca", "Kavşak içinde dönmekte olan araca", "Ağır vasıtaya", "Sağdan gelen araca"), 1,
                    "Dönel kavşağa giren sürücüler, kavşak içindeki araçlara geçiş hakkı vermek zorundadır.")
                    .en("Who has priority at a roundabout?",
                            o("The vehicle about to enter", "The vehicle already circulating", "Heavy vehicles", "The vehicle from the right"),
                            "Drivers entering a roundabout must give way to vehicles already on it."),
            new Q(SignArt.SPEED50, "Levha bulunmayan yerleşim yeri içindeki yolda otomobiller için azami hız kaç km/s'tir?",
                    o("30", "50", "70", "82"), 1,
                    "Karayolları Trafik Yönetmeliği'ne göre otomobiller için yerleşim yeri içi genel hız sınırı 50 km/s'tir.")
                    .en("In a built-up area with no sign, what is the speed limit for cars in Türkiye (km/h)?",
                            o("30", "50", "70", "82"),
                            "Under the Turkish Highway Traffic Regulation the general urban limit for cars is 50 km/h."),
            new Q(-1, "Yönetmelikteki hız tablosuna göre otomobiller için yerleşim yeri dışındaki bölünmüş yollarda azami hız kaç km/s'tir?",
                    o("82", "90", "110", "140"), 2,
                    "Bölünmüş yollarda otomobil için azami hız 110 km/s'tir; iki şeritli yollarda 90 km/s'tir.")
                    .en("According to the regulation's table, what is the limit for cars on divided roads outside towns (km/h)?",
                            o("82", "90", "110", "140"),
                            "On divided roads the limit for cars is 110 km/h; on two-lane roads it is 90 km/h."),
            new Q(-1, "Yönetmelikteki hız tablosuna göre otomobiller için otoyolda azami hız kaç km/s'tir?",
                    o("100", "110", "120", "150"), 2,
                    "Yönetmelik tablosunda otoyolda otomobil için 120 km/s yazar; KGM bazı otoyollarda levhayla daha yüksek sınır uygulayabilir. Levha her zaman esastır.")
                    .en("According to the regulation's table, what is the motorway limit for cars (km/h)?",
                            o("100", "110", "120", "150"),
                            "The table says 120 km/h on motorways; the highway authority may set a higher limit with signs. The sign always applies."),
            new Q(-1, "90 km/s hızla giden bir otomobil, öndeki araçla en az kaç metre takip mesafesi bırakmalıdır?",
                    o("20 m", "30 m", "45 m", "90 m"), 2,
                    "Pratik kural: takip mesafesi, hızın km/s cinsinden yarısı kadar metre olmalıdır (90 / 2 = 45 m).")
                    .en("A car is travelling at 90 km/h. What is the minimum following distance?",
                            o("20 m", "30 m", "45 m", "90 m"),
                            "Rule of thumb: keep half your speed in metres (90 / 2 = 45 m)."),
            new Q(SignArt.ISIKLI, "Trafik ışıklarında kırmızı ve sarı ışığın birlikte yanması ne anlama gelir?",
                    o("Geçiş serbesttir", "Yeşil ışık yanacak, harekete hazırlan (henüz geçme)", "Dur, ışık arızalı", "Yalnızca sağa dönülebilir"), 1,
                    "Kırmızı-sarı birlikte 'hazırlan' demektir. Hareket için yeşil ışık beklenir.")
                    .en("What does red and amber shown together mean?",
                            o("You may go", "Green is coming, get ready (do not go yet)", "Stop, the lights are broken", "Right turns only"),
                            "Red and amber together means get ready. Wait for green before moving."),
            new Q(SignArt.ISIKLI, "Tek başına yanan sarı ışık sürücüye neyi bildirir?",
                    o("Hızlanarak geçmesini", "Durması gerektiğini; güvenle duramayacak kadar yakınsa dikkatle geçmesini", "Korna çalmasını", "Geri dönmesini"), 1,
                    "Sarı ışık 'dur' anlamına gelir. Durma çizgisine çok yakın ve ani frenle tehlike yaratacaksanız dikkatle geçersiniz.")
                    .en("What does a steady amber light tell the driver?",
                            o("Speed up and go", "Stop; go carefully only if too close to stop safely", "Sound the horn", "Turn back"),
                            "Amber means stop. Only if you are very close to the line and braking hard would be dangerous do you carefully continue."),
            new Q(SignArt.YAYA_GECIDI, "Işık bulunmayan yaya geçidinde karşıya geçmekte olan yaya varsa sürücü ne yapmalıdır?",
                    o("Korna çalıp yayayı uyarmalı", "Yayanın önünden hızla geçmeli", "Yavaşlayıp durmalı, yayaya geçiş hakkı vermeli", "Selektör yapıp geçmeli"), 2,
                    "Yaya geçitlerinde yayalara geçiş hakkı verilir; sürücü yavaşlar, gerekirse durur.")
                    .en("A pedestrian is crossing at a crossing without lights. What should the driver do?",
                            o("Sound the horn to warn them", "Drive quickly in front of them", "Slow down and stop, giving them priority", "Flash the lights and go"),
                            "Pedestrians on a crossing have priority; the driver slows down and stops if needed."),
            new Q(-1, "Işıklı ve sesli uyarı işaretlerini kullanan ambulans arkadan geldiğinde ne yapılmalıdır?",
                    o("Hızlanıp önünden kaçmalı", "Sağa yanaşıp yavaşlamalı, gerekirse durarak yol vermeli", "Olduğu şeritte aynı hızla devam etmeli", "Sola yanaşıp durmalı"), 1,
                    "Geçiş üstünlüğü olan araçlara yol vermek zorunludur: sağa yanaşılır, yavaşlanır, gerekirse durulur.")
                    .en("An ambulance with lights and siren comes from behind. What should you do?",
                            o("Speed up to get away", "Move right, slow down and stop if necessary to let it pass", "Carry on in your lane at the same speed", "Move left and stop"),
                            "You must make way for emergency vehicles: move right, slow down and stop if necessary."),
            new Q(SignArt.PARK_YASAK, "Yaya geçitlerine ve kavşaklara kaç metre mesafe içinde park etmek yasaktır?",
                    o("2 m", "5 m", "15 m", "50 m"), 1,
                    "Kavşak ve yaya geçitlerine 5 m mesafe içinde park edilmez.")
                    .en("Within what distance of crossings and junctions is parking forbidden?",
                            o("2 m", "5 m", "15 m", "50 m"),
                            "No parking within 5 m of junctions and pedestrian crossings."),
            new Q(SignArt.DURAK, "Otobüs durağına kaç metre mesafe içinde park etmek yasaktır?",
                    o("5 m", "10 m", "15 m", "25 m"), 2,
                    "Otobüs, troleybüs ve tramvay duraklarına 15 m mesafe içinde park edilmez.")
                    .en("Within what distance of a bus stop is parking forbidden?",
                            o("5 m", "10 m", "15 m", "25 m"),
                            "No parking within 15 m of bus, trolleybus and tram stops."),
            new Q(-1, "Çok şeritli yolda sola dönecek sürücü hangi şeritte olmalıdır?",
                    o("En sağ şeritte", "Orta şeritte", "En sol şeritte", "Fark etmez"), 2,
                    "Sola dönüş en sol şeritten, sağa dönüş en sağ şeritten yapılır.")
                    .en("On a multi-lane road, which lane should a driver turning left be in?",
                            o("The rightmost lane", "The middle lane", "The leftmost lane", "It does not matter"),
                            "Turn left from the leftmost lane and right from the rightmost lane."),
            new Q(-1, "Şerit değiştirirken doğru sıralama hangisidir?",
                    o("Manevra – sinyal – ayna", "Ayna – sinyal – kontrol – manevra", "Sinyal – manevra – ayna", "Korna – manevra"), 1,
                    "Önce aynalar ve kör nokta kontrol edilir, sinyal verilir, tekrar kontrol edilip manevra yapılır.")
                    .en("What is the correct order when changing lanes?",
                            o("Manoeuvre – signal – mirror", "Mirror – signal – check – manoeuvre", "Signal – manoeuvre – mirror", "Horn – manoeuvre"),
                            "First check the mirrors and blind spot, signal, check again, then move."),
            new Q(-1, "Gece karşıdan araç gelirken hangi farlar kullanılmalıdır?",
                    o("Uzun huzmeli farlar", "Kısa huzmeli farlar", "Sis farları", "Farlar kapatılmalı"), 1,
                    "Karşıdan gelen sürücünün gözünü kamaştırmamak için uzun far kısa hüzmeye çevrilir.")
                    .en("Which lights should you use at night when a car is coming towards you?",
                            o("High beam", "Dipped beam", "Fog lights", "Lights off"),
                            "Dip your lights so you do not dazzle the oncoming driver."),
            new Q(-1, "Emniyet kemeri ile ilgili hangisi doğrudur?",
                    o("Sadece şehirler arası yolda takılır", "Sadece ön koltukta takılır", "Şehir içinde ve dışında, araç hareket etmeden önce takılmalıdır", "Kısa mesafede gerekmez"), 2,
                    "Emniyet kemeri, yerleşim yeri içinde ve dışında takılmak zorundadır.")
                    .en("Which statement about seat belts is correct?",
                            o("Only needed between cities", "Only needed in the front seats", "Must be worn in and out of town, before the car moves", "Not needed for short trips"),
                            "Seat belts are compulsory both inside and outside built-up areas."),
            new Q(-1, "Kesik çizgilerle ayrılmış şeritlerle ilgili hangisi doğrudur?",
                    o("Şerit değiştirmek yasaktır", "Güvenli olmak şartıyla şerit değiştirilebilir", "Sadece kamyonlar geçebilir", "Park yeri belirtir"), 1,
                    "Kesik çizgi, kurallara uyularak geçilebileceğini; devamlı çizgi ise geçilemeyeceğini gösterir.")
                    .en("Which is true about lanes separated by broken lines?",
                            o("Changing lanes is forbidden", "You may change lanes if it is safe", "Only lorries may cross", "They mark parking spaces"),
                            "A broken line may be crossed following the rules; a solid line may not."),
            new Q(SignArt.OKUL_GECIDI, "Şekildeki levhayı gören sürücü ne yapmalıdır?",
                    o("Hızını artırmalı", "Yavaşlamalı ve çocuklara karşı dikkatli olmalı", "Korna çalmalı", "Sola geçmeli"), 1,
                    "Okul geçidi levhası, çocukların yola çıkabileceği bölgeyi bildirir; yavaşlanır, dikkatli olunur.")
                    .en("What should a driver do on seeing this sign?",
                            o("Speed up", "Slow down and watch out for children", "Sound the horn", "Move to the left"),
                            "The school crossing sign warns that children may step into the road; slow down and take care."),
            new Q(SignArt.HEMZEMIN, "Bariyerli hemzemin geçitte bariyer kapanmaya başladıysa sürücü ne yapmalıdır?",
                    o("Hızlanarak geçmeli", "Durma çizgisinde durup tren geçip bariyer açılana kadar beklemeli", "Bariyerin altından geçmeli", "Korna çalarak geçmeli"), 1,
                    "Bariyer kapanırken veya ışıklı uyarı yanarken geçide girilmez; tren her zaman önceliklidir.")
                    .en("The barriers at a level crossing start to close. What should the driver do?",
                            o("Speed up and cross", "Stop at the line and wait until the train has passed and the barriers rise", "Drive under the barrier", "Cross sounding the horn"),
                            "Never enter while the barriers are closing or the lights flash; the train always has priority."),
            new Q(SignArt.KORNA_YASAK, "Şekildeki levha neyi bildirir?",
                    o("Sesli ikaz (korna) yasağı", "Hastane", "Gürültülü yol", "Müzik çalınabilir"), 0,
                    "Sesli ikaz yasağı, özellikle hastane ve okul çevrelerinde kullanılır.")
                    .en("What does this sign mean?",
                            o("No use of the horn", "Hospital", "Noisy road", "Music allowed"),
                            "The no-horn sign is used especially near hospitals and schools."),
            new Q(-1, "Işıklı kavşakta yeşil ışıkta sola dönecek sürücü kime yol vermelidir?",
                    o("Hiç kimseye", "Arkasındaki araçlara", "Karşı yönden düz gelen ve sağa dönen araçlara", "Sadece otobüslere"), 2,
                    "Sola dönen sürücü, karşı yönden gelen araçlara geçiş hakkı vermelidir.")
                    .en("Turning left on green at traffic lights, who must you give way to?",
                            o("Nobody", "Vehicles behind you", "Oncoming traffic going straight or turning right", "Only buses"),
                            "A driver turning left must give way to oncoming vehicles."),
            new Q(-1, "Kavşakta trafik görevlisi ile trafik ışığı farklı şey gösteriyorsa sürücü hangisine uyar?",
                    o("Trafik ışığına", "Trafik görevlisine", "Levhaya", "İstediğine"), 1,
                    "Sıralama: trafik görevlisinin işaretleri, ışıklı işaretler, levhalar ve yer işaretleri.")
                    .en("If a police officer and the traffic lights show different things, which do you obey?",
                            o("The traffic lights", "The police officer", "The sign", "Whichever you like"),
                            "Order: the officer's signals, then lights, then signs, then road markings."),
            new Q(-1, "Hususi otomobil sürücüleri için yasal alkol sınırı kaç promildir?",
                    o("0,00", "0,20", "0,50", "1,00"), 2,
                    "Hususi otomobil sürücüleri için sınır 0,50 promildir; ticari ve kamu hizmeti taşıtlarında alkollü araç kullanmak yasaktır.")
                    .en("What is the legal blood alcohol limit for private car drivers in Türkiye (per mille)?",
                            o("0.00", "0.20", "0.50", "1.00"),
                            "The limit for private car drivers is 0.50‰; driving commercial and public service vehicles after drinking is forbidden."),
            new Q(-1, "Duraklama ile park etme arasındaki fark nedir?",
                    o("Fark yoktur", "Duraklama; yolcu indirme-bindirme veya yükleme için kısa süreli beklemedir, park ise bunu aşan beklemedir", "Park sadece gece yapılır", "Duraklama sadece otoyolda yapılır"), 1,
                    "Duraklama kısa süreli bekleme; park etme, duraklama için gereken süreyi aşan beklemedir.")
                    .en("What is the difference between stopping and parking?",
                            o("There is none", "Stopping is a short wait to let passengers or goods on/off; parking is waiting longer than that", "Parking is only at night", "Stopping is only on motorways"),
                            "Stopping is a short wait; parking is waiting longer than needed for stopping."),
            new Q(-1, "Kırmızı ışık yanarken sağa dönüş ne zaman serbesttir?",
                    o("Her zaman", "Hiçbir koşulda", "Sadece ek levha veya yeşil ok sağa dönüşe izin veriyorsa", "Gece saatlerinde"), 2,
                    "Türkiye'de kırmızı ışıkta sağa dönüş genel olarak serbest değildir; izin veren işaret varsa yapılabilir.")
                    .en("When may you turn right on red?",
                            o("Always", "Never under any condition", "Only if an extra sign or a green arrow allows it", "At night"),
                            "In Türkiye turning right on red is not generally allowed; only if a sign or arrow permits it."),
            new Q(-1, "Öndeki aracı geçme (sollama) hangi taraftan yapılır?",
                    o("Sağdan", "Soldan", "Banketten", "Her iki taraftan"), 1,
                    "Sollama soldan yapılır; geçilen sürücü sağa yanaşarak kolaylık gösterir.")
                    .en("On which side do you overtake the vehicle in front?",
                            o("On the right", "On the left", "On the hard shoulder", "Either side"),
                            "Overtake on the left; the driver being overtaken keeps right to help."),
            new Q(-1, "Otomobil lastiklerinde diş derinliği en az kaç mm olmalıdır?",
                    o("0,5 mm", "1,0 mm", "1,6 mm", "5 mm"), 2,
                    "Lastik diş derinliği 1,6 mm'nin altına düşmemelidir; kışın daha derin diş güvenlik sağlar.")
                    .en("What is the minimum tread depth for car tyres?",
                            o("0.5 mm", "1.0 mm", "1.6 mm", "5 mm"),
                            "Tread depth must not fall below 1.6 mm; deeper tread is safer in winter."),
            new Q(-1, "Trafik kazası yerinde ilk yapılması gereken nedir?",
                    o("Yaralıları hemen taşımak", "Olay yerinin güvenliğini sağlamak ve 112'yi aramak", "Fotoğraf çekmek", "Araçları hemen çekmek"), 1,
                    "Önce olay yeri güvenliği (uyarı üçgeni, dörtlü), sonra 112 aranır ve ilk yardım uygulanır.")
                    .en("What should be done first at the scene of a road accident?",
                            o("Move the injured at once", "Make the scene safe and call 112", "Take photos", "Tow the cars away immediately"),
                            "First secure the scene (warning triangle, hazard lights), then call 112 (emergency) and give first aid."),
            new Q(-1, "Dönel kavşaktan çıkacak sürücü hangi yöne sinyal vermelidir?",
                    o("Sola", "Sağa", "Dörtlü yakmalı", "Sinyal gerekmez"), 1,
                    "Çıkış yapılacak yoldan önce sağa sinyal verilerek diğer sürücüler bilgilendirilir.")
                    .en("Which way should a driver signal when leaving a roundabout?",
                            o("Left", "Right", "Hazard lights", "No signal needed"),
                            "Signal right before your exit to inform other drivers."),
            new Q(-1, "Aydınlatılmış şehir içi yollarda uzun huzmeli far kullanımı için hangisi doğrudur?",
                    o("Zorunludur", "Kullanılmaz; kısa huzmeli far yeterlidir", "Sadece kavşaklarda kullanılır", "Yağmurda zorunludur"), 1,
                    "Aydınlatılmış yerleşim yeri yollarında uzun far kullanılmaz.")
                    .en("Which is true about high beams on lit town roads?",
                            o("They are compulsory", "Do not use them; dipped beams are enough", "Only at junctions", "Compulsory in rain"),
                            "High beams are not used on lit roads in built-up areas."),
            new Q(SignArt.GIRILMEZ, "Şekildeki levha neyi ifade eder?",
                    o("Park yasağı", "Girilmez (taşıt giremez)", "Durak", "Ana yol"), 1,
                    "Girilmez levhası tek yönlü yolun çıkışında bulunur; bu yöne taşıt girişi yasaktır.")
                    .en("What does this sign mean?",
                            o("No parking", "No entry (for vehicles)", "Bus stop", "Main road"),
                            "The no-entry sign is placed at the exit of a one-way street; vehicles may not enter."),
    };

    /** A2 motorcycle questions (licence class, protective gear, braking, cornering, visibility). */
    public static final Q[] MOTO = {
            new Q(-1, "A2 sınıfı sürücü belgesi hangi motosikletleri kullanma hakkı verir?",
                    o("Silindir hacmi 125 cm³'e kadar olanları", "Gücü 35 kW'ı ve güç/ağırlık oranı 0,2 kW/kg'ı geçmeyenleri", "Her güçteki motosikleti", "Yalnız motorlu bisikletleri"), 1,
                    "A2 sınıfı: gücü 35 kW'ı, güç/ağırlık oranı 0,2 kW/kg'ı geçmeyen motosikletler. 125 cm³'e kadar olanlar A1, sınırsız güç A sınıfıdır.")
                    .en("Which motorcycles may a class A2 licence holder ride?",
                            o("Up to 125 cc", "Up to 35 kW with a power-to-weight ratio of at most 0.2 kW/kg", "Motorcycles of any power", "Only mopeds"),
                            "Class A2: up to 35 kW and 0.2 kW/kg. Up to 125 cc is A1; unlimited power is class A."),
            new Q(-1, "A2 sınıfı sürücü belgesi alabilmek için en az kaç yaşını doldurmuş olmak gerekir?",
                    o("16", "17", "18", "24"), 2,
                    "A2 sınıfı için 18 yaşını doldurmuş olmak gerekir.")
                    .en("What is the minimum age for a class A2 licence in Türkiye?",
                            o("16", "17", "18", "24"), "You must be at least 18 for class A2."),
            new Q(-1, "Motosiklet sürücüsü ve yolcusu için koruma başlığı (kask) kullanımıyla ilgili hangisi doğrudur?",
                    o("Yalnız şehirlerarası yolda zorunludur", "Sürücü ve yolcu için zorunludur", "Yalnız sürücü için zorunludur", "Hız 50 km/s'i geçerse zorunludur"), 1,
                    "Karayolları Trafik Kanunu'na göre motosiklet sürücüsü ve yolcusu kask takmak zorundadır.")
                    .en("Which is true about helmets for motorcyclists in Türkiye?",
                            o("Only on intercity roads", "Compulsory for both rider and passenger", "Compulsory for the rider only", "Only above 50 km/h"),
                            "Turkish traffic law requires both the rider and the passenger to wear a helmet."),
            new Q(-1, "Kask için doğru olan hangisidir?",
                    o("Çene kayışı bağlanmadan da korur", "Standarda uygun olmalı, başa tam oturmalı ve çene kayışı bağlı olmalıdır", "Bir kez düşmüş kask her zaman kullanılabilir", "Büyük kask daha güvenlidir"), 1,
                    "Kask standarda uygun ve başa tam oturan ölçüde olmalı, çene kayışı mutlaka bağlanmalıdır. Darbe almış kask değiştirilmelidir.")
                    .en("Which is true about a helmet?",
                            o("It protects even with the chin strap undone", "It must be approved, fit snugly and have the chin strap fastened", "A helmet that has been dropped hard is always fine", "A larger helmet is safer"),
                            "An approved, snug-fitting helmet with the strap fastened; replace a helmet after an impact."),
            new Q(-1, "Kuru ve düz yolda motosikleti en kısa mesafede durdurmak için ne yapılmalıdır?",
                    o("Yalnız arka fren kullanılmalı", "Yalnız ön fren kullanılmalı", "Ön ve arka fren birlikte, ön fren daha kuvvetli kullanılmalı", "Debriyaj bırakılıp motor freni beklenmeli"), 2,
                    "Frenlemede ağırlık öne kayar; durma gücünün büyük kısmını ön fren sağlar. İki fren birlikte, kademeli olarak kullanılır.")
                    .en("How do you stop a motorcycle in the shortest distance on a dry, straight road?",
                            o("Rear brake only", "Front brake only", "Both brakes together, the front one harder", "Release the clutch and wait for engine braking"),
                            "Weight shifts forward under braking, so the front brake does most of the work. Use both brakes progressively."),
            new Q(-1, "Viraj içinde ani ve sert fren yapmak neden tehlikelidir?",
                    o("Motor stop eder", "Lastiğin yol tutuşu zaten yanal kuvvetle paylaşıldığı için kayma ve düşme riski artar", "Fren balataları ısınır", "Hiçbir sakıncası yoktur"), 1,
                    "Yatışta lastiğin tutunması virajı almak için kullanılır; sert fren kaymaya yol açabilir. Hız virajdan önce, düz giderken düşürülür.")
                    .en("Why is hard braking in the middle of a bend dangerous?",
                            o("The engine stalls", "The tyre's grip is already used for cornering, so it may slide and the bike can fall", "The brake pads get hot", "It is not dangerous"),
                            "Leaned over, the grip is used for turning; hard braking can make the tyre slide. Slow down before the bend, upright."),
            new Q(-1, "Virajda motosikletli bakışını nereye yöneltmelidir?",
                    o("Ön tekerleğin hemen önüne", "Virajın çıkışına, gitmek istediği yöne", "Göstergelere", "Yolun kenarındaki engellere"), 1,
                    "Motosiklet bakılan yöne gider. Bakış virajın çıkışına çevrilir; slalom ve sekiz çizmede de bakış bir sonraki noktaya verilir.")
                    .en("Where should a rider look in a bend?",
                            o("Just in front of the front wheel", "Through the bend towards the exit", "At the instruments", "At obstacles by the road"),
                            "The bike goes where you look: look through the bend (and at the next cone in the slalom)."),
            new Q(-1, "Kavşaklarda motosikletlilerin en sık karıştığı kaza türü hangisidir?",
                    o("Arkadan çarpma", "Karşıdan gelip sola dönen aracın motosikleti görmemesi", "Geri manevra", "Park hâlindeki araca çarpma"), 1,
                    "Motosiklet küçük olduğu için hızı ve mesafesi kolay tahmin edilemez. Kavşağa yaklaşırken yavaşlayın ve görünür olun.")
                    .en("Which crash is the most common for motorcyclists at junctions?",
                            o("Rear-end collisions", "An oncoming car turning left that does not see the motorcycle", "Reversing", "Hitting a parked car"),
                            "A small motorcycle is hard to judge. Slow down at junctions and make yourself visible."),
            new Q(-1, "Motosikletin görünürlüğünü artırmak için hangisi yapılır?",
                    o("Koyu renk kıyafet giyilir", "Kısa huzmeli far yakılır, açık renkli ve reflektörlü giysi tercih edilir", "Sürekli korna çalınır", "Büyük araçların kör noktasında gidilir"), 1,
                    "Gündüz de kısa farlar ve açık renkli, reflektörlü giysi motosikletin fark edilmesini kolaylaştırır. Kör noktalarda kalınmaz.")
                    .en("How can a rider be more visible?",
                            o("Wear dark clothes", "Use dipped headlights and bright, reflective clothing", "Sound the horn all the time", "Ride in the blind spot of large vehicles"),
                            "Dipped lights in daytime and bright reflective clothing help; stay out of blind spots."),
            new Q(-1, "Yağışlı havada motosiklet sürerken hangisi özellikle kaygandır?",
                    o("Kuru asfalt", "Yol çizgileri, rögar kapakları ve raylar", "Toprak yol kenarı", "Yeni asfalt değildir"), 1,
                    "Islak boya, metal kapak ve raylar çok kaygandır; bunların üzerinde fren yapılmaz ve yatılmaz. Hız düşürülür, takip mesafesi artırılır.")
                    .en("Riding in the rain, what is especially slippery?",
                            o("Dry asphalt", "Road markings, manhole covers and rails", "The verge", "Nothing"),
                            "Wet paint, metal covers and rails are very slippery: do not brake or lean on them."),
            new Q(-1, "Motosiklet sürerken hangisi uygun ayakkabıdır?",
                    o("Terlik", "Sandalet", "Bilekleri kapatan bot", "Topuklu ayakkabı"), 2,
                    "Sınava ve sürüşe bilekleri koruyan, kaymayan tabanlı botla çıkılır. Eldiven, mont, dizlik ve dirseklik de giyilir.")
                    .en("Which footwear is right for riding?",
                            o("Slippers", "Sandals", "Boots that cover the ankles", "High heels"),
                            "Ride (and take the test) in boots covering the ankles, with gloves, jacket and pads."),
            new Q(-1, "Kalkıştan önce yan sehpa için ne yapılmalıdır?",
                    o("Açık bırakılabilir", "Tamamen kaldırılmalıdır", "Yarı açık olmalıdır", "Yalnız yokuşta kaldırılır"), 1,
                    "Açık sehpa virajda yere değip düşmeye neden olur. Çoğu motosiklette sehpa açıkken vitese takınca motor durur.")
                    .en("What do you do with the side stand before moving off?",
                            o("It may stay down", "Fold it up completely", "Leave it half down", "Fold it only on hills"),
                            "A lowered stand can dig in on a bend; most bikes cut the engine if a gear is engaged with the stand down."),
            new Q(-1, "Motosikletlerde sinyal düğmesiyle ilgili hangisi doğrudur?",
                    o("Dönüşten sonra kendiliğinden kapanır", "Çoğunlukla kendiliğinden kapanmaz; manevradan sonra düğmeye basarak kapatılmalıdır", "Yalnız gece kullanılır", "Dönüşte sinyal gerekmez"), 1,
                    "Açık unutulan sinyal diğer sürücüleri yanıltır. Dönüş veya şerit değişiminden sonra düğmeye basarak sinyali kapatın.")
                    .en("Which is true about a motorcycle's indicator switch?",
                            o("It cancels itself after the turn", "It usually does not cancel itself; press it after the manoeuvre", "It is only used at night", "No signal is needed to turn"),
                            "A forgotten indicator misleads others: press the switch to cancel it after turning."),
            new Q(-1, "Saatte 60 km hızla giden bir motosiklet, öndeki araçla en az kaç metre mesafe bırakmalıdır?",
                    o("10 m", "20 m", "30 m", "60 m"), 2,
                    "Yönetmeliğe göre takip mesafesi en az hızın km/s cinsinden değerinin yarısı kadar metredir: 60 km/s için 30 m.")
                    .en("At 60 km/h, what is the minimum gap to the vehicle in front?",
                            o("10 m", "20 m", "30 m", "60 m"),
                            "The Turkish rule: at least half the speed (km/h) in metres, so 30 m at 60 km/h."),
            new Q(-1, "Arka tekerlek frenlemede kilitlenip kaymaya başlarsa (ABS yoksa) ne yapılmalıdır?",
                    o("Arka frene daha çok basılmalı", "Arka fren hafifçe bırakılıp kontrollü olarak yeniden uygulanmalı", "Debriyaj bırakılmalı", "Gidon sert çevrilmeli"), 1,
                    "Kilitlenen tekerlek yönlendirme ve tutunmayı kaybeder. Fren gevşetilip tekerleğin dönmesi sağlanır, sonra kademeli fren yapılır.")
                    .en("If the rear wheel locks and slides (no ABS), what should you do?",
                            o("Press the rear brake harder", "Ease off the rear brake and reapply it progressively", "Release the clutch", "Turn the handlebar sharply"),
                            "A locked wheel loses grip; let it turn again, then brake progressively."),
            new Q(-1, "Motosiklette yolcu taşımayla ilgili hangisi doğrudur?",
                    o("Yolcu, sürücünün önüne oturabilir", "Tescil belgesinde belirtilenden fazla kişi taşınamaz; yolcu da kask takar", "Yolcu kask takmayabilir", "Çocuk yolcu ayakta durabilir"), 1,
                    "Motosiklette tescilde belirtilen sayıdan fazla kişi taşınmaz. Yolcu sürücünün arkasında, ayakları basamaklarda oturur ve kask takar.")
                    .en("Which is true about carrying a passenger?",
                            o("The passenger may sit in front of the rider", "No more people than registered; the passenger wears a helmet too", "The passenger needs no helmet", "A child may stand"),
                            "Carry no more than registered; the passenger sits behind the rider on the footrests and wears a helmet."),
            new Q(-1, "Hangisi otoyola giremez?",
                    o("A2 sınıfı motosiklet", "Otomobil", "Motorlu bisiklet", "Otobüs"), 2,
                    "Motorlu bisikletler (mopedler) otoyola giremez; motosikletler otoyolda hız sınırına ve şerit kurallarına uyarak gidebilir.")
                    .en("Which vehicle may not use a motorway in Türkiye?",
                            o("An A2 motorcycle", "A car", "A moped", "A bus"),
                            "Mopeds may not use motorways; motorcycles may, keeping to the limits and lane rules."),
            new Q(-1, "Pist sınavında slalom ve sekiz çizerken ayağı yere koymak nasıl değerlendirilir?",
                    o("Önemsizdir", "Dengenin kaybedildiğini gösterir ve manevra başarısız sayılır", "Puanı artırır", "Yalnız ilk denemede serbesttir"), 1,
                    "Düşük hız manevralarında ayağı yere koymak, koniye çarpmak veya çizgi dışına çıkmak hatadır; pist bölümünü geçemeyen aday trafiğe çıkamaz.")
                    .en("In the course test, what does putting a foot down in the slalom or figure of eight mean?",
                            o("Nothing", "You lost balance: the manoeuvre fails", "Extra points", "It is allowed on the first try"),
                            "A foot down, a cone hit or leaving the lines is a fault; failing the course means no road test."),
    };
}
