package com.efeocakli.filmtakip.config;

import com.efeocakli.filmtakip.config.SeedData.SeedCategory;
import com.efeocakli.filmtakip.config.SeedData.SeedMedia;
import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Örnek veri yükleyici. Veri {@code classpath:seed/media.json} dosyasından okunur.
 * <ul>
 *   <li><b>Veritabanı boşsa:</b> tüm türler ve yapımlar yüklenir.</li>
 *   <li><b>Veritabanında kayıt varsa</b> (örneğin eski bir sürümden): kullanıcının verisi silinmez ve değiştirilmez;
 *       yalnızca eşleşen (başlık + tür) kayıtların <i>boş</i> yeni alanları (yıl, süre, yönetmen, oyuncular, bölüm sayıları)
 *       doldurulur. Eski dizi afişleri logo olduğundan, tanınan dizilerde afiş yenisiyle değiştirilir.</li>
 * </ul>
 * {@code seans.seed.enabled=false} ile tamamen kapatılabilir.
 */
@Component
@ConditionalOnProperty(name = "seans.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SEED_FILE = "seed/media.json";
    private static final String TVMAZE_HOST = "https://static.tvmaze.com/";

    private final CategoryRepository categoryRepository;
    private final MediaRepository mediaRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public DataSeeder(CategoryRepository categoryRepository, MediaRepository mediaRepository,
                      ObjectMapper objectMapper, Clock clock) {
        this.categoryRepository = categoryRepository;
        this.mediaRepository = mediaRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        SeedData seed = read();
        if (categoryRepository.count() == 0) {
            seedAll(seed);
        } else {
            enrichExisting(seed);
        }
    }

    SeedData read() throws IOException {
        try (InputStream in = new ClassPathResource(SEED_FILE).getInputStream()) {
            return objectMapper.readValue(in, SeedData.class);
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
            m.setDescription(s.description());
            m.setNotes(s.notes());
            m.setPosterUrl(s.poster());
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
            if (s.type() == MediaType.DIZI) {
                changed |= fill(m.getSeasons(), s.seasons(), m::setSeasons);
                changed |= fill(m.getEpisodesTotal(), s.episodes(), m::setEpisodesTotal);
                if (m.getEpisodesWatched() == null && s.episodes() != null) {
                    int watched = switch (m.getWatchStatus()) {
                        case IZLENDI -> s.episodes();
                        case IZLENIYOR -> s.status() == WatchStatus.IZLENIYOR && s.episodesWatched() != null
                                ? s.episodesWatched() : 0;
                        case IZLENECEK -> 0;
                    };
                    m.setEpisodesWatched(watched);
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
            if (m.getCreatedAt() == null) {
                m.setCreatedAt(Instant.now(clock));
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

    /** Dizilerde eski afiş logo/başlık kartıydı: TVmaze afişi varsa ve mevcut afiş TVmaze değilse değiştir. Diğerlerinde yalnızca boşsa. */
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
    private static <T> boolean fill(T current, T value, java.util.function.Consumer<T> setter) {
        boolean empty = current == null || (current instanceof String str && str.isBlank());
        if (empty && value != null) {
            setter.accept(value);
            return true;
        }
        return false;
    }
}
