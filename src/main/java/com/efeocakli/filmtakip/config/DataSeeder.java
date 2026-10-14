package com.efeocakli.filmtakip.config;

import com.efeocakli.filmtakip.config.SeedData.SeedCategory;
import com.efeocakli.filmtakip.config.SeedData.SeedMedia;
import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.repository.AppMetaStore;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import com.efeocakli.filmtakip.repository.MediaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Örnek veri yükleyici. Veri {@code classpath:seed/media.json} dosyasından okunur.
 * <ul>
 *   <li><b>Veritabanı boşsa:</b> tüm türler ve yapımlar yüklenir.</li>
 *   <li><b>Veritabanında kayıt varsa</b> (örneğin v1.0.0'dan yükseltilmiş): kullanıcının verisi silinmez ve
 *       değiştirilmez; yalnızca eşleşen (başlık + biçim) kayıtların <i>boş</i> alanları (yıl, süre, yönetmen,
 *       oyuncular, sezon haritası, sahne görseli…) doldurulur. v1'deki dizi afişleri logo kartı olduğundan,
 *       tanınan dizilerde afiş TVmaze afişiyle değiştirilir.</li>
 * </ul>
 * {@code seans.seed.enabled=false} ile tamamen kapatılabilir.
 */
@Component
@ConditionalOnProperty(name = "seans.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SEED_FILE = "seed/media.json";
    /** 2: "Diğer" platformların örnek veriden tamamlanması eklendi. */
    static final int ENRICH_VERSION = 2;
    private static final String TVMAZE_HOST = "https://static.tvmaze.com/";

    private final CategoryRepository categoryRepository;
    private final MediaRepository mediaRepository;
    private final AppMetaStore appMeta;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public DataSeeder(CategoryRepository categoryRepository, MediaRepository mediaRepository, AppMetaStore appMeta,
                      ObjectMapper objectMapper, Clock clock) {
        this.categoryRepository = categoryRepository;
        this.mediaRepository = mediaRepository;
        this.appMeta = appMeta;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    /**
     * Yalnızca bir kez çalışır ({@code app_meta.seed.done}). Kullanıcı kütüphanesini boşaltsa bile örnek veri
     * geri gelmez; v1'den yükseltilmiş veritabanının zenginleştirilmesi de tek seferliktir (kullanıcının sonradan
     * değiştirdiği afişler her açılışta ezilmez).
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String enrichVersion = String.valueOf(ENRICH_VERSION);
        if (appMeta.has(AppMetaStore.SEED_DONE)) {
            // Daha önce yüklenmiş/zenginleştirilmiş veritabanı: yeni doldurma kuralları bir kez, yalnızca boş alanlara uygulanır.
            if (!appMeta.get(AppMetaStore.SEED_ENRICH_VERSION).map(enrichVersion::equals).orElse(false)) {
                enrichExisting(read());
                appMeta.put(AppMetaStore.SEED_ENRICH_VERSION, enrichVersion);
            }
            return;
        }
        SeedData seed = read();
        if (categoryRepository.count() == 0) {
            seedAll(seed);
            appMeta.put(AppMetaStore.SEED_DONE, "seeded");
        } else {
            enrichExisting(seed);
            appMeta.put(AppMetaStore.SEED_DONE, "enriched");
        }
        appMeta.put(AppMetaStore.SEED_ENRICH_VERSION, enrichVersion);
    }

    SeedData read() {
        try (InputStream in = new ClassPathResource(SEED_FILE).getInputStream()) {
            return objectMapper.readValue(in, SeedData.class);
        } catch (IOException ex) {
            throw new UncheckedIOException("Örnek veri okunamadı: " + SEED_FILE, ex);
        }
    }

    // ───────────────────────── Boş veritabanı: tam yükleme ─────────────────────────

    void seedAll(SeedData seed) {
        Map<String, Category> categories = new HashMap<>();
        for (SeedCategory c : seed.categories()) {
            categories.put(c.key(), categoryRepository.save(new Category(c.name(), c.description())));
        }

        // Eklenme sırası korunsun diye her kayda 1 sn arayla geçmiş bir zaman damgası verilir.
        Instant base = Instant.now(clock).minusSeconds(seed.media().size() + 1L);
        int i = 0;
        for (SeedMedia s : seed.media()) {
            Category category = categories.get(s.category());
            if (category == null) {
                throw new IllegalStateException("Örnek veride tanımsız tür: " + s.category() + " (" + s.title() + ")");
            }
            Media m = new Media();
            m.setTitle(s.title());
            m.setType(s.type());
            m.setCategory(category);
            m.setPlatform(s.platform());
            m.setWatchStatus(s.status());
            m.setRating(s.rating());
            m.setFavorite(s.favorite());
            m.setReleaseYear(s.year());
            m.setRuntimeMinutes(s.runtime());
            m.setDirector(s.director());
            m.setCastMembers(s.cast());
            m.setSeasons(s.seasons());
            m.setEpisodesTotal(s.episodes());
            m.setEpisodesWatched(s.episodesWatched());
            m.setSeasonEpisodes(s.seasonEpisodes());
            m.setDescription(s.description());
            m.setNotes(s.notes());
            m.setPosterUrl(s.poster());
            m.setBackdropUrl(s.backdrop());
            m.setExternalId(s.externalId());
            m.setWatchedOn(s.watchedOn());
            Instant at = base.plusSeconds(++i);
            m.setCreatedAt(at);
            m.setUpdatedAt(at);
            mediaRepository.save(m);
        }
        log.info("Örnek veri yüklendi: {} tür, {} yapım.", seed.categories().size(), seed.media().size());
    }

    // ───────────────────────── Dolu veritabanı: yalnızca boş alanları doldur ─────────────────────────

    void enrichExisting(SeedData seed) {
        int touched = 0;
        for (SeedMedia s : seed.media()) {
            Optional<Media> found = mediaRepository.findFirstByTitleIgnoreCaseAndType(s.title(), s.type());
            if (found.isEmpty()) {
                continue;
            }
            Media m = found.get();
            boolean changed = false;

            changed |= fill(m.getReleaseYear(), s.year(), m::setReleaseYear);
            changed |= fill(m.getRuntimeMinutes(), s.runtime(), m::setRuntimeMinutes);
            changed |= fill(m.getDirector(), s.director(), m::setDirector);
            changed |= fill(m.getCastMembers(), s.cast(), m::setCastMembers);
            changed |= fill(m.getDescription(), s.description(), m::setDescription);
            changed |= fill(m.getBackdropUrl(), s.backdrop(), m::setBackdropUrl);
            changed |= fill(m.getExternalId(), s.externalId(), m::setExternalId);
            // "Diğer" platform v1'de "bilinmiyor" anlamındaydı: örnek veride gerçek platform biliniyorsa yazılır.
            if ((m.getPlatform() == null || m.getPlatform().isUnspecified())
                    && s.platform() != null && !s.platform().isUnspecified()) {
                m.setPlatform(s.platform());
                changed = true;
            }
            if (s.type() == MediaType.DIZI) {
                changed |= fill(m.getSeasons(), s.seasons(), m::setSeasons);
                changed |= fill(m.getEpisodesTotal(), s.episodes(), m::setEpisodesTotal);
                changed |= fill(m.getSeasonEpisodes(), s.seasonEpisodes(), m::setSeasonEpisodes);
                if (m.getEpisodesWatched() == null && m.getEpisodesTotal() != null) {
                    // v1'de ilerleme yoktu: izlenmişse tamamı, değilse sıfır kabul edilir.
                    m.setEpisodesWatched(m.getWatchStatus() == WatchStatus.IZLENDI ? m.getEpisodesTotal() : 0);
                    changed = true;
                }
            }
            if (m.getWatchStatus() == WatchStatus.IZLENDI && m.getWatchedOn() == null && s.watchedOn() != null) {
                m.setWatchedOn(s.watchedOn());
                changed = true;
            }
            if (shouldReplacePoster(m, s)) {
                m.setPosterUrl(s.poster());
                changed = true;
            }
            if (changed) {
                mediaRepository.save(m);
                touched++;
            }
        }
        if (touched > 0) {
            log.info("Mevcut veritabanı zenginleştirildi: {} yapımın boş alanları dolduruldu (verileriniz korundu).", touched);
        }
    }

    /** Dizilerde v1 afişi logo/başlık kartıydı: TVmaze afişi varsa ve mevcut afiş TVmaze değilse değiştir. Diğerlerinde yalnızca boşsa. */
    private static boolean shouldReplacePoster(Media m, SeedMedia s) {
        if (s.poster() == null) {
            return false;
        }
        boolean blank = m.getPosterUrl() == null || m.getPosterUrl().isBlank();
        if (blank) {
            return true;
        }
        return s.type() == MediaType.DIZI && s.poster().startsWith(TVMAZE_HOST) && !m.getPosterUrl().startsWith(TVMAZE_HOST);
    }

    /** Mevcut değer boşsa ve yeni değer varsa yazar; yazıldıysa true döner. */
    private static <T> boolean fill(T current, T value, Consumer<T> setter) {
        boolean empty = current == null || (current instanceof String str && str.isBlank());
        if (empty && value != null) {
            setter.accept(value);
            return true;
        }
        return false;
    }
}
