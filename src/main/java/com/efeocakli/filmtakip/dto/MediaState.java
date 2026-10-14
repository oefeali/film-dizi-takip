package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.domain.EpisodeMap;
import com.efeocakli.filmtakip.domain.EpisodeMap.EpisodeRef;
import com.efeocakli.filmtakip.domain.MediaRules;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.WatchStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Bir yapımın kullanıcıya ait (değişebilir) durumunun anlık görüntüsü. Hızlı eylemler her değişiklikte
 * önceki ve sonraki görüntüyü döner ({@link StateChange}); istemci arayüzü sonrakine göre boyar ve
 * "Geri al" için öncekini saklar.
 *
 * @param version       iyimser kilit sürümü; "Geri al" isteği bununla arada değişiklik olup olmadığını denetler
 * @param nextEpisode   dizide sıradaki bölüm ("S3 · B4"); bilinmiyorsa ya da dizi bittiyse {@code null}
 * @param nextEpisodeLabel aynı bilginin uzun hali ("3. sezon, 4. bölüm")
 */
public record MediaState(Long id,
                         @NotNull(message = "Durum belirtilmeli.") WatchStatus status,
                         @Min(value = 0, message = "İzlenen bölüm sayısı negatif olamaz.") Integer episodesWatched,
                         Integer episodesTotal,
                         int progressPercent,
                         LocalDate watchedOn,
                         @Min(value = MediaRules.RATING_MIN, message = "Puan 1 ile 10 arasında olmalı.")
                         @Max(value = MediaRules.RATING_MAX, message = "Puan 1 ile 10 arasında olmalı.") Integer rating,
                         boolean favorite,
                         String notes,
                         long version,
                         String nextEpisode,
                         String nextEpisodeLabel) {

    public static MediaState of(Media m) {
        EpisodeMap map = m.getEpisodeMap();
        EpisodeRef next = m.isSeries() ? map.next() : null;
        return new MediaState(m.getId(), m.getWatchStatus(), m.getEpisodesWatched(), m.getEpisodesTotal(),
                m.getProgressPercent(), m.getWatchedOn(), m.getRating(), m.isFavorite(), m.getNotes(),
                m.getVersion(),
                next == null ? null : next.code(),
                next == null ? null : next.label());
    }
}
