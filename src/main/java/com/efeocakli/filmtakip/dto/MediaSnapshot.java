package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Bir yapımın tam anlık görüntüsü. Silme işlemi bunu döner; "Geri al" aynı görüntüden kaydı yeniden oluşturur
 * (kimlik yeni olur, eklenme zamanı korunur). Böylece silme sunucuda hemen uygulanır ama kısa süre geri alınabilir.
 */
public record MediaSnapshot(String title,
                            MediaType type,
                            Platform platform,
                            WatchStatus watchStatus,
                            Integer rating,
                            boolean favorite,
                            Integer releaseYear,
                            Integer runtimeMinutes,
                            String director,
                            String castMembers,
                            Integer seasons,
                            Integer episodesTotal,
                            Integer episodesWatched,
                            LocalDate watchedOn,
                            String notes,
                            String posterUrl,
                            String description,
                            Long categoryId,
                            Instant createdAt) {

    public static MediaSnapshot of(Media m) {
        return new MediaSnapshot(m.getTitle(), m.getType(), m.getPlatform(), m.getWatchStatus(), m.getRating(),
                m.isFavorite(), m.getReleaseYear(), m.getRuntimeMinutes(), m.getDirector(), m.getCastMembers(),
                m.getSeasons(), m.getEpisodesTotal(), m.getEpisodesWatched(), m.getWatchedOn(), m.getNotes(),
                m.getPosterUrl(), m.getDescription(),
                m.getCategory() == null ? null : m.getCategory().getId(), m.getCreatedAt());
    }
}
