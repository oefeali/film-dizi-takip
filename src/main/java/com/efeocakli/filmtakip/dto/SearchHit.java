package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;

/** Arama paleti ve rastgele öneri için hafif yapım özeti (JSON). */
public record SearchHit(Long id,
                        String title,
                        Integer year,
                        String type,
                        String typeLabel,
                        String status,
                        String statusLabel,
                        String category,
                        String platformLabel,
                        String posterUrl,
                        Integer runtimeMinutes,
                        String description,
                        String url) {

    public static SearchHit of(Media m) {
        return new SearchHit(
                m.getId(),
                m.getTitle(),
                m.getReleaseYear(),
                m.getType() == null ? null : m.getType().name(),
                m.getType() == null ? null : m.getType().getLabel(),
                m.getWatchStatus() == null ? null : m.getWatchStatus().name(),
                m.getWatchStatus() == null ? null : m.getWatchStatus().getLabel(),
                m.getCategory() == null ? null : m.getCategory().getName(),
                m.getPlatform() == null || m.getPlatform().isUnspecified() ? null : m.getPlatform().getLabel(),
                m.getPosterUrl(),
                m.getRuntimeMinutes(),
                m.getDescription(),
                "/media/" + m.getId());
    }
}
