package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.MediaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Medya is mantigi katmani.
 * MediaRepository constructor uzerinden enjekte edilir (@Autowired).
 */
@Service
public class MediaService {

    private final MediaRepository mediaRepository;

    @Autowired
    public MediaService(MediaRepository mediaRepository) {
        this.mediaRepository = mediaRepository;
    }

    public List<Media> findAll() {
        return mediaRepository.findAll();
    }

    public Media findById(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ID degeri " + id + " olan film/dizi bulunamadi."));
    }

    /** Dashboard kartlari icin toplam film/dizi sayisi. */
    public long count() {
        return mediaRepository.count();
    }

    public List<Media> findByCategoryId(Long categoryId) {
        return mediaRepository.findByCategoryId(categoryId);
    }

    /**
     * Ture gore filtreleme + opsiyonel kategori, anahtar kelime, durum,
     * favori ve siralama destekli tam filtre metodu.
     *
     * @param type       FILM veya DIZI
     * @param categoryId null ise tum kategoriler
     * @param keyword    null/bos ise arama yapilmaz
     * @param statusStr  WatchStatus.name() veya null/"" (hepsi)
     * @param favOnly    true ise yalnizca favoriler
     * @param sortBy     "rating" | "title" | varsayilan: id azalan (yeni eklenen once)
     */
    public List<Media> findByType(MediaType type, Long categoryId, String keyword,
                                   String statusStr, boolean favOnly, String sortBy) {
        // --- Temel sorgu ---
        List<Media> list = fetchBase(type, categoryId, keyword);

        // --- Durum filtresi ---
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                WatchStatus ws = WatchStatus.valueOf(statusStr);
                list = list.stream()
                        .filter(m -> m.getWatchStatus() == ws)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) { /* gecersiz deger: filtre uygulanmaz */ }
        }

        // --- Favori filtresi ---
        if (favOnly) {
            list = list.stream().filter(Media::isFavorite).collect(Collectors.toList());
        }

        // --- Siralama ---
        switch (sortBy == null ? "id" : sortBy) {
            case "rating" -> list.sort(Comparator.comparing(
                    m -> m.getRating() == null ? -1 : m.getRating(), Comparator.reverseOrder()));
            case "title"  -> list.sort(Comparator.comparing(Media::getTitle, String.CASE_INSENSITIVE_ORDER));
            default       -> list.sort(Comparator.comparing(Media::getId, Comparator.reverseOrder()));
        }

        return list;
    }

    /** Temel (keyword/kategori) sorguyu calistiran yardimci metod. */
    private List<Media> fetchBase(MediaType type, Long categoryId, String keyword) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasKeyword && categoryId != null) {
            return mediaRepository.findByTitleContainingIgnoreCaseAndTypeAndCategoryId(
                    keyword.trim(), type, categoryId);
        }
        if (hasKeyword) {
            return mediaRepository.findByTitleContainingIgnoreCaseAndType(keyword.trim(), type);
        }
        if (categoryId != null) {
            return mediaRepository.findByMediaTypeAndCategoryId(type, categoryId);
        }
        return mediaRepository.findByMediaType(type);
    }

    /**
     * Izlenme durumunu dongusel olarak ilerletir:
     * IZLENECEK -> IZLENIYOR -> IZLENDI -> IZLENECEK
     */
    public void toggleStatus(Long id) {
        Media media = findById(id);
        WatchStatus next = switch (media.getWatchStatus()) {
            case IZLENECEK -> WatchStatus.IZLENIYOR;
            case IZLENIYOR -> WatchStatus.IZLENDI;
            case IZLENDI   -> WatchStatus.IZLENECEK;
        };
        media.setWatchStatus(next);
        mediaRepository.save(media);
    }

    /** Favori durumunu tersine cevirir. */
    public void toggleFavorite(Long id) {
        Media media = findById(id);
        media.setFavorite(!media.isFavorite());
        mediaRepository.save(media);
    }

    public Media save(Media media) {
        return mediaRepository.save(media);
    }

    public void deleteById(Long id) {
        mediaRepository.deleteById(id);
    }
}
