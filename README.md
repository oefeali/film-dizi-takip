# Seans

**İzlediğin ve izleyeceğin film ve dizilerin günlüğü.** Kaldığın bölümü, puanını, notunu ve izleme tarihini tutar; dizide sıradaki bölümü söyler; yapımları katalogdan tek tıkla ekler.

![Seans ana sayfa](docs/ekran-goruntuleri/ana-sayfa.jpg)

| | |
| --- | --- |
| ![Dizi sayfası](docs/ekran-goruntuleri/dizi.jpg) | ![İstatistikler](docs/ekran-goruntuleri/istatistikler.jpg) |
| ![Kütüphane](docs/ekran-goruntuleri/kutuphane.jpg) | ![Türler](docs/ekran-goruntuleri/turler.jpg) |

<sub>Ekran görüntülerinde film afişleri telif nedeniyle gösterilmemiştir; uygulamanın afişsiz yapımlar için kullandığı tipografik karolar görünür. Uygulamada afişler kaynaklarından bağlantıyla yüklenir.</sub>

## Özellikler

- **Kütüphane:** afiş ya da liste görünümü; biçim, durum, tür, platform ve favoriye göre süzme; Türkçe karakter duyarsız arama.
- **Yapım sayfası:** künye, kişisel kayıt (durum, 1–10 puan, izleme tarihi, not), dizide **sıradaki bölüm** ve **sezon haritası**.
- **Katalogdan doldur:** diziler [TVmaze](https://www.tvmaze.com), filmler [Wikipedia](https://www.wikipedia.org)/[Wikidata](https://www.wikidata.org); afiş, künye ve sezonlar forma gelir.
- **Hızlı eylemler ve Geri al:** tek dokunuşla durum değişikliği; yanlışsa *Geri al* ya da Ctrl/⌘+Z. Silinen yapım 7 gün boyunca geri getirilebilir.
- **Arama paleti** (Ctrl/⌘+K), **"Bu akşam ne izlesem?"** önerisi, **istatistikler**.
- JavaScript kapalıyken de çalışan sayfalar; klavye ve ekran okuyucu desteği; iki temada ölçülmüş WCAG AA kontrastı.

## Hızlı başlangıç

Gereksinim: Java 17 ya da üstü.

```bash
git clone https://github.com/oefeali/film-dizi-takip.git
cd film-dizi-takip
./mvnw spring-boot:run
```

Windows'ta `mvnw.cmd spring-boot:run`. Ardından <http://127.0.0.1:8080>. İlk açılışta örnek veri (8 tür, 100 yapım) yüklenir; veriler `./data` klasöründe saklanır.

Docker ile:

```bash
docker build -t seans .
docker run -d -p 127.0.0.1:8080:8080 -v seans-data:/data seans
```

Ayrıntılar, yapılandırma, yedekleme ve sürüm 1.0.0'dan yükseltme: [docs/05-dagitim-ve-isletim.md](docs/05-dagitim-ve-isletim.md).

## Test

```bash
./mvnw verify                              # 111 birim + entegrasyon testi, kapsam kapısı (%80)
cd e2e && npm ci && npx playwright test    # 33 uçtan uca senaryo (masaüstü + telefon)
```

Son sonuçlar: [docs/04-test-plani-ve-raporu.md](docs/04-test-plani-ve-raporu.md).

## Teknoloji

Java 17 · Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator) · Thymeleaf 3.1 · Hibernate 7 · H2 · Flyway · springdoc-openapi · derleme adımsız vanilla JS ve token tabanlı CSS · JUnit 5, MockMvc, Playwright.

## Belgeler

| Belge | İçerik |
| --- | --- |
| [Proje planı](docs/01-proje-plani.md) | Yaşam döngüsü, iş paketleri, riskler, "bitti" tanımı, yedek liste |
| [Gereksinimler](docs/02-gereksinimler.md) | Kullanıcı hikâyeleri, işlevsel / işlevsel olmayan gereksinimler, izlenebilirlik |
| [Mimari](docs/03-mimari.md) | Bağlam, bileşenler, veri modeli, akışlar, güvenlik |
| [Karar kayıtları (ADR)](docs/adr/README.md) | Önemli mimari kararlar ve gerekçeleri |
| [Tasarım sistemi](design.md) | Token'lar, tipografi, bileşenler, ölçülmüş kontrast |
| [Test planı ve raporu](docs/04-test-plani-ve-raporu.md) | Strateji, sonuçlar, kapsam, bulunan hatalar |
| [Dağıtım ve işletim](docs/05-dagitim-ve-isletim.md) | Çalıştırma, yapılandırma, izleme, yedekleme, sorun giderme |
| [Kullanıcı kılavuzu](docs/06-kullanici-kilavuzu.md) | Uygulamanın kullanımı |
| [İncelemeler](docs/incelemeler/durum.md) | Bağımsız incelemeler ve bulguların kapanış durumu |
| [Katkı rehberi](CONTRIBUTING.md) · [Değişiklik günlüğü](CHANGELOG.md) | |

## Lisans

Kaynak kod [MIT Lisansı](LICENSE) ile dağıtılır. © 2026 Efe Ali Ocaklı.

Dizi verileri TVmaze'den ([CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/)), film verileri Wikipedia ve Wikidata'dan çalışma anında alınır; depoda bu kaynaklardan yalnızca olgusal veriler (yıl, sezon ve bölüm sayıları, kimlikler) ve görsel **bağlantıları** bulunur. Afiş ve sahne görselleri kaynaklarındaki hak sahiplerine aittir; depoda kopyaları yoktur. Fraunces ve Geist yazı tipleri SIL Open Font License 1.1 ile dağıtılır (`src/main/resources/static/fonts/OFL-*.txt`).

## Emeği geçenler

- **Efe Ali Ocaklı:** proje sahibi; ilk sürüm (1.0.0, Java dersi projesi)
- Sürüm 2.0.0'daki yeniden tasarım, test ve belgeler: bkz. [CHANGELOG](CHANGELOG.md) ve commit geçmişi
