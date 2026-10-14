-- =====================================================================
-- V2 — Seans (sürüm 2.0.0) şeması
-- =====================================================================
-- v1.0.0 şemasını Seans'ın alan modeline taşır. Mevcut kayıtlar korunur:
-- yalnızca sütun eklenir, enum sütunları metne çevrilir ve iki platform
-- değeri yeni adına taşınır. Kullanılmayan iki görünüm sütunu kaldırılır.
--
-- "IF EXISTS / IF NOT EXISTS" kullanımı bilinçlidir: göç, yayımlanmamış ara
-- sürümlerle oluşturulmuş yerel veritabanlarında da güvenle çalışır.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Türler: tek vurgu rengi kuralıyla kullanılmaz hale gelen alanlar
-- ---------------------------------------------------------------------
ALTER TABLE categories DROP COLUMN IF EXISTS color_class;
ALTER TABLE categories DROP COLUMN IF EXISTS icon;

-- ---------------------------------------------------------------------
-- Yapımlar: enum sütunları taşınabilir metin sütunlarına
-- (H2'ye özgü ENUM türü yeni değer eklemeyi göç gerektiren bir işe çeviriyordu)
-- ---------------------------------------------------------------------
ALTER TABLE media ALTER COLUMN platform     SET DATA TYPE CHARACTER VARYING(20);
ALTER TABLE media ALTER COLUMN media_type   SET DATA TYPE CHARACTER VARYING(10);
ALTER TABLE media ALTER COLUMN watch_status SET DATA TYPE CHARACTER VARYING(12);

-- Platform adları 2026 Türkiye pazarına göre: Amazon Prime Video → Prime Video,
-- BluTV → HBO Max (BluTV, Nisan 2025'te Max'e, ardından HBO Max'e dönüştü).
UPDATE media SET platform = 'PRIME_VIDEO' WHERE platform = 'AMAZON_PRIME';
UPDATE media SET platform = 'HBO_MAX'     WHERE platform = 'BLUTV';

-- ---------------------------------------------------------------------
-- Yapımlar: künye
-- ---------------------------------------------------------------------
ALTER TABLE media ADD COLUMN IF NOT EXISTS release_year    INTEGER;
ALTER TABLE media ADD COLUMN IF NOT EXISTS runtime_minutes INTEGER;
ALTER TABLE media ADD COLUMN IF NOT EXISTS director        CHARACTER VARYING(150);
ALTER TABLE media ADD COLUMN IF NOT EXISTS cast_members    CHARACTER VARYING(300);
ALTER TABLE media ADD COLUMN IF NOT EXISTS backdrop_url    CHARACTER VARYING(500);
-- Harici katalog kimliği, ör. "tvmaze:169" ya da "wikidata:Q25188"
ALTER TABLE media ADD COLUMN IF NOT EXISTS external_id     CHARACTER VARYING(40);

-- ---------------------------------------------------------------------
-- Yapımlar: dizi ilerlemesi
-- season_episodes: sezon başına bölüm sayıları, virgülle ayrılmış ("10,10,8")
-- ---------------------------------------------------------------------
ALTER TABLE media ADD COLUMN IF NOT EXISTS seasons          INTEGER;
ALTER TABLE media ADD COLUMN IF NOT EXISTS episodes_total   INTEGER;
ALTER TABLE media ADD COLUMN IF NOT EXISTS episodes_watched INTEGER;
ALTER TABLE media ADD COLUMN IF NOT EXISTS season_episodes  CHARACTER VARYING(400);

-- ---------------------------------------------------------------------
-- Yapımlar: kişisel kayıt
-- ---------------------------------------------------------------------
ALTER TABLE media ADD COLUMN IF NOT EXISTS watched_on DATE;
ALTER TABLE media ADD COLUMN IF NOT EXISTS notes      CHARACTER VARYING(2000);

-- ---------------------------------------------------------------------
-- Yapımlar: arama anahtarı
-- Başlık + yönetmen + oyuncuların Türkçe-duyarlı katlanmış hali ("kis uykusu");
-- uygulama her kayıtta yeniden hesaplar, arama veritabanında LIKE ile yapılır.
-- ---------------------------------------------------------------------
ALTER TABLE media ADD COLUMN IF NOT EXISTS search_text CHARACTER VARYING(700);

-- ---------------------------------------------------------------------
-- Yapımlar: denetim, eşzamanlılık ve yumuşak silme
-- ---------------------------------------------------------------------
ALTER TABLE media ADD COLUMN IF NOT EXISTS created_at TIMESTAMP(6) WITH TIME ZONE;
ALTER TABLE media ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP(6) WITH TIME ZONE;
ALTER TABLE media ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP(6) WITH TIME ZONE;
ALTER TABLE media ADD COLUMN IF NOT EXISTS version    BIGINT DEFAULT 0 NOT NULL;

-- v1 kayıtlarında zaman damgası yoktu: eklenme sırası kimlik sırasıyla korunur.
UPDATE media SET created_at = DATEADD('SECOND', id, TIMESTAMP WITH TIME ZONE '2026-01-01 00:00:00+00')
 WHERE created_at IS NULL;
UPDATE media SET updated_at = created_at WHERE updated_at IS NULL;
ALTER TABLE media ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE media ALTER COLUMN updated_at SET NOT NULL;

-- v1'de izlenmiş dizilerin ilerlemesi yoktu: bilinmiyor (NULL) olarak kalır;
-- toplam bölüm sayısı bilindiğinde uygulama tamamını izlenmiş sayar.

-- ---------------------------------------------------------------------
-- Bütünlük kuralları
-- ---------------------------------------------------------------------
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_release_year
    CHECK (release_year IS NULL OR release_year BETWEEN 1888 AND 2100);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_runtime
    CHECK (runtime_minutes IS NULL OR runtime_minutes BETWEEN 1 AND 1500);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_episodes
    CHECK (episodes_watched IS NULL OR episodes_watched >= 0);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_type
    CHECK (media_type IN ('FILM', 'DIZI'));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_status
    CHECK (watch_status IN ('IZLENECEK', 'IZLENIYOR', 'IZLENDI'));

-- v1 verisindeki tutarsızlıklar kısıtlardan önce düzeltilir (aksi halde göç durur)
UPDATE media SET rating = NULL WHERE rating IS NOT NULL AND (rating < 1 OR rating > 10);
UPDATE media SET seasons = NULL, episodes_total = NULL, episodes_watched = NULL, season_episodes = NULL
 WHERE media_type = 'FILM';
UPDATE media SET watched_on = NULL WHERE watch_status <> 'IZLENDI';
-- v1 formu afiş adresini denetlemiyordu: http → https, diğer geçersiz adresler boşaltılır (karo gösterilir)
UPDATE media SET poster_url = 'https://' || SUBSTRING(poster_url, 8) WHERE poster_url LIKE 'http://%';
UPDATE media SET poster_url = NULL WHERE poster_url IS NOT NULL AND poster_url NOT LIKE 'https://%';

ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_poster_https
    CHECK (poster_url IS NULL OR poster_url LIKE 'https://%');
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_backdrop_https
    CHECK (backdrop_url IS NULL OR backdrop_url LIKE 'https://%');
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_film_no_episodes
    CHECK (media_type = 'DIZI' OR (seasons IS NULL AND episodes_total IS NULL AND episodes_watched IS NULL));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_watched_on
    CHECK (watched_on IS NULL OR watch_status = 'IZLENDI');

-- ---------------------------------------------------------------------
-- Uygulama meta verisi: tek seferlik işlerin kaydı
-- ("seed.done": örnek veri yüklendi ya da mevcut veritabanı zenginleştirildi;
--  kullanıcı kütüphanesini boşaltsa bile örnek veri bir daha yüklenmez)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS app_meta (
    meta_key   CHARACTER VARYING(50)  NOT NULL,
    meta_value CHARACTER VARYING(200),
    CONSTRAINT pk_app_meta PRIMARY KEY (meta_key)
);

-- ---------------------------------------------------------------------
-- Dizinler: kütüphane süzgeçleri ve ana sayfa rafları
-- ---------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_media_status   ON media (watch_status);
CREATE INDEX IF NOT EXISTS idx_media_type     ON media (media_type);
CREATE INDEX IF NOT EXISTS idx_media_category ON media (category_id);
CREATE INDEX IF NOT EXISTS idx_media_updated  ON media (updated_at);
CREATE INDEX IF NOT EXISTS idx_media_deleted  ON media (deleted_at);
