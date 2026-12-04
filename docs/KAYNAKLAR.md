# Direksiyon Sınavı Simülatörü – Veri Kaynakları ve Kural Dayanakları

Bu belge, simülatördeki **kuralların, hız sınırlarının, levhaların, senaryoların ve soruların** nereden
alındığını / alınacağını ve kodda nerede kullanıldığını anlatır. Tüm senaryolar **yalnızca Türkiye**
mevzuatına göre kurgulanmıştır.

> ⚠️ Mevzuat sık değişir. Aşağıdaki değerler 2026 itibarıyla derlenmiştir; yayına çıkmadan önce
> **Resmî Gazete / mevzuat.gov.tr** üzerindeki güncel metinle karşılaştırın. "Doğrula" işaretli
> maddeler özellikle kontrol edilmelidir.

---

## 1. Resmî mevzuat (kural motorunun dayanağı)

| Kaynak | Nereden | Simülatörde ne için |
|---|---|---|
| **2918 sayılı Karayolları Trafik Kanunu (KTK)** | mevzuat.gov.tr → MevzuatNo=2918 | Kural metinleri ve madde numaraları (`engine/Rule.java` → `ref` alanı) |
| **Karayolları Trafik Yönetmeliği (KTY)** | mevzuat.gov.tr → MevzuatNo=4685 (Yönetmelik) | Hız tablosu (Md. 100), dönel kavşak, sinyal/şerit kuralları |
| **MEB Özel Motorlu Taşıt Sürücüleri Kursu Yönetmeliği – EK-4** | mevzuat.gov.tr, Resmî Gazete (son değişiklik 9 Temmuz 2024) | Direksiyon sınavı değerlendirme formu: kırmızı / sarı / mavi hata grupları, 70 puan geçme notu |
| **MEB MTSK Sınav Kılavuzu, e-Sınav** | odsgm.meb.gov.tr, il MEM sitelerindeki kılavuz PDF'leri | Sınav akışı (araca hazırlık → trafikte sürüş → park) |
| **Trafik İşaretleri Hakkında Yönetmelik** | KGM sitesi (TrafikIsaretYonetmelik.pdf) | Levha şekil/renk/anlamları, yer işaretleri (devamlı/kesik çizgi, durma çizgisi, yaya geçidi) |
| **KGM Trafik İşaretleri El Kitabı / Karayolu Trafik İşaretleme Standartları** | kgm.gov.tr → Trafik → İşaretler El Kitabı | Levha ölçüleri, yerleştirme mesafeleri, T / TT / B kodları |

### 1.1 Kanun maddeleri ↔ simülatör kuralları

| Kural (kodda) | Dayanak | Not |
|---|---|---|
| Kırmızı ışık, DUR levhası, levhalara uyma | KTK Md. 47 | Kırmızı+sarı birlikte = "hazırlan", geçilmez |
| Hız sınırı | KTK Md. 51, KTY Md. 100 | Levha > yönetmelik tablosu |
| Hızı koşullara uydurma, dönüşte yavaşlama | KTK Md. 52 | Dönüşte 32 km/s üstü sarı hata (eğitsel eşik) |
| Dönüş kuralları, sinyal | KTK Md. 53 | Sağa dönüş en sağ, sola dönüş en sol şeritten |
| Şerit izleme/değiştirme, takip mesafesi | KTK Md. 56 | "Hızın yarısı kadar metre" eğitsel kural |
| Kavşaklarda geçiş hakkı | KTK Md. 57, KTY Md. 57 | Kontrolsüz kavşak: sağdan gelen; dönel kavşak: içerideki araç |
| Duraklama / park yasakları | KTK Md. 60–61 | Kavşak ve yaya geçidine 5 m, durağa 15 m (**doğrula**) |
| Işıkların kullanılması | KTK Md. 64 | Gece kısa far, karşıdan araç gelirken uzun far yasak |
| Demiryolu geçitleri | KTK Md. 72 | Bariyer kapanırken/ışık yanarken geçilmez (**madde no. doğrula**) |
| Yayalara karşı yükümlülük | KTK Md. 74 | Geçitteki yayaya yol ver |
| Emniyet kemeri | KTK Md. 78 | |
| Geçiş üstünlüğü (ambulans vb.) | KTK geçiş üstünlüğü hükümleri | Madde numarası koda yazılmadı (**doğrula**) |

### 1.2 Hız sınırları (otomobil, KTY Md. 100 tablosu)

| Yol tipi | Azami hız | Kodda |
|---|---|---|
| Yerleşim yeri içi | **50 km/s** | sokaklar (`RoadNetwork` → `limit = 50`) |
| Yerleşim yeri dışı, iki şeritli | 90 km/s | (parkurda yok, teori sorusunda var) |
| Bölünmüş yol | 110 km/s | teori sorusu |
| Otoyol | 120 km/s (yönetmelik); KGM levhayla 130/140 uygulayabilir | teori sorusu |
| Levhayla düşürülmüş (okul, yaşam sokağı) | 30 km/s | okul ve hastane bölgesi, 4. sıra sokaklar |
| Levhayla yükseltilmiş şehir içi bulvar | 70 km/s | bulvarlar (orta refüjlü) |

> Kaynak taramasında otoyol değeri için çelişkili yayınlar görüldü (120 / 130 / 140). Yönetmelik
> tablosu esas, levha her zaman önceliklidir. **Güncel tabloyu doğrulayın.**

### 1.3 Direksiyon sınavı değerlendirme formu (EK-4)

Formda davranışlar üç renk grubundadır. Simülatördeki karşılığı (`Rule.Sev`):

| Grup | Etkisi (eğitsel model) | Örnek kurallar (kodda) |
|---|---|---|
| **Kırmızı** | Sınav anında biter | Kırmızı ışık, DUR'da tam durmama, geçiş hakkı ihlali, yayaya yol vermeme, dönüşte sinyal vermeme, çarpışma |
| **Sarı** | İki tanesi başarısızlık | Hız aşımı, kemer, el freni çekili hareket, motor stop, şerit değiştirirken sinyal yok |
| **Mavi** | Puan düşer | Ayna kontrolü, sinyal açık unutma, geç sinyal, gereksiz korna |

Puanlama: 100'den başlar; kırmızı −30, sarı −10, mavi −4. **70 ve üzeri** başarılı (yönetmelikteki geçme notu).

> Hangi davranışın hangi renkte olduğu bazı haber sitelerinde farklı aktarılıyor. Resmî EK-4 formunu
> Resmî Gazete'den indirip `Rule.java` içindeki `Sev` değerlerini birebir eşleyin (**doğrula**).

---

## 2. Gerçek yol verisi: OpenStreetMap / Overpass API

Simülatördeki şehir şu an **prosedürel** (5×5 kavşaklı eğitim parkuru). Gerçek bir sınav güzergâhını
(ör. bir ilçedeki MEB sınav alanı) aktarmak için OpenStreetMap kullanılabilir.

**Kullanılacak etiketler**

| OSM etiketi | Simülatördeki karşılığı |
|---|---|
| `highway=primary/secondary/tertiary/residential` | `Segment` (yol sınıfı) |
| `lanes`, `lanes:forward` | `Segment.lanes` |
| `maxspeed` | `Segment.limit` |
| `oneway=yes` | tek yön (ileride eklenebilir) |
| `highway=traffic_signals` | `Control.SIGNAL` |
| `highway=stop` / `highway=give_way` | `Control.STOP` / `Control.YIELD` |
| `junction=roundabout` | `Control.ROUNDABOUT` |
| `highway=crossing`, `crossing=zebra/traffic_signals` | `Crosswalk` |
| `railway=level_crossing`, `crossing:barrier=*` | `LevelCrossing` |
| `amenity=school`, `amenity=hospital` | okul / hastane bölgesi |
| `highway=bus_stop`, `amenity=parking` | durak, park alanı |

**Örnek Overpass sorgusu** (overpass-turbo.eu'da çalıştırın, kutuyu sınav alanına göre değiştirin):

```
[out:json][timeout:60];
(
  way["highway"~"primary|secondary|tertiary|residential|unclassified"](38.38,27.15,38.40,27.18);
  node["highway"~"traffic_signals|stop|give_way|crossing"](38.38,27.15,38.40,27.18);
  node["railway"="level_crossing"](38.38,27.15,38.40,27.18);
  way["junction"="roundabout"](38.38,27.15,38.40,27.18);
);
out body; >; out skel qt;
```

**Dönüştürme adımları:** (1) JSON'daki node koordinatlarını yerel metreye çevirin (enlem/boylam →
x/y), (2) yollardaki ortak node'ları kavşak (`Node`) yapın, (3) iki kavşak arası her yolu `Segment`
yapın, (4) node etiketlerinden kavşak kontrol tipini atayın, (5) `RoadNetwork` yerine bu veriyle
şerit ve bağlantı yollarını (`buildLanes`, `buildConnectors`) üretin.

**Lisans:** OSM verisi **ODbL** lisanslıdır. Uygulamada "© OpenStreetMap katkıcıları" atfı
zorunludur (Hakkında ekranında yer alıyor).

## 3. Sokak fotoğrafları: Mapillary / KartaView

Levhaların gerçekte nerede, hangi yükseklikte ve yoldan ne kadar içeride durduğunu görmek için
referans alınır. Görüntüler **CC BY-SA** lisanslıdır; uygulamaya doğrudan konmamalı, yalnızca
yerleştirme kararları için kullanılmalıdır. (Simülatörde levhalar yol kenarından ~1,3 m içeride,
2,2 m yükseklikte ve kavşağa ~9 m mesafede; uyarı levhaları ~55 m önce.)

## 4. Sorular ve senaryolar (MEB e-Sınav)

- Çıkmış e-sınav soruları MEB ve il müdürlüklerinin sitelerinde yayımlanır (odsgm.meb.gov.tr).
- Simülatördeki 33 soru (`engine/Questions.java`) bu sorulardan **kopyalanmadı**; aynı konuları
  kanun ve yönetmeliğe dayanarak **özgün ifadelerle** yazıldı (telif riski olmaması için).
- Sorulardaki "kim önce geçer?", takip mesafesi, levha okuma gibi konular sürüşte **anlık
  senaryolara** dönüştürüldü: kontrolsüz kavşakta sağdan gelen araç, dönel kavşakta içerideki araç,
  YOL VER levhasında ana yoldan gelen araç, ambulans, hemzemin geçitte tren, okul önünde çocuk.

## 5. Simülatöre eklenen gerçekçilik detayları

- **Araca hazırlık**: koltuk, ayna, kemer, motoru P/N'de çalıştırma, el freni, vites, sola sinyal, ayna/omuz kontrolü.
- **Sınav görevlisi talimatları** (sesli): "İleriden sağa dönün", "Dönel kavşaktan ikinci çıkıştan çıkın"; talimata uymamak mavi hata.
- **Türk trafik ışığı döngüsü**: kırmızı → kırmızı+sarı → yeşil → sarı.
- **Kendiliğinden kapanan sinyal**, şerit değişiminden sonra açık kalan sinyal uyarısı.
- **Devamlı çizgi**: kavşağa son ~30 m'de şerit değiştirmek hata.
- **Dikiz aynası görüntüsü** ve ayna kontrolü tuşu.
- **Manuel vites**: debriyajsız durunca / yüksek viteste kalkınca motor stop eder (MEB formundaki "aracı stop ettirme").
- **Park**: işaretli park cebi, durak (15 m) ve yaya geçidi (5 m) yasak bölgeleri; el freni + P + motor kapatma.
- **Gece**: far zorunluluğu, karşıdan araç gelirken uzun far hatası, sokak lambası ışık havuzları.
- **Hastane bölgesi**: korna yasağı. **Okul bölgesi**: 30 km/s, "OKUL" yer yazısı, çocuk yayalar.
- **Hemzemin geçit**: bariyer, yanıp sönen ışıklar, zil sesi, tren.
- **Ambulans**: siren sesi, sağa geçip yol verme.
- **Doğru davranışları övme** (ders modunda), hataları **sesli ve açıklamalı** anlatma, kanun maddesiyle rapor.

## 6. Yayından önce doğrulanacaklar (kontrol listesi)

- [ ] EK-4 formundaki hata renklerini resmî metinle eşleştir (`Rule.java`).
- [ ] KTK madde numaralarını (özellikle 60–61, 72, geçiş üstünlüğü) güncel metinle kontrol et.
- [ ] Hız tablosunu (KTY Md. 100) son değişikliklerle kontrol et; otoyol 120/130/140 ifadesini güncelle.
- [ ] Park yasağı mesafelerini (5 m / 15 m) güncel KTK Md. 61 ile kontrol et.
- [ ] Mağaza tabelalarındaki marka adları (Migros, BİM, A101, ŞOK, PTT, Ziraat Bankası, Simit Sarayı,
      Turkcell): marka sahiplerinin izni olmadan ticari bir uygulamada kullanmak Google Play'in fikrî
      mülkiyet politikası açısından risklidir. Gerekirse `render/Textures.java` → `SHOPS` dizisini
      genel adlarla değiştirin.
