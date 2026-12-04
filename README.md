# Direksiyon Sınavı Simülatörü (Android)

Türkiye trafik kurallarını öğreten, MEB direksiyon sınavı mantığıyla hataları anında **sesli ve
açıklamalı** söyleyen 3D eğitim simülatörü. Maximasoft tarafından eğitim amaçlı geliştirilmiştir.

- **Kolay sürüş**: araç şeridini kendisi takip eder; öğrenci hız, sinyal, şerit, ayna, far, vites ve geçiş hakkına odaklanır.
- **14 ders**, **3 sınav parkuru**, serbest sürüş, **33 teori sorusu**, levha rehberi.
- **40+ kural** (kırmızı / sarı / mavi hata, puan, kanun maddesi) – `engine/Rule.java`.
- **Sesli eğitmen** (Türkçe TTS): eğitmen karakteri, yöresel ağız, ses, ton ve hız seçimi.
- **Araç seçimi**: hatchback, sedan, SUV, hafif ticari, elektrikli; manuel/otomatik vites; 8 renk.
- **Grafik**: OpenGL ES 2.0, prosedürel Türk şehri, 3D kokpit, dikiz aynası, gece modu.
- **Reklam**: menülerde banner, sürüş sonrası sıklık sınırlı geçiş reklamı, ödüllü reklamla araç/renk kilidi. Sürüş sırasında reklam yok.

Veri kaynakları ve kural dayanakları: [docs/KAYNAKLAR.md](docs/KAYNAKLAR.md)

## Derleme

```
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew assembleDebug
.\gradlew testDebugUnitTest   # kural motoru testleri (kurallara uyan sürücü tüm dersleri bitirmeli)
```

Release için `keystore.properties` (git'e eklenmez) ve gerçek AdMob kimlikleri gerekir:
`-PADMOB_APP_ID=... -PADMOB_BANNER=... -PADMOB_INTERSTITIAL=... -PADMOB_REWARDED=...`
(release varsayılanı gerçek kimliklerdir; debug her zaman Google test kimliklerini kullanır).

## Kod yapısı

| Paket | İçerik |
|---|---|
| `engine` | Yol ağı, ışıklar, trafik yapay zekâsı, yayalar, tren, geçiş hakkı, kural motoru, dersler, sorular |
| `render` | OpenGL çizim, şehir üretimi, araç modelleri, kokpit, Türk levhaları |
| `audio` | Motor/sinyal/korna/siren sentezi, Türkçe sesli eğitmen |
| `ui` | Gösterge paneli, simgeler, pedallar, vites kolu, kayan yazı |
