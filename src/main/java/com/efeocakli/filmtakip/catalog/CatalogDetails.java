package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;

import java.util.List;

/**
 * Katalogdan seçilen yapımın formu önceden dolduracak ayrıntıları. Bilinmeyen alanlar {@code null}'dır;
 * kullanıcı formda tamamlar ya da değiştirir.
 *
 * @param seasonEpisodes  dizide sezon başına (yayınlanmış) bölüm sayıları: "10,10,8"
 * @param genres          kaynaktaki tür adları (bilgi amaçlı)
 * @param categoryHint    kütüphanedeki türlerden en uygun olanının adı (ör. "Bilim Kurgu"); yoksa {@code null}
 * @param source          kaynak adı ve atıf ("TVmaze", "Wikipedia · Wikidata")
 */
public record CatalogDetails(String ref,
                             MediaType type,
                             String title,
                             Integer releaseYear,
                             Integer runtimeMinutes,
                             String director,
                             String castMembers,
                             String description,
                             String posterUrl,
                             String backdropUrl,
                             Integer seasons,
                             Integer episodesTotal,
                             String seasonEpisodes,
                             Platform platform,
                             List<String> genres,
                             String categoryHint,
                             String source) {

    public CatalogDetails {
        genres = genres == null ? List.of() : List.copyOf(genres);
    }

    public CatalogDetails withCategoryHint(String hint) {
        return new CatalogDetails(ref, type, title, releaseYear, runtimeMinutes, director, castMembers, description,
                posterUrl, backdropUrl, seasons, episodesTotal, seasonEpisodes, platform, genres, hint, source);
    }
}
