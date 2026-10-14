package com.efeocakli.filmtakip.config;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

/**
 * {@code seed/media.json} dosyasının şeması. Örnek veri kodun içinde değil, bu dosyada tutulur;
 * böylece veri ile kod ayrılır ve veri kolayca düzenlenebilir.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SeedData(List<SeedCategory> categories, List<SeedMedia> media) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SeedCategory(String key, String name, String description) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SeedMedia(String title,
                            MediaType type,
                            String category,
                            Platform platform,
                            WatchStatus status,
                            Integer rating,
                            boolean favorite,
                            Integer year,
                            Integer runtime,
                            String director,
                            String cast,
                            Integer seasons,
                            Integer episodes,
                            Integer episodesWatched,
                            String seasonEpisodes,
                            String description,
                            String notes,
                            String poster,
                            String backdrop,
                            String externalId,
                            LocalDate watchedOn) {
    }
}
