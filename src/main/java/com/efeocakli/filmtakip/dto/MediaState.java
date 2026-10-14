package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.WatchStatus;

import java.time.LocalDate;

/**
 * Bir yapımın kullanıcıya ait (değişebilir) durum anlık görüntüsü.
 * Hızlı eylemlerin "Geri al" özelliği bu görüntüyü kullanır: sunucu her değişiklikte önceki ve sonraki görüntüyü döner.
 */
public record MediaState(Long id,
                         WatchStatus status,
                         Integer episodesWatched,
                         Integer episodesTotal,
                         int progressPercent,
                         LocalDate watchedOn,
                         Integer rating,
                         boolean favorite,
                         String notes) {

    public static MediaState of(Media m) {
        return new MediaState(m.getId(), m.getWatchStatus(), m.getEpisodesWatched(), m.getEpisodesTotal(),
                m.getProgressPercent(), m.getWatchedOn(), m.getRating(), m.isFavorite(), m.getNotes());
    }
}
