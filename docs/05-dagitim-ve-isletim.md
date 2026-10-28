# 05 · Dağıtım ve işletim kılavuzu (runbook)

| | |
| --- | --- |
| **Sürüm** | 2.0.0 |
| **Son güncelleme** | 14.10.2026 |

## 1. Gereksinimler

| Bileşen | Sürüm | Not |
| --- | --- | --- |
| Java | 17 veya üstü | Yalnızca JRE yeterlidir (paketlenmiş jar ile) |
| Maven | gerekmez | Proje Maven Wrapper (`mvnw`, Maven 3.10) ile gelir |
| Node.js | 22+ | Yalnızca E2E testleri için |
| Docker | isteğe bağlı | İmaj CI'da derlenip duman testinden geçer |

## 2. Çalıştırma

```bash
./mvnw spring-boot:run
```

Windows'ta `mvnw.cmd spring-boot:run`. Uygulama <http://127.0.0.1:8080> adresinde açılır. İlk açılışta veritabanı boşsa örnek veri (8 tür, 100 yapım) yüklenir.

**Paketleyip çalıştırma:**

```bash
./mvnw -DskipTests package
java -jar target/film-dizi-takip-2.0.0.jar
```

**Geliştirme profili** (şablon ve CSS değişiklikleri yeniden başlatmadan görünür, H2 konsolu `/h2-console` açık, ayrıntılı günlük):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Başlatıcılar:** Windows'ta `baslat.bat` dosyasına çift tıklamak, Linux/macOS'ta `./baslat.sh` gerekirse jar'ı derler, uygulamayı başlatır ve
tarayıcıyı açar. `make help` sık kullanılan komutları listeler.

**Docker:**

```bash
docker compose up --build                    # ya da:
docker build -t seans:2.0.0 .
docker run -d --name seans -p 127.0.0.1:8080:8080 -v seans-data:/data seans:2.0.0
```

> Bu imaj geliştirme makinesinde Docker kurulu olmadığı için yerelde denenmemiştir; CI'da (`.github/workflows/ci.yml`, "docker" işi) derlenir ve `/actuator/health/readiness` duman testinden geçer.

## 3. Yapılandırma

Tüm ayarlar ortam değişkeniyle ya da `--anahtar=değer` komut satırı argümanıyla değiştirilebilir.

| Ortam değişkeni / özellik | Varsayılan | Açıklama |
| --- | --- | --- |
| `PORT` | `8080` | HTTP portu |
| `SEANS_ADDRESS` | `127.0.0.1` | Dinlenen adres. **Ağa açmak için** `0.0.0.0` (bkz. §6) |
| `SEANS_DATA_DIR` | `./data` | H2 veritabanı klasörü (`filmdb.mv.db`) |
| `SEANS_DB_PASSWORD` | boş | Veritabanı parolası (yeni veritabanında ayarlanır) |
| `seans.seed.enabled` | `true` | Boş veritabanına örnek veri yükle |
| `seans.trash.retention` | `7d` | Silinen yapımların çöp kutusunda kalma süresi |
| `seans.trash.purge-cron` | `0 30 3 * * *` | Kalıcı silme görevinin zamanı (her gece 03.30) |
| `seans.catalog.enabled` | `true` | Katalogdan ekleme (TVmaze, Wikipedia). Çevrimdışı kullanımda `false` |
| `seans.catalog.connect-timeout` / `read-timeout` | `3s` / `6s` | Katalog istek zaman aşımları |

Profiller: `dev` (geliştirme), `e2e` (bellek içi veritabanı, katalog kapalı: uçtan uca testler), `test` (entegrasyon testleri).

## 4. İzleme

| Adres | İçerik |
| --- | --- |
| `/actuator/health` | Genel durum (`UP`/`DOWN`) |
| `/actuator/health/liveness`, `/actuator/health/readiness` | Orkestratör sondaları |
| `/actuator/info` | Sürüm, derleme zamanı, Java sürümü |
| `/swagger-ui.html` | JSON API belgesi (OpenAPI 3) |

Günlükler standart çıktıya yazılır. Uyarı düzeyindeki önemli olaylar: reddedilen çapraz köken istekleri (`WebSecurityFilter`), katalog erişim hataları (`CatalogService`), çöp kutusu temizliği (`TrashPurger`).

## 5. Yedekleme ve geri yükleme

Tüm veri tek bir dosyadadır: `${SEANS_DATA_DIR}/filmdb.mv.db`.

1. Uygulamayı durdurun (H2 dosya kilidi; çalışırken kopyalanan dosya tutarsız olabilir).
2. `data/` klasörünü kopyalayın.
3. Geri yüklemek için klasörü yerine koyup uygulamayı başlatın. Eski sürümden alınmış bir yedek ise Flyway gerekli göçleri kendiliğinden uygular.

## 6. Ağa açma (dikkat)

Uygulamada kullanıcı girişi yoktur: adrese ulaşabilen herkes kütüphaneyi değiştirebilir. Bu yüzden varsayılan olarak yalnızca bu bilgisayardan erişilebilir. Ev ağındaki bir telefondan kullanmak gerekiyorsa:

- `SEANS_ADDRESS=0.0.0.0` ile başlatın, **yalnızca güvenilir bir yerel ağda**;
- İnternete açmayın. Açılacaksa önüne kimlik doğrulama yapan bir ters vekil (reverse proxy) ve HTTPS koyun.

### 6.1 İnternette sürekli açık sunucu: Oracle Cloud Always Free

`deploy/` klasörü tam olarak bunu kurar: önde **Caddy** (Let's Encrypt ile HTTPS, site genelinde parola), arkada uygulama, verileri kalıcı
bir Docker biriminde. Uyutma ve soğuk açılış yoktur. Herhangi bir Ubuntu sunucusunda çalışır; aşağıdaki adımlar Oracle içindir.

**Neden Oracle?** Ücretsiz planı sürekli açık bir sanal makine verir: Ampere A1 (ARM), **2 OCPU ve 12 GB bellek** (Haziran 2026'dan beri;
eski rehberlerdeki 4 OCPU / 24 GB artık geçerli değil). Render'ın ücretsiz planı ise 15 dakika boşta kalınca uygulamayı uyutur
(ilk açılış ~1 dakika), 0,1 işlemci verir ve diski kalıcı değildir (yeniden başlatmada veriler sıfırlanır). Ölçüm: uygulama tek çekirdek ve
384 MB'ta 6 sn'de açılıyor, sayfalar ısınınca 15–90 ms'de geliyor; yavaşlık uygulamadan değil, sunucudan kaynaklanıyordu.

1. **Hesap:** <https://signup.cloud.oracle.com> adresinden ücretsiz hesap açın (kart yalnızca doğrulama içindir). **Ana bölge** olarak
   Türkiye'ye yakın bir bölge seçin (ör. *Germany Central (Frankfurt)*); ücretsiz makineler yalnızca ana bölgede açılabilir ve bölge sonradan değişmez.
2. **Makine:** *Compute → Instances → Create instance*: imaj **Canonical Ubuntu 24.04**, şekil **VM.Standard.A1.Flex**, 2 OCPU, 12 GB.
   *Add SSH keys → Generate a key pair* ile **özel anahtarı indirin** (ör. `ssh-key.key`). "Out of capacity" hatası alırsanız birkaç
   saat sonra tekrar deneyin ya da başka bir *availability domain* seçin.
3. **Portlar:** makinenin *Virtual cloud network → Security Lists → Default* listesine iki giriş kuralı ekleyin:
   kaynak `0.0.0.0/0`, TCP, hedef port **80** ve **443**. (Sunucu içindeki güvenlik duvarını `kurulum.sh` açar.)
4. **Yayınla:** kendi bilgisayarınızda, depo klasöründe (Windows'ta *Git Bash*):

   ```bash
   deploy/yayinla.sh ubuntu@SUNUCU_IP -i ~/Downloads/ssh-key.key
   ```

   İlk seferde alan adı (Enter = ücretsiz `IP.sslip.io` adresi), kullanıcı adı ve parola sorulur. Birkaç dakika sonra adres yazdırılır;
   tarayıcı kullanıcı adı ve parolayı bir kez sorar. **Güncellemek için aynı komut** yeterlidir (son commit'i gönderir, yeniden derler).
5. Yeni adres çalışınca Render panelinden eski servisi silin.

**Bilinmesi gerekenler**

- **Boşta makine geri alımı:** Oracle, 7 gün boyunca işlemci, ağ ve (A1'de) bellek kullanımı %20'nin altında kalan ücretsiz makineleri geri
  alabileceğini belirtir; bu küçük uygulama o eşiğin altında kalır. Riski kaldırmanın resmi yolu hesabı *Pay As You Go*'ya yükseltmektir:
  ücretsiz kota aynı kalır, aşılmadıkça ücret çıkmaz. Yükseltmeden önce faturalandırma sayfasından kotanızı kontrol edin.
- **Yedek:** `ssh -i ssh-key.key ubuntu@SUNUCU_IP 'sudo docker run --rm -v seans-data:/d -v "$HOME":/y alpine tar -czf /y/seans-yedek.tgz -C /d .'`
  ardından `scp` ile indirin. Uygulama çalışırken alınan kopya için §5'teki uyarı geçerlidir.
- **Parolayı değiştirmek:** sunucuda `~/seans/deploy/.env` dosyasını silip yeniden yayınlayın.
- Oracle'a erişilemezse aynı paket Google Cloud'un ücretsiz *e2-micro* makinesinde de çalışır (yalnızca ABD bölgeleri, 1 GB bellek, daha yavaş).

## 7. Yükseltme

| Kaynak sürüm | Adım |
| --- | --- |
| 1.0.0 (ders projesi) | `data/` klasörünü yedekleyin, 2.0.0'ı aynı `SEANS_DATA_DIR` ile başlatın. Flyway veritabanını sürüm 1'de taban çizgisi sayar ve V2–V4'ü uygular: platform adları güncellenir (Amazon Prime → Prime Video, BluTV → HBO Max), yeni sütunlar eklenir, `http://` afişler `https://` olur, tutarsız değerler temizlenir, arama metni ve bozuk Türkçe karakterler onarılır. Ardından örnek veriyle eşleşen yapımların **yalnızca boş** alanları (yıl, süre, künye, sezon haritası, sahne görseli, belirsiz platform) doldurulur; kullanıcının girdiği hiçbir değer değiştirilmez. |
| 2.x | Yeni jar ile başlatın; göçler kendiliğinden uygulanır. |

## 8. Sorun giderme

| Belirti | Neden | Çözüm |
| --- | --- | --- |
| `Port 8080 was already in use` | Başka bir süreç portu kullanıyor | `PORT=8081` ile başlatın ya da diğer süreci kapatın |
| `Database may be already in use` | Aynı `data/` klasörüyle ikinci bir kopya çalışıyor | Diğer kopyayı kapatın |
| Telefon uygulamaya bağlanamıyor | Varsayılan yalnızca `127.0.0.1` | §6 |
| Katalog araması "yanıt vermiyor" diyor | İnternet yok ya da kaynak erişilemez | Form elle doldurulabilir; kalıcı kapatmak için `seans.catalog.enabled=false` |
| `./mvnw clean` "dosya kullanımda" hatası (OneDrive) | OneDrive eşitleme `target/` klasörünü kilitliyor | Eşitlemeyi duraklatın ya da projeyi OneDrive dışına taşıyın; `target/` klasörünü elle silin |
| Güncellemeden sonra sayfa eski görünüyor | Geliştirme profilinde önbellek | Üretimde dosya adları içerik özetiyle değiştiği için oluşmaz; geliştirmede tarayıcıda sert yenileme (Ctrl+F5) |
