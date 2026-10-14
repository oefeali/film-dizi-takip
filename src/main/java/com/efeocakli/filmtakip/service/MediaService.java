package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.dto.LibraryFilter;
import com.efeocakli.filmtakip.dto.LibraryResult;
import com.efeocakli.filmtakip.dto.LibrarySort;
import com.efeocakli.filmtakip.dto.MediaForm;
import com.efeocakli.filmtakip.dto.MediaSnapshot;
import com.efeocakli.filmtakip.dto.MediaState;
import com.efeocakli.filmtakip.dto.SearchHit;
import com.efeocakli.filmtakip.dto.StateChange;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.efeocakli.filmtakip.repository.MediaSpecs;
import com.efeocakli.filmtakip.util.TextFolding;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Yapımlar için iş mantığı katmanı.
 * <ul>
 *   <li>Kütüphane sorgusu (süzgeç + Türkçe-duyarlı arama + sıralama + sekme sayıları)</li>
 *   <li>Ekle/düzenle ve tutarlılık kuralları (dizi ilerlemesi ↔ durum ↔ izleme tarihi)</li>
 *   <li>Hızlı eylemler: durum, bölüm, favori, puan, not, geri yükleme (Geri al için önceki durum döner)</li>
 *   <li>Arama paleti, rastgele öneri, benzer yapımlar</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class MediaService {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final int MAX_NOTES = 2000;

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

    public List<Media> findAll() {
        return mediaRepository.findAll();
    }

    public long count() {
        return mediaRepository.count();
    }

    /**
     * Kütüphane sorgusu. Önce veritabanında tür/platform/favori süzgeçleri uygulanır, sonra Java'da
     * Türkçe-duyarlı metin araması yapılır; tür ve durum sekmelerinin sayıları "kendi süzgeci hariç" hesaplanır.
     */
    public LibraryResult search(LibraryFilter f) {
        Specification<Media> spec = Specification
                .where(MediaSpecs.inCategory(f.getCategory()))
                .and(MediaSpecs.onPlatform(f.getPlatform()))
                .and(MediaSpecs.favoritesOnly(f.isFav()));

        List<Media> scope = mediaRepository.findAll(spec, Sort.unsorted());
        if (f.getQ() != null) {
            String needle = TextFolding.fold(f.getQ());
            scope = scope.stream().filter(m -> matches(m, needle)).toList();
        }

        MediaType type = f.getType();
        WatchStatus status = f.getStatus();

        Map<WatchStatus, Long> statusCounts = new EnumMap<>(WatchStatus.class);
        scope.stream().filter(m -> type == null || m.getType() == type)
                .forEach(m -> statusCounts.merge(m.getWatchStatus(), 1L, Long::sum));

        Map<MediaType, Long> typeCounts = new EnumMap<>(MediaType.class);
        scope.stream().filter(m -> status == null || m.getWatchStatus() == status)
                .forEach(m -> typeCounts.merge(m.getType(), 1L, Long::sum));

        List<Media> items = scope.stream()
                .filter(m -> type == null || m.getType() == type)
                .filter(m -> status == null || m.getWatchStatus() == status)
                .sorted(comparatorFor(f.getSort()))
                .toList();

        return new LibraryResult(items, statusCounts, typeCounts, scope.size());
    }

    /** Arama paleti: başlıkta başlayanlar önce, sonra içerenler, sonra yönetmen/oyuncu eşleşmeleri. */
    public List<SearchHit> quickSearch(String query, int limit) {
        String needle = TextFolding.fold(query);
        if (needle.isEmpty()) {
            return List.of();
        }
        return mediaRepository.findAll().stream()
                .filter(m -> matches(m, needle))
                .sorted(Comparator
                        .comparingInt((Media m) -> rank(m, needle))
                        .thenComparing(Media::getTitle, titleCollator()))
                .limit(Math.max(1, limit))
                .map(SearchHit::of)
                .toList();
    }

    /** Aynı türden benzer yapımlar: önce aynı biçim (film/dizi), sonra puanı yüksek olanlar. */
    public List<Media> similarTo(Media media, int limit) {
        if (media.getCategory() == null) {
            return List.of();
        }
        Specification<Media> spec = MediaSpecs.inCategory(media.getCategory().getId());
        return mediaRepository.findAll(Specification.where(spec), Sort.unsorted()).stream()
                .filter(m -> !Objects.equals(m.getId(), media.getId()))
                .sorted(Comparator
                        .comparing((Media m) -> m.getType() == media.getType() ? 0 : 1)
                        .thenComparing(Media::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Media::getReleaseYear, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .toList();
    }

    /** Ana sayfa: izlemekte olduklarım, en son güncellenen üstte. */
    public List<Media> continueWatching(int limit) {
        return byStatus(WatchStatus.IZLENIYOR).stream()
                .sorted(Comparator.comparing(Media::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit).toList();
    }

    /** Ana sayfa: sırada bekleyenler, en son eklenen üstte. */
    public List<Media> upNext(int limit) {
        return byStatus(WatchStatus.IZLENECEK).stream()
                .sorted(Comparator.comparing(Media::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Media::getId, Comparator.reverseOrder()))
                .limit(limit).toList();
    }

    /** Ana sayfa: son izlenenler (izleme tarihine göre). */
    public List<Media> recentlyWatched(int limit) {
        return byStatus(WatchStatus.IZLENDI).stream()
                .sorted(Comparator.comparing(Media::getWatchedOn, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Media::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit).toList();
    }

    /**
     * "Bu akşam ne izlesem?": izleme listesinden rastgele bir yapım.
     *
     * @param type       null ise film ve dizi
     * @param maxMinutes null ise süre sınırı yok; dizilerde bölüm süresine bakılır
     * @param excludeId  bir önceki öneriyi tekrarlamamak için (null olabilir)
     */
    public Optional<Media> pickRandom(MediaType type, Integer maxMinutes, Long excludeId) {
        List<Media> pool = byStatus(WatchStatus.IZLENECEK).stream()
                .filter(m -> type == null || m.getType() == type)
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

    // ───────────────────────── Ekle / düzenle / sil ─────────────────────────

    @Transactional
    public Media save(MediaForm form) {
        Media media = form.getId() == null ? new Media() : get(form.getId());
        form.applyTo(media);
        media.setCategory(categoryService.findById(form.getCategoryId()));
        normalize(media);
        return mediaRepository.save(media);
    }

    @Transactional
    public void delete(Long id) {
        if (mediaRepository.existsById(id)) {
            mediaRepository.deleteById(id);
        }
    }

    /** Siler ve silinen kaydın anlık görüntüsünü döner ("Geri al" bu görüntüden yeniden oluşturur). */
    @Transactional
    public MediaSnapshot deleteWithSnapshot(Long id) {
        Media media = get(id);
        MediaSnapshot snapshot = MediaSnapshot.of(media);
        mediaRepository.delete(media);
        return snapshot;
    }

    /** Silinmiş bir yapımı anlık görüntüsünden yeniden oluşturur (yeni kimlik, aynı eklenme zamanı). */
    @Transactional
    public Media restoreDeleted(MediaSnapshot s) {
        if (s.categoryId() == null) {
            throw new BusinessRuleException("Yapımın türü belirtilmemiş; geri yüklenemedi.");
        }
        Media m = new Media();
        m.setTitle(s.title());
        m.setType(s.type());
        m.setPlatform(s.platform());
        m.setWatchStatus(s.watchStatus());
        m.setRating(s.rating());
        m.setFavorite(s.favorite());
        m.setReleaseYear(s.releaseYear());
        m.setRuntimeMinutes(s.runtimeMinutes());
        m.setDirector(s.director());
        m.setCastMembers(s.castMembers());
        m.setSeasons(s.seasons());
        m.setEpisodesTotal(s.episodesTotal());
        m.setEpisodesWatched(s.episodesWatched());
        m.setWatchedOn(s.watchedOn());
        m.setNotes(s.notes());
        m.setPosterUrl(s.posterUrl());
        m.setDescription(s.description());
        m.setCreatedAt(s.createdAt());
        m.setCategory(categoryService.findById(s.categoryId()));
        return mediaRepository.save(m);
    }

    // ───────────────────────── Hızlı eylemler ─────────────────────────

    /** Durumu açıkça ayarlar; bağlı alanlar (bölüm ilerlemesi, izleme tarihi) tutarlı hale getirilir. */
    @Transactional
    public StateChange setStatus(Long id, WatchStatus status) {
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setWatchStatus(status);
        switch (status) {
            case IZLENDI -> {
                if (m.isSeries() && m.getEpisodesTotal() != null) {
                    m.setEpisodesWatched(m.getEpisodesTotal());
                }
                if (m.getWatchedOn() == null) {
                    m.setWatchedOn(today());
                }
            }
            case IZLENECEK -> {
                if (m.isSeries()) {
                    m.setEpisodesWatched(0);
                }
                m.setWatchedOn(null);
            }
            case IZLENIYOR -> {
                // İlerleme korunur; "izlendi → izleniyor" geçişinde izleme tarihi silinir.
                if (before.status() == WatchStatus.IZLENDI) {
                    m.setWatchedOn(null);
                }
            }
        }
        return changed(before, mediaRepository.save(m));
    }

    /** İzlenecek → izleniyor → izlendi → izlenecek döngüsünde bir adım ilerletir. */
    @Transactional
    public StateChange cycleStatus(Long id) {
        return setStatus(id, get(id).getWatchStatus().next());
    }

    /** Dizide izlenen bölüm sayısını {@code delta} kadar değiştirir ve durumu buna göre günceller. */
    @Transactional
    public StateChange advanceEpisode(Long id, int delta) {
        Media m = get(id);
        if (!m.isSeries()) {
            throw new BusinessRuleException("Bölüm ilerlemesi yalnızca dizilerde kullanılabilir.");
        }
        MediaState before = MediaState.of(m);
        Integer total = m.getEpisodesTotal();
        int upper = total != null ? total : Integer.MAX_VALUE;
        int watched = Math.max(0, Math.min(upper, m.getWatchedEpisodeCount() + delta));
        m.setEpisodesWatched(watched);

        if (total != null && watched >= total) {
            m.setWatchStatus(WatchStatus.IZLENDI);
            if (m.getWatchedOn() == null) {
                m.setWatchedOn(today());
            }
        } else if (watched > 0) {
            if (m.getWatchStatus() == WatchStatus.IZLENDI) {
                m.setWatchedOn(null);
            }
            m.setWatchStatus(WatchStatus.IZLENIYOR);
        } else {
            m.setWatchStatus(WatchStatus.IZLENECEK);
            m.setWatchedOn(null);
        }
        return changed(before, mediaRepository.save(m));
    }

    @Transactional
    public StateChange setFavorite(Long id, boolean favorite) {
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setFavorite(favorite);
        return changed(before, mediaRepository.save(m));
    }

    /** Puanı ayarlar; {@code null} puanı temizler. */
    @Transactional
    public StateChange setRating(Long id, Integer rating) {
        if (rating != null && (rating < 1 || rating > 10)) {
            throw new BusinessRuleException("Puan 1 ile 10 arasında olmalı.");
        }
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setRating(rating);
        return changed(before, mediaRepository.save(m));
    }

    /** İzleme tarihini ayarlar (null temizler). Yalnızca izlenen yapımlarda ve gelecek olmayan tarihlerde geçerli. */
    @Transactional
    public StateChange setWatchedOn(Long id, LocalDate date) {
        Media m = get(id);
        if (date != null) {
            if (m.getWatchStatus() != WatchStatus.IZLENDI) {
                throw new BusinessRuleException("İzleme tarihi yalnızca “İzlendi” durumundaki yapımlar için ayarlanabilir.");
            }
            if (date.isAfter(today())) {
                throw new BusinessRuleException("İzleme tarihi gelecekte olamaz.");
            }
        }
        MediaState before = MediaState.of(m);
        m.setWatchedOn(date);
        return changed(before, mediaRepository.save(m));
    }

    @Transactional
    public StateChange setNotes(Long id, String notes) {
        String cleaned = notes == null || notes.isBlank() ? null : notes.strip();
        if (cleaned != null && cleaned.length() > MAX_NOTES) {
            throw new BusinessRuleException("Not en fazla " + MAX_NOTES + " karakter olabilir.");
        }
        Media m = get(id);
        MediaState before = MediaState.of(m);
        m.setNotes(cleaned);
        return changed(before, mediaRepository.save(m));
    }

    /** "Geri al": önceki durumu olduğu gibi (kural uygulamadan) geri yükler. */
    @Transactional
    public StateChange restore(Long id, MediaState target) {
        Media m = get(id);
        MediaState before = MediaState.of(m);
        if (target.rating() != null && (target.rating() < 1 || target.rating() > 10)) {
            throw new BusinessRuleException("Puan 1 ile 10 arasında olmalı.");
        }
        if (target.episodesWatched() != null && m.getEpisodesTotal() != null
                && target.episodesWatched() > m.getEpisodesTotal()) {
            throw new BusinessRuleException("İzlenen bölüm sayısı toplam bölüm sayısından fazla olamaz.");
        }
        m.setWatchStatus(target.status());
        m.setEpisodesWatched(target.episodesWatched());
        m.setWatchedOn(target.watchedOn());
        m.setRating(target.rating());
        m.setFavorite(target.favorite());
        return changed(before, mediaRepository.save(m));
    }

    // ───────────────────────── Tutarlılık kuralları ─────────────────────────

    /**
     * Form kaydından sonra çelişkili alanları düzeltir:
     * film dizi alanı taşımaz; dizide ilerleme ↔ durum uyumlu olur; izlendi ise izleme tarihi vardır.
     */
    void normalize(Media m) {
        if (!m.isSeries()) {
            m.setSeasons(null);
            m.setEpisodesTotal(null);
            m.setEpisodesWatched(null);
        } else {
            reconcileSeries(m);
        }
        if (m.getWatchStatus() == WatchStatus.IZLENDI) {
            if (m.getWatchedOn() == null) {
                m.setWatchedOn(today());
            }
        } else if (m.getWatchStatus() == WatchStatus.IZLENECEK) {
            m.setWatchedOn(null);
        }
    }

    private void reconcileSeries(Media m) {
        Integer total = m.getEpisodesTotal();
        int watched = m.getWatchedEpisodeCount();
        if (total != null) {
            watched = Math.min(watched, total);
        }
        switch (m.getWatchStatus()) {
            case IZLENDI -> {
                if (total != null) {
                    watched = total;
                }
            }
            case IZLENECEK -> {
                if (watched > 0) {
                    m.setWatchStatus(WatchStatus.IZLENIYOR);   // ilerleme varsa artık izleniyordur
                }
            }
            case IZLENIYOR -> {
                if (total != null && watched >= total) {
                    m.setWatchStatus(WatchStatus.IZLENDI);     // son bölüme gelindi
                }
            }
        }
        m.setEpisodesWatched(watched);
    }

    // ───────────────────────── Yardımcılar ─────────────────────────

    private List<Media> byStatus(WatchStatus status) {
        return mediaRepository.findAll(Specification.where(MediaSpecs.withStatus(status)), Sort.unsorted());
    }

    private StateChange changed(MediaState before, Media after) {
        return new StateChange(before, MediaState.of(after));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static boolean matches(Media m, String needle) {
        return TextFolding.fold(m.getTitle()).contains(needle)
                || TextFolding.fold(m.getDirector()).contains(needle)
                || TextFolding.fold(m.getCastMembers()).contains(needle);
    }

    /** 0: başlık aranan metinle başlıyor · 1: başlıkta geçiyor · 2: yalnızca yönetmen/oyuncuda. */
    private static int rank(Media m, String needle) {
        String title = TextFolding.fold(m.getTitle());
        if (title.startsWith(needle)) {
            return 0;
        }
        return title.contains(needle) ? 1 : 2;
    }

    private static Comparator<String> titleCollator() {
        Collator collator = Collator.getInstance(TR);
        collator.setStrength(Collator.SECONDARY);   // büyük/küçük harf farkı yok, ç/ğ/ı/ö/ş/ü sırası doğru
        return collator::compare;
    }

    private Comparator<Media> comparatorFor(LibrarySort sort) {
        Comparator<Media> byTitle = Comparator.comparing(Media::getTitle, titleCollator());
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
