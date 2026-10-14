package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.domain.MediaRules;
import com.efeocakli.filmtakip.dto.DeletedMedia;
import com.efeocakli.filmtakip.dto.LibraryFilter;
import com.efeocakli.filmtakip.dto.LibraryResult;
import com.efeocakli.filmtakip.dto.LibrarySort;
import com.efeocakli.filmtakip.dto.MediaForm;
import com.efeocakli.filmtakip.dto.MediaState;
import com.efeocakli.filmtakip.dto.SearchHit;
import com.efeocakli.filmtakip.dto.StateChange;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.efeocakli.filmtakip.repository.MediaSpecs;
import com.efeocakli.filmtakip.util.TextFolding;
import com.efeocakli.filmtakip.util.TurkishOrdering;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Yapımlar için iş mantığı katmanı.
 * <ul>
 *   <li>Kütüphane sorgusu: veritabanında süzgeç + Türkçe-duyarlı arama, bellekte Türkçe sıralama ve sayfalama,
 *       sekme sayıları</li>
 *   <li>Ekle/düzenle (iyimser kilitli) ve tutarlılık kuralları ({@link MediaRules})</li>
 *   <li>Hızlı eylemler: durum, bölüm ilerlemesi, favori, puan, izleme tarihi, not ve "Geri al"</li>
 *   <li>Yumuşak silme ve geri getirme</li>
 *   <li>Arama paleti, rastgele öneri, benzer yapımlar ve ana sayfa rafları</li>
 * </ul>
 * Tüm zaman bilgisi enjekte edilen {@link Clock}'tan gelir (testlerde sabit saat).
 */
@Service
@Transactional(readOnly = true)
public class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);

    /** Kütüphanede sayfa başına yapım (8 sütunlu ızgarada 6 satır). */
    public static final int PAGE_SIZE = 48;

    private final MediaRepository mediaRepository;
    private final CategoryService categoryService;
    private final Clock clock;

    public MediaService(MediaRepository mediaRepository, CategoryService categoryService, Clock clock) {
        this.mediaRepository = mediaRepository;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    // ───────────────────────── Okuma ─────────────────────────

    public Media get(Long id) {
        return mediaRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Numarası " + id + " olan bir yapım bulunamadı. Silinmiş ya da adres yanlış olabilir."));
    }

    /**
     * Kütüphane sorgusu. Tür, platform, favori ve metin süzgeçleri veritabanında uygulanır; biçim/durum sekmelerinin
     * sayıları bu kapsam üzerinden "kendi süzgeci hariç" hesaplanır, sonra Türkçe sıralanıp sayfalanır.
     * <p>
     * Kişisel bir kütüphanede kapsam birkaç bin kaydı geçmez; sıralamanın Java'da yapılması Türk alfabesi
     * sırasını veritabanından bağımsız kılar (bkz. docs/adr/0007).
     */
    public LibraryResult search(LibraryFilter f) {
        Specification<Media> scopeSpec = Specification.allOf(
                MediaSpecs.inCategory(f.getCategory()),
                MediaSpecs.onPlatform(f.getPlatform()),
                MediaSpecs.favoritesOnly(f.isFav()),
                MediaSpecs.matching(f.getQ()));
        List<Media> scope = mediaRepository.findAll(scopeSpec, Sort.unsorted());

        MediaType type = f.getType();
        WatchStatus status = f.getStatus();

        Map<WatchStatus, Long> statusCounts = new EnumMap<>(WatchStatus.class);
        scope.stream().filter(m -> type == null || m.getType() == type)
                .forEach(m -> statusCounts.merge(m.getWatchStatus(), 1L, Long::sum));

        Map<MediaType, Long> typeCounts = new EnumMap<>(MediaType.class);
        scope.stream().filter(m -> status == null || m.getWatchStatus() == status)
                .forEach(m -> typeCounts.merge(m.getType(), 1L, Long::sum));

        List<Media> matching = scope.stream()
                .filter(m -> type == null || m.getType() == type)
                .filter(m -> status == null || m.getWatchStatus() == status)
                .sorted(comparatorFor(f.getSort()))
                .toList();

        int totalPages = Math.max(1, (matching.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int page = Math.min(f.getPage(), totalPages);
        int from = (page - 1) * PAGE_SIZE;
        List<Media> items = matching.subList(Math.min(from, matching.size()), Math.min(from + PAGE_SIZE, matching.size()));

        return new LibraryResult(items, matching.size(), page, PAGE_SIZE, statusCounts, typeCounts);
    }

    /** Arama paleti: başlıkla başlayanlar önce, sonra başlıkta geçenler, sonra yönetmen/oyuncu eşleşmeleri. */
    public List<SearchHit> quickSearch(String query, int limit) {
        String needle = TextFolding.fold(query);
        if (needle.isEmpty()) {
            return List.of();
        }
        return mediaRepository.findAll(MediaSpecs.matching(needle), Sort.unsorted()).stream()
                .sorted(Comparator
                        .comparingInt((Media m) -> rank(m, needle))
                        .thenComparing(TurkishOrdering.by(Media::getTitle)))
                .limit(Math.max(1, limit))
                .map(SearchHit::of)
                .toList();
    }

    /** Aynı türden benzer yapımlar: önce aynı biçim (film/dizi), sonra puanı yüksek olanlar. */
    public List<Media> similarTo(Media media, int limit) {
        if (media.getCategory() == null) {
            return List.of();
        }
        return mediaRepository.findAll(MediaSpecs.inCategory(media.getCategory().getId()), Sort.unsorted()).stream()
                .filter(m -> !Objects.equals(m.getId(), media.getId()))
                .sorted(Comparator
                        .comparing((Media m) -> m.getType() == media.getType() ? 0 : 1)
                        .thenComparing(Media::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Media::getReleaseYear, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .toList();
    }

    /** Ana sayfa: izlemekte olduklarım, en son etkileşim üstte. */
    public List<Media> continueWatching(int limit) {
        return shelf(WatchStatus.IZLENIYOR, limit, Sort.by(Sort.Order.desc("updatedAt"), Sort.Order.desc("id")));
    }

    /** Ana sayfa: sırada bekleyenler, en son eklenen üstte. */
    public List<Media> upNext(int limit) {
        return shelf(WatchStatus.IZLENECEK, limit, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    }

    /** Ana sayfa: son izlenenler (izleme tarihine göre). */
    public List<Media> recentlyWatched(int limit) {
        return shelf(WatchStatus.IZLENDI, limit,
                Sort.by(Sort.Order.desc("watchedOn").nullsLast(), Sort.Order.desc("updatedAt")));
    }

    private List<Media> shelf(WatchStatus status, int limit, Sort sort) {
        return mediaRepository.findByWatchStatus(status, PageRequest.of(0, Math.max(1, limit), sort));
    }

    /**
     * "Bu akşam ne izlesem?": izleme listesinden rastgele bir yapım.
     *
     * @param type       null ise film ve dizi
     * @param maxMinutes null ise süre sınırı yok; dizilerde bölüm süresine bakılır
     * @param excludeId  bir önceki öneriyi tekrarlamamak için (null olabilir)
     */
    public Optional<Media> pickRandom(MediaType type, Integer maxMinutes, Long excludeId) {
        List<Media> pool = mediaRepository.findAll(Specification.allOf(
                        MediaSpecs.withStatus(WatchStatus.IZLENECEK), MediaSpecs.ofType(type)), Sort.unsorted()).stream()
                .filter(m -> maxMinutes == null || (m.getRuntimeMinutes() != null && m.getRuntimeMinutes() <= maxMinutes))
                .toList();
        List<Media> candidates = pool.stream().filter(m -> !Objects.equals(m.getId(), excludeId)).toList();
        if (candidates.isEmpty()) {
            candidates = pool;
        }
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())));
    }

    // ───────────────────────── Ekle / düzenle ─────────────────────────

    /**
     * Formdan kaydeder. Düzenlemede form açıldığından beri yapım değiştiyse ({@code version} farklı)
     * kayıt reddedilir: başka bir sekmedeki değişiklik sessizce ezilmez.
     */
    @Transactional
    public Media save(MediaForm form) {
        Media media;
        if (form.isNew()) {
            media = new Media();
            media.setCreatedAt(now());
        } else {
            media = get(form.getId());
            if (form.getVersion() != null && form.getVersion() != media.getVersion()) {
                throw new BusinessRuleException("STALE_STATE",
                        "Bu yapım sen formu doldururken başka bir yerde değişti. Sayfayı yenileyip tekrar dene.");
            }
        }
        form.applyTo(media);
        media.setCategory(categoryService.findById(form.getCategoryId()));
        MediaRules.reconcile(media, today());
        Media saved = persist(media);
        log.info("Yapım kaydedildi: #{} “{}”", saved.getId(), saved.getTitle());
        return saved;
    }

    // ───────────────────────── Silme (çöp kutusu) ─────────────────────────

    /** Yapımı çöp kutusuna taşır; {@code seans.trash.retention} süresince {@link #undelete} ile geri alınabilir. */
    @Transactional
    public DeletedMedia delete(Long id) {
        Media media = get(id);
        media.setDeletedAt(now());
        persist(media);
        log.info("Yapım çöp kutusuna taşındı: #{} “{}”", id, media.getTitle());
        return DeletedMedia.of(id, media.getTitle());
    }

    /** Silinen yapımı aynı kimlikle geri getirir. Zaten etkin bir yapım için işlem yapmaz (idempotent). */
    @Transactional
    public Media undelete(Long id) {
        int restored = mediaRepository.undelete(id, now());
        Media media = mediaRepository.findWithCategoryById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Geri getirilecek yapım bulunamadı; çöp kutusu süresi dolmuş olabilir."));
        if (restored > 0) {
            log.info("Yapım geri getirildi: #{} “{}”", id, media.getTitle());
        }
        return media;
    }

    // ───────────────────────── Hızlı eylemler ─────────────────────────

    /** Durumu açıkça ayarlar; bağlı alanlar (bölüm ilerlemesi, izleme tarihi) {@link MediaRules} ile düzenlenir. */
    @Transactional
    public StateChange setStatus(Long id, WatchStatus status) {
        if (status == null) {
            throw new InvalidInputException("Durum belirtilmeli.");
        }
        Media m = get(id);
        MediaState before = MediaState.of(m);
        MediaRules.changeStatus(m, status, today());
        return changed(before, m);
    }

    /** İzlenecek → izleniyor → izlendi → izlenecek döngüsünde bir adım ilerletir. */
    @Transactional
    public StateChange cycleStatus(Long id) {
        Media m = get(id);
        MediaState before = MediaState.of(m);
        MediaRules.changeStatus(m, m.getWatchStatus().next(), today());
        return changed(before, m);
    }

    /** Dizide izlenen bölüm sayısını mutlak olarak ayarlar (sezon şeridi, "İzledim", ±1); durum buna göre güncellenir. */
    @Transactional
    public StateChange setProgress(Long id, int episodesWatched) {
        if (episodesWatched < 0) {
            throw new InvalidInputException("İzlenen bölüm sayısı negatif olamaz.");
        }
        Media m = get(id);
        if (!m.isSeries()) {
            throw new InvalidInputException("Bölüm ilerlemesi yalnızca dizilerde kullanılabilir.");
        }
        MediaState before = MediaState.of(m);
        MediaRules.changeProgress(m, episodesWatched, today());
        return changed(before, m);
    }

    @Transactional
    public StateChange setFavorite(Long id, boolean favorite) {
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setFavorite(favorite);
        return changed(before, m);
    }

    /** Puanı ayarlar; {@code null} puanı temizler. */
    @Transactional
    public StateChange setRating(Long id, Integer rating) {
        if (!MediaRules.isValidRating(rating)) {
            throw new InvalidInputException("Puan 1 ile 10 arasında olmalı.");
        }
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setRating(rating);
        return changed(before, m);
    }

    /** İzleme tarihini ayarlar (null: bugün). Yalnızca izlenen yapımlarda ve gelecek olmayan tarihlerde geçerli. */
    @Transactional
    public StateChange setWatchedOn(Long id, LocalDate date) {
        Media m = get(id);
        if (m.getWatchStatus() != WatchStatus.IZLENDI) {
            throw new InvalidInputException("İzleme tarihi yalnızca “İzlendi” durumundaki yapımlar için ayarlanabilir.");
        }
        if (date != null && date.isAfter(today())) {
            throw new InvalidInputException("İzleme tarihi gelecekte olamaz.");
        }
        MediaState before = MediaState.of(m);
        m.setWatchedOn(date == null ? today() : date);
        return changed(before, m);
    }

    @Transactional
    public StateChange setNotes(Long id, String notes) {
        String cleaned = notes == null || notes.isBlank() ? null : notes.strip();
        if (cleaned != null && cleaned.length() > MediaRules.NOTES_MAX) {
            throw new InvalidInputException("Not en fazla " + MediaRules.NOTES_MAX + " karakter olabilir.");
        }
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setNotes(cleaned);
        return changed(before, m);
    }

    /**
     * "Geri al": hızlı eylemden önceki durumu geri yükler. Yalnızca yapım o eylemden bu yana değişmediyse
     * ({@code expectedVersion} hâlâ geçerliyse) uygulanır; aksi halde 409 ile reddedilir (kayıp güncelleme yok).
     * Not alanı ayrı kaydedildiği için geri alınmaz.
     */
    @Transactional
    public StateChange restore(Long id, MediaState target, long expectedVersion) {
        if (target == null || target.status() == null) {
            throw new InvalidInputException("Geri yüklenecek durum eksik.");
        }
        if (target.id() != null && !target.id().equals(id)) {
            throw new InvalidInputException("Geri yüklenecek durum başka bir yapıma ait.");
        }
        Media m = get(id);
        if (m.getVersion() != expectedVersion) {
            throw new BusinessRuleException("STALE_STATE",
                    "Yapım bu arada değişti; geri alma uygulanmadı. Sayfayı yenile.");
        }
        if (!MediaRules.isValidRating(target.rating())) {
            throw new InvalidInputException("Puan 1 ile 10 arasında olmalı.");
        }
        if (target.watchedOn() != null && target.watchedOn().isAfter(today())) {
            throw new InvalidInputException("İzleme tarihi gelecekte olamaz.");
        }
        Integer episodes = target.episodesWatched();
        if (episodes != null) {
            if (!m.isSeries()) {
                throw new InvalidInputException("Bölüm ilerlemesi yalnızca dizilerde kullanılabilir.");
            }
            if (episodes < 0 || (m.getEpisodesTotal() != null && episodes > m.getEpisodesTotal())) {
                throw new InvalidInputException("İzlenen bölüm sayısı 0 ile toplam bölüm sayısı arasında olmalı.");
            }
        }
        MediaState before = MediaState.of(m);
        m.setWatchStatus(target.status());
        if (m.isSeries()) {
            m.setEpisodesWatched(episodes);
        }
        m.setWatchedOn(target.status() == WatchStatus.IZLENDI ? target.watchedOn() : null);
        m.setRating(target.rating());
        m.setFavorite(target.favorite());
        MediaRules.reconcile(m, today());
        return changed(before, m);
    }

    // ───────────────────────── Yardımcılar ─────────────────────────

    private StateChange changed(MediaState before, Media m) {
        Media saved = persist(m);
        return new StateChange(before, MediaState.of(saved));
    }

    /** Değişiklik zamanını yazar ve sürüm artışını hemen görünür kılmak için yazmayı veritabanına gönderir. */
    private Media persist(Media m) {
        m.setUpdatedAt(now());
        return mediaRepository.saveAndFlush(m);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private Instant now() {
        return Instant.now(clock);
    }

    /** 0: başlık aranan metinle başlıyor · 1: başlıkta geçiyor · 2: yalnızca yönetmen/oyuncuda. */
    private static int rank(Media m, String needle) {
        String title = TextFolding.fold(m.getTitle());
        if (title.startsWith(needle)) {
            return 0;
        }
        return title.contains(needle) ? 1 : 2;
    }

    private static Comparator<Media> comparatorFor(LibrarySort sort) {
        Comparator<Media> byTitle = TurkishOrdering.by(Media::getTitle);
        return switch (sort == null ? LibrarySort.YENI : sort) {
            case ISIM -> byTitle;
            case PUAN -> Comparator.comparing(Media::getRating, Comparator.nullsLast(Comparator.<Integer>reverseOrder()))
                    .thenComparing(byTitle);
            case YIL -> Comparator.comparing(Media::getReleaseYear, Comparator.nullsLast(Comparator.<Integer>reverseOrder()))
                    .thenComparing(byTitle);
            case IZLEME -> Comparator.comparing(Media::getWatchedOn, Comparator.nullsLast(Comparator.<LocalDate>reverseOrder()))
                    .thenComparing(byTitle);
            case YENI -> Comparator.comparing(Media::getCreatedAt, Comparator.nullsLast(Comparator.<Instant>reverseOrder()))
                    .thenComparing(Media::getId, Comparator.reverseOrder());
        };
    }
}
